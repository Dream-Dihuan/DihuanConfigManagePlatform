package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.*;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.WorkspaceInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.ResourceRelationService;
import com.dihuan.dihuan_config_manage_platform_scope.service.WorkspaceService;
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
 * 工作域服务实现
 *
 * @author 迪幻
 */
@Service
public class WorkspaceServiceImpl extends ServiceImpl<WorkspaceMapper, WorkspaceInfo> implements WorkspaceService {

    private static final long MAX_PAGE_SIZE = 100L;

    @Autowired
    private ScopeMembershipMapper scopeMembershipMapper;

    @Autowired
    private ResourceRelationService resourceRelationService;

    @Autowired
    private ScopeDismissUtils scopeDismissUtils;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceVo createWorkspace(CreateWorkspaceDto dto) {
        if (dto == null || !StringUtils.hasText(dto.getName())) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域名称不能为空");
        }
        Long creatorId = currentUserId();
        WorkspaceInfo workspace = WorkspaceInfo.builder()
                .name(dto.getName().trim())
                .description(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null)
                .announcement(StringUtils.hasText(dto.getAnnouncement()) ? dto.getAnnouncement().trim() : null)
                .logoUrl(StringUtils.hasText(dto.getLogoUrl()) ? dto.getLogoUrl().trim() : null)
                .creatorId(creatorId)
                .build();
        save(workspace);
        insertMembership(workspace.getId(), creatorId);
        WorkspaceVo vo = new WorkspaceVo();
        BeanUtils.copyProperties(workspace, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceVo updateWorkspace(UpdateWorkspaceDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域ID不能为空");
        }
        WorkspaceInfo existing = getById(dto.getId());
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_NOT_FOUND);
        }
        Long userId = currentUserId();
        assertCreator(existing, userId);
        boolean changed = false;
        if (dto.getName() != null) {
            if (!StringUtils.hasText(dto.getName().trim())) {
                throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域名称不能为空");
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
    public void dismissWorkspace(Long workspaceId) {
        if (workspaceId == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域ID不能为空");
        }
        WorkspaceInfo existing = getById(workspaceId);
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_NOT_FOUND);
        }
        assertCreator(existing, currentUserId());
        scopeDismissUtils.dismissScopeClearChildrenItem(workspaceId, ScopeTypeEnum.WORKSPACE);
        deleteScopeMemberships(workspaceId);
        resourceRelationService.removeEdgesForWorkspace(workspaceId);
        removeById(workspaceId);
    }

    @Override
    public WorkspaceVo getWorkspaceInfo(Long workspaceId) {
        if (workspaceId == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域ID不能为空");
        }
        WorkspaceInfo ws = getById(workspaceId);
        if (ws == null) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_NOT_FOUND);
        }
        Long userId = currentUserId();
        if (!isActiveMember(workspaceId, userId)) {
            throw new DihuanException(ResultCodeEnum.NOT_WORKSPACE_MEMBER);
        }
        return toVo(ws);
    }

    @Override
    public PageResult<WorkspaceVo> pageWorkspaceInfos(long current, long size, String name) {
        if (current < 1) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "页码必须大于等于 1");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "每页条数须在 1～" + MAX_PAGE_SIZE + " 之间");
        }
        Long userId = currentUserId();
        Page<WorkspaceInfo> page = new Page<>(current, size);
        var result = baseMapper.selectPageByMemberUserId(page, userId, name);
        List<WorkspaceVo> records = result.getRecords().stream().map(this::toVo).collect(Collectors.toList());
        return PageResult.<WorkspaceVo>builder()
                .current(result.getCurrent())
                .size(result.getSize())
                .total(result.getTotal())
                .records(records)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inviteMember(InviteWorkspaceMemberDto dto) {
        if (dto == null || dto.getWorkspaceId() == null || dto.getUserId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域与用户不能为空");
        }
        WorkspaceInfo ws = requireWorkspace(dto.getWorkspaceId());
        assertCreator(ws, currentUserId());
        if (isActiveMember(dto.getWorkspaceId(), dto.getUserId())) {
            return;
        }
        insertMembership(dto.getWorkspaceId(), dto.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(RemoveWorkspaceMemberDto dto) {
        if (dto == null || dto.getWorkspaceId() == null || dto.getUserId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域与用户不能为空");
        }
        WorkspaceInfo ws = requireWorkspace(dto.getWorkspaceId());
        assertCreator(ws, currentUserId());
        if (Objects.equals(dto.getUserId(), ws.getCreatorId())) {
            throw new DihuanException(ResultCodeEnum.CANNOT_KICK_WORKSPACE_OWNER);
        }
        ScopeMembership m = findActiveMembership(dto.getWorkspaceId(), dto.getUserId());
        if (m == null) {
            return;
        }
        scopeMembershipMapper.deleteById(m.getId());
    }

    private void deleteScopeMemberships(Long workspaceId) {
        List<ScopeMembership> members = scopeMembershipMapper.selectList(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, workspaceId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.WORKSPACE));
        for (ScopeMembership m : members) {
            scopeMembershipMapper.deleteById(m.getId());
        }
    }

    private void insertMembership(Long workspaceId, Long userId) {
        ScopeMembership member = ScopeMembership.builder()
                .scopeId(workspaceId)
                .scopeType(ScopeTypeEnum.WORKSPACE)
                .userId(userId)
                .build();
        scopeMembershipMapper.insert(member);
    }

    private WorkspaceInfo requireWorkspace(Long workspaceId) {
        WorkspaceInfo ws = getById(workspaceId);
        if (ws == null) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_NOT_FOUND);
        }
        return ws;
    }

    private static void assertCreator(WorkspaceInfo ws, Long userId) {
        if (!Objects.equals(ws.getCreatorId(), userId)) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_NO_PERMISSION);
        }
    }

    private boolean isActiveMember(Long workspaceId, Long userId) {
        return findActiveMembership(workspaceId, userId) != null;
    }

    private ScopeMembership findActiveMembership(Long workspaceId, Long userId) {
        return scopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, workspaceId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.WORKSPACE)
                        .eq(ScopeMembership::getUserId, userId));
    }

    private WorkspaceVo toVo(WorkspaceInfo ws) {
        WorkspaceVo vo = new WorkspaceVo();
        BeanUtils.copyProperties(ws, vo);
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
