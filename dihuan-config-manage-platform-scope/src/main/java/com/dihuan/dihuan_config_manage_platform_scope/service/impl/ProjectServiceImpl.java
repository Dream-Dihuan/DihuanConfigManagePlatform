package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.project.*;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ProjectInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.WorkspaceInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.project.ProjectVo;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ProjectMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.ProjectService;
import com.dihuan.dihuan_config_manage_platform_scope.service.ResourceRelationService;
import com.dihuan.dihuan_config_manage_platform_scope.utils.ScopeDismissUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 项目服务实现
 *
 * @author 迪幻
 */
@Service
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, ProjectInfo> implements ProjectService {

    private static final long MAX_PAGE_SIZE = 100L;

    @Autowired
    private ScopeMembershipMapper scopeMembershipMapper;

    @Autowired
    private WorkspaceMapper workspaceMapper;

    @Autowired
    private ResourceRelationService resourceRelationService;

    @Autowired
    private ScopeDismissUtils scopeDismissUtils;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectVo createProject(CreateProjectDto dto) {
        if (dto == null || dto.getWorkspaceId() == null || !StringUtils.hasText(dto.getName())) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域与项目名称不能为空");
        }
        WorkspaceInfo workspace = workspaceMapper.selectById(dto.getWorkspaceId());
        if (workspace == null) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_NOT_FOUND);
        }
        Long userId = currentUserId();
        if (!isActiveWorkspaceMember(workspace.getId(), userId)) {
            throw new DihuanException(ResultCodeEnum.NOT_WORKSPACE_MEMBER);
        }
        ProjectInfo project = ProjectInfo.builder()
                .name(dto.getName().trim())
                .description(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null)
                .announcement(StringUtils.hasText(dto.getAnnouncement()) ? dto.getAnnouncement().trim() : null)
                .logoUrl(StringUtils.hasText(dto.getLogoUrl()) ? dto.getLogoUrl().trim() : null)
                .createId(userId)
                .build();
        save(project);
        resourceRelationService.linkParentChild(
                dto.getWorkspaceId(), ScopeTypeEnum.WORKSPACE, project.getId(), ResourceKindEnum.PROJECT);
        insertProjectMembership(project.getId(), userId);
        return toVo(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectVo updateProject(UpdateProjectDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "项目ID不能为空");
        }
        ProjectInfo existing = getById(dto.getId());
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.PROJECT_NOT_FOUND);
        }
        Long userId = currentUserId();
        assertProjectOwner(existing, userId);
        boolean changed = false;
        if (dto.getName() != null) {
            if (!StringUtils.hasText(dto.getName().trim())) {
                throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "项目名称不能为空");
            }
            existing.setName(dto.getName().trim());
            changed = true;
        }
        if (dto.getDescription() != null) {
            existing.setDescription(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null);
            changed = true;
        }
        if (dto.getAnnouncement() != null) {
            existing.setAnnouncement(StringUtils.hasText(dto.getAnnouncement()) ? dto.getAnnouncement().trim() : null);
            changed = true;
        }
        if (dto.getLogoUrl() != null) {
            existing.setLogoUrl(StringUtils.hasText(dto.getLogoUrl()) ? dto.getLogoUrl().trim() : null);
            changed = true;
        }
        if (changed) {
            updateById(existing);
        }
        return toVo(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dismissProject(Long projectId) {
        if (projectId == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "项目ID不能为空");
        }
        ProjectInfo existing = getById(projectId);
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.PROJECT_NOT_FOUND);
        }
        assertProjectOwner(existing, currentUserId());
        scopeDismissUtils.dismissScopeClearChildrenItem(projectId, ScopeTypeEnum.PROJECT);
        deleteProjectScopeMemberships(projectId);
        resourceRelationService.removeEdgesForProject(projectId);
        removeById(projectId);
    }

    @Override
    public ProjectVo getProjectInfo(Long projectId) {
        if (projectId == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "项目ID不能为空");
        }
        ProjectInfo project = getById(projectId);
        if (project == null) {
            throw new DihuanException(ResultCodeEnum.PROJECT_NOT_FOUND);
        }
        Long userId = currentUserId();
        if (!isActiveProjectMember(projectId, userId)) {
            throw new DihuanException(ResultCodeEnum.NOT_PROJECT_MEMBER);
        }
        return toVo(project);
    }

    @Override
    public PageResult<ProjectVo> pageProjectInfos(long current, long size, Long workspaceId, String name) {
        if (current < 1) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "页码必须大于等于 1");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "每页条数须在 1～" + MAX_PAGE_SIZE + " 之间");
        }
        Long userId = currentUserId();
        if (workspaceId != null) {
            WorkspaceInfo ws = workspaceMapper.selectById(workspaceId);
            if (ws == null) {
                throw new DihuanException(ResultCodeEnum.WORKSPACE_NOT_FOUND);
            }
            if (!isActiveWorkspaceMember(ws.getId(), userId)) {
                throw new DihuanException(ResultCodeEnum.NOT_WORKSPACE_MEMBER);
            }
        }
        Page<ProjectInfo> page = new Page<>(current, size);
        var result = baseMapper.selectPageByMemberUserId(page, userId, workspaceId, name);
        List<ProjectVo> records = result.getRecords().stream().map(this::toVo).collect(Collectors.toList());
        return PageResult.<ProjectVo>builder()
                .current(result.getCurrent())
                .size(result.getSize())
                .total(result.getTotal())
                .records(records)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inviteMember(InviteProjectMemberDto dto) {
        if (dto == null || dto.getProjectId() == null || dto.getUserId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "项目与用户不能为空");
        }
        ProjectInfo project = requireProject(dto.getProjectId());
        assertProjectOwner(project, currentUserId());
        if (isActiveProjectMember(dto.getProjectId(), dto.getUserId())) {
            return;
        }
        insertProjectMembership(dto.getProjectId(), dto.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(RemoveProjectMemberDto dto) {
        if (dto == null || dto.getProjectId() == null || dto.getUserId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "项目与用户不能为空");
        }
        ProjectInfo project = requireProject(dto.getProjectId());
        assertProjectOwner(project, currentUserId());
        if (Objects.equals(dto.getUserId(), project.getCreateId())) {
            throw new DihuanException(ResultCodeEnum.CANNOT_KICK_PROJECT_OWNER);
        }
        ScopeMembership m = findActiveProjectMembership(dto.getProjectId(), dto.getUserId());
        if (m == null) {
            return;
        }
        scopeMembershipMapper.deleteById(m.getId());
    }

    private void deleteProjectScopeMemberships(Long projectId) {
        List<ScopeMembership> members = scopeMembershipMapper.selectList(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, projectId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.PROJECT));
        for (ScopeMembership m : members) {
            scopeMembershipMapper.deleteById(m.getId());
        }
    }

    private void insertProjectMembership(Long projectId, Long userId) {
        ScopeMembership member = ScopeMembership.builder()
                .scopeId(projectId)
                .scopeType(ScopeTypeEnum.PROJECT)
                .userId(userId)
                .build();
        scopeMembershipMapper.insert(member);
    }

    private ProjectInfo requireProject(Long projectId) {
        ProjectInfo p = getById(projectId);
        if (p == null) {
            throw new DihuanException(ResultCodeEnum.PROJECT_NOT_FOUND);
        }
        return p;
    }

    private static void assertProjectOwner(ProjectInfo project, Long userId) {
        if (!Objects.equals(project.getCreateId(), userId)) {
            throw new DihuanException(ResultCodeEnum.PROJECT_NO_PERMISSION);
        }
    }

    private boolean isActiveProjectMember(Long projectId, Long userId) {
        return findActiveProjectMembership(projectId, userId) != null;
    }

    private boolean isActiveWorkspaceMember(Long workspaceId, Long userId) {
        return scopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, workspaceId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.WORKSPACE)
                        .eq(ScopeMembership::getUserId, userId)
                        .last("LIMIT 1")) != null;
    }

    private ScopeMembership findActiveProjectMembership(Long projectId, Long userId) {
        return scopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, projectId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.PROJECT)
                        .eq(ScopeMembership::getUserId, userId));
    }

    private ProjectVo toVo(ProjectInfo p) {
        ProjectVo vo = new ProjectVo();
        BeanUtils.copyProperties(p, vo);
        vo.setWorkspaceId(resourceRelationService.findWorkspaceIdForProject(p.getId()));
        return vo;
    }

    private static Long currentUserId() {
        Object loginIdObj = StpUtil.getLoginId();
        if (loginIdObj instanceof Long) {
            return (Long) loginIdObj;
        }
        return Long.parseLong(loginIdObj.toString());
    }
}
