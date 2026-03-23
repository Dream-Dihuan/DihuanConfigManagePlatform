package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.project.*;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ProjectInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMemberPermissionCollectionInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopePermissionItemInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.WorkspaceInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ConfigPermissionCode;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ProjectPermissionCode;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.project.ProjectVo;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ProjectMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMemberPermissionCollectionInfoMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopePermissionItemInfoMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.ProjectService;
import com.dihuan.dihuan_config_manage_platform_scope.service.ResourceRelationService;
import com.dihuan.dihuan_config_manage_platform_scope.support.WorkspacePermissionHelper;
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
    private ScopeMemberPermissionCollectionInfoMapper permissionCollectionMapper;

    @Autowired
    private ScopePermissionItemInfoMapper permissionItemMapper;

    @Autowired
    private WorkspaceMapper workspaceMapper;

    @Autowired
    private WorkspacePermissionHelper workspacePermissionHelper;

    @Autowired
    private ResourceRelationService resourceRelationService;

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
        if (!workspacePermissionHelper.canCreateProjectInWorkspace(workspace, userId)) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_FEATURE_NO_PERMISSION, "您无权在此工作域创建项目（工作域创建者默认拥有全部工作域权限；其他成员需具备 workspace.project.create）");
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
        seedDefaultPermissionsForUser(project.getId(), userId);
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
        deleteProjectScopeRelations(projectId);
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
            if (!workspacePermissionHelper.canViewProjectsUnderWorkspace(ws, userId)) {
                throw new DihuanException(ResultCodeEnum.WORKSPACE_FEATURE_NO_PERMISSION, "您无权查看该工作域下的项目列表（工作域创建者默认拥有全部工作域权限；其他成员需具备 workspace.project.view）");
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
        if (dto.getPermissions() != null && !dto.getPermissions().isEmpty()) {
            for (ProjectPermissionItemDto p : dto.getPermissions()) {
                if (p.getPermissionItemId() == null) {
                    throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "permissionItemId 不能为空");
                }
                upsertMemberPermission(dto.getProjectId(), dto.getUserId(), p.getPermissionItemId(), p.getPermissionValue());
            }
        } else {
            copyMemberPermissions(dto.getProjectId(), project.getCreateId(), dto.getUserId());
        }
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
        List<ScopeMemberPermissionCollectionInfo> perms = permissionCollectionMapper.selectList(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, dto.getProjectId())
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.PROJECT)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, dto.getUserId()));
        for (ScopeMemberPermissionCollectionInfo p : perms) {
            permissionCollectionMapper.deleteById(p.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMemberPermission(AddProjectMemberPermissionDto dto) {
        if (dto == null || dto.getProjectId() == null || dto.getUserId() == null || dto.getPermissionItemId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "参数不完整");
        }
        ProjectInfo project = requireProject(dto.getProjectId());
        assertProjectOwner(project, currentUserId());
        requireActiveProjectMember(dto.getProjectId(), dto.getUserId());
        upsertMemberPermission(dto.getProjectId(), dto.getUserId(), dto.getPermissionItemId(), dto.getPermissionValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMemberPermission(RemoveProjectMemberPermissionDto dto) {
        if (dto == null || dto.getProjectId() == null || dto.getUserId() == null || dto.getPermissionItemId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "参数不完整");
        }
        ProjectInfo project = requireProject(dto.getProjectId());
        assertProjectOwner(project, currentUserId());
        ScopeMemberPermissionCollectionInfo row = permissionCollectionMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, dto.getProjectId())
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.PROJECT)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, dto.getUserId())
                        .eq(ScopeMemberPermissionCollectionInfo::getPermissionItemId, dto.getPermissionItemId()));
        if (row == null) {
            return;
        }
        permissionCollectionMapper.deleteById(row.getId());
    }

    private void deleteProjectScopeRelations(Long projectId) {
        List<ScopeMembership> members = scopeMembershipMapper.selectList(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, projectId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.PROJECT));
        for (ScopeMembership m : members) {
            scopeMembershipMapper.deleteById(m.getId());
        }
        List<ScopeMemberPermissionCollectionInfo> perms = permissionCollectionMapper.selectList(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, projectId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.PROJECT));
        for (ScopeMemberPermissionCollectionInfo p : perms) {
            permissionCollectionMapper.deleteById(p.getId());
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

    private void seedDefaultPermissionsForUser(Long projectId, Long userId) {
        List<ScopePermissionItemInfo> items = permissionItemMapper.selectList(
                Wrappers.lambdaQuery(ScopePermissionItemInfo.class)
                        .in(ScopePermissionItemInfo::getCode,
                                ProjectPermissionCode.APPLICATION_VIEW.getCode(),
                                ProjectPermissionCode.APPLICATION_CREATE.getCode(),
                                ProjectPermissionCode.APPLICATION_UPDATE.getCode(),
                                ProjectPermissionCode.APPLICATION_DELETE.getCode(),
                                ConfigPermissionCode.VIEW.getCode(),
                                ConfigPermissionCode.CREATE.getCode(),
                                ConfigPermissionCode.UPDATE.getCode(),
                                ConfigPermissionCode.DELETE.getCode()));
        for (ScopePermissionItemInfo item : items) {
            upsertMemberPermission(projectId, userId, item.getId(), "");
        }
    }

    private void copyMemberPermissions(Long projectId, Long fromUserId, Long toUserId) {
        List<ScopeMemberPermissionCollectionInfo> list = permissionCollectionMapper.selectList(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, projectId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.PROJECT)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, fromUserId));
        for (ScopeMemberPermissionCollectionInfo row : list) {
            upsertMemberPermission(projectId, toUserId, row.getPermissionItemId(), row.getPermissionValue());
        }
    }

    private void upsertMemberPermission(Long projectId, Long userId, Long permissionItemId, String permissionValue) {
        String val = permissionValue != null ? permissionValue : "";
        ScopeMemberPermissionCollectionInfo existing = permissionCollectionMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, projectId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.PROJECT)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, userId)
                        .eq(ScopeMemberPermissionCollectionInfo::getPermissionItemId, permissionItemId));
        if (existing == null) {
            ScopeMemberPermissionCollectionInfo row = ScopeMemberPermissionCollectionInfo.builder()
                    .scopeId(projectId)
                    .scopeType(ScopeTypeEnum.PROJECT)
                    .userId(userId)
                    .permissionItemId(permissionItemId)
                    .permissionValue(val)
                    .build();
            permissionCollectionMapper.insert(row);
        } else {
            existing.setPermissionValue(val);
            permissionCollectionMapper.updateById(existing);
        }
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

    private void requireActiveProjectMember(Long projectId, Long userId) {
        if (!isActiveProjectMember(projectId, userId)) {
            throw new DihuanException(ResultCodeEnum.NOT_PROJECT_MEMBER, "目标用户不是该项目成员");
        }
    }

    private boolean isActiveProjectMember(Long projectId, Long userId) {
        return findActiveProjectMembership(projectId, userId) != null;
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
