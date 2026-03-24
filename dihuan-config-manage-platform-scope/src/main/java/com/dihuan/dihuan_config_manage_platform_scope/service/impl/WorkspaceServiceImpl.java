package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.*;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMemberPermissionCollectionInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.WorkspaceInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.permission.PermissionItemInfoEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMemberPermissionCollectionInfoMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.ResourceRelationService;
import com.dihuan.dihuan_config_manage_platform_scope.service.WorkspaceService;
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
    private ScopeMemberPermissionCollectionInfoMapper permissionCollectionMapper;

    @Autowired
    private ResourceRelationService resourceRelationService;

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
        seedDefaultPermissionsForUser(workspace.getId(), creatorId);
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
        deleteScopeRelations(workspaceId);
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
        if (dto.getPermissions() != null && !dto.getPermissions().isEmpty()) {
            for (WorkspacePermissionItemDto p : dto.getPermissions()) {
                if (p.getPermissionCode() == null) {
                    throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "permissionCode 不能为空");
                }
                requireDefinedPermissionCode(p.getPermissionCode());
                upsertMemberPermission(dto.getWorkspaceId(), dto.getUserId(), p.getPermissionCode(), p.getPermissionValue());
            }
        } else {
            copyMemberPermissions(dto.getWorkspaceId(), ws.getCreatorId(), dto.getUserId());
        }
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
        List<ScopeMemberPermissionCollectionInfo> perms = permissionCollectionMapper.selectList(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, dto.getWorkspaceId())
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.WORKSPACE)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, dto.getUserId()));
        for (ScopeMemberPermissionCollectionInfo p : perms) {
            permissionCollectionMapper.deleteById(p.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMemberPermission(AddWorkspaceMemberPermissionDto dto) {
        if (dto == null || dto.getWorkspaceId() == null || dto.getUserId() == null || dto.getPermissionCode() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "参数不完整");
        }
        requireDefinedPermissionCode(dto.getPermissionCode());
        WorkspaceInfo ws = requireWorkspace(dto.getWorkspaceId());
        assertCreator(ws, currentUserId());
        requireActiveMember(dto.getWorkspaceId(), dto.getUserId());
        upsertMemberPermission(dto.getWorkspaceId(), dto.getUserId(), dto.getPermissionCode(), dto.getPermissionValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMemberPermission(RemoveWorkspaceMemberPermissionDto dto) {
        if (dto == null || dto.getWorkspaceId() == null || dto.getUserId() == null || dto.getPermissionCode() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "参数不完整");
        }
        WorkspaceInfo ws = requireWorkspace(dto.getWorkspaceId());
        assertCreator(ws, currentUserId());
        ScopeMemberPermissionCollectionInfo row = permissionCollectionMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, dto.getWorkspaceId())
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.WORKSPACE)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, dto.getUserId())
                        .eq(ScopeMemberPermissionCollectionInfo::getPermissionCode, dto.getPermissionCode()));
        if (row == null) {
            return;
        }
        permissionCollectionMapper.deleteById(row.getId());
    }

    private void deleteScopeRelations(Long workspaceId) {
        List<ScopeMembership> members = scopeMembershipMapper.selectList(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, workspaceId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.WORKSPACE));
        for (ScopeMembership m : members) {
            scopeMembershipMapper.deleteById(m.getId());
        }
        List<ScopeMemberPermissionCollectionInfo> perms = permissionCollectionMapper.selectList(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, workspaceId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.WORKSPACE));
        for (ScopeMemberPermissionCollectionInfo p : perms) {
            permissionCollectionMapper.deleteById(p.getId());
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

    /**
     * 新成员默认写入的权限项（具体作用域由本表的 scope_type=workspace 表达，不由枚举绑定）。
     */
    private static final PermissionItemInfoEnum[] DEFAULT_PERMISSIONS_FOR_NEW_WORKSPACE_MEMBER = {
            PermissionItemInfoEnum.WORKSPACE_VIEW,
            PermissionItemInfoEnum.WORKSPACE_UPDATE,
            PermissionItemInfoEnum.WORKSPACE_DELETE,
            PermissionItemInfoEnum.WORKSPACE_CREATE_OBJECT,
            PermissionItemInfoEnum.WORKSPACE_DELETE_OBJECT,
            PermissionItemInfoEnum.PROJECT_VIEW,
            PermissionItemInfoEnum.PROJECT_UPDATE,
            PermissionItemInfoEnum.PROJECT_DELETE,
            PermissionItemInfoEnum.PROJECT_CREATE_OBJECT,
            PermissionItemInfoEnum.PROJECT_DELETE_OBJECT,
            PermissionItemInfoEnum.CONFIG_VIEW,
            PermissionItemInfoEnum.CONFIG_CREATE,
            PermissionItemInfoEnum.CONFIG_UPDATE,
            PermissionItemInfoEnum.CONFIG_DELETE,
            PermissionItemInfoEnum.INVITE_USER,
            PermissionItemInfoEnum.DELETE_USER,
    };

    private void seedDefaultPermissionsForUser(Long workspaceId, Long userId) {
        for (PermissionItemInfoEnum e : DEFAULT_PERMISSIONS_FOR_NEW_WORKSPACE_MEMBER) {
            upsertMemberPermission(workspaceId, userId, e.getCode(), "");
        }
    }

    private void copyMemberPermissions(Long workspaceId, Long fromUserId, Long toUserId) {
        List<ScopeMemberPermissionCollectionInfo> list = permissionCollectionMapper.selectList(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, workspaceId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.WORKSPACE)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, fromUserId));
        for (ScopeMemberPermissionCollectionInfo row : list) {
            upsertMemberPermission(workspaceId, toUserId, row.getPermissionCode(), row.getPermissionValue());
        }
    }

    private static void requireDefinedPermissionCode(Integer permissionCode) {
        if (!PermissionItemInfoEnum.isDefined(permissionCode)) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "permissionCode 不是已定义的权限编码");
        }
    }

    private void upsertMemberPermission(Long workspaceId, Long userId, Integer permissionCode, String permissionValue) {
        String val = permissionValue != null ? permissionValue : "";
        ScopeMemberPermissionCollectionInfo existing = permissionCollectionMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, workspaceId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.WORKSPACE)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, userId)
                        .eq(ScopeMemberPermissionCollectionInfo::getPermissionCode, permissionCode));
        if (existing == null) {
            ScopeMemberPermissionCollectionInfo row = ScopeMemberPermissionCollectionInfo.builder()
                    .scopeId(workspaceId)
                    .scopeType(ScopeTypeEnum.WORKSPACE)
                    .userId(userId)
                    .permissionCode(permissionCode)
                    .permissionValue(val)
                    .build();
            permissionCollectionMapper.insert(row);
        } else {
            existing.setPermissionValue(val);
            permissionCollectionMapper.updateById(existing);
        }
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

    private void requireActiveMember(Long workspaceId, Long userId) {
        if (!isActiveMember(workspaceId, userId)) {
            throw new DihuanException(ResultCodeEnum.NOT_WORKSPACE_MEMBER, "目标用户不是该工作域成员");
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
