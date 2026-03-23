package com.dihuan.dihuan_config_manage_platform_scope.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMemberPermissionCollectionInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopePermissionItemInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.WorkspaceInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.PermissionItemTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.WorkspacePermissionCode;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMemberPermissionCollectionInfoMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopePermissionItemInfoMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * 工作域维度权限（{@code scope_type=workspace}）。工作域创建者默认拥有该工作域下全部已定义权限项，无需依赖集合表中的行。
 */
@Component
public class WorkspacePermissionHelper {

    @Autowired
    private WorkspaceMapper workspaceMapper;

    @Autowired
    private ScopeMembershipMapper scopeMembershipMapper;

    @Autowired
    private ScopePermissionItemInfoMapper permissionItemMapper;

    @Autowired
    private ScopeMemberPermissionCollectionInfoMapper permissionCollectionMapper;

    public boolean isWorkspaceMember(Long workspaceId, Long userId) {
        if (workspaceId == null || userId == null) {
            return false;
        }
        return scopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, workspaceId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.WORKSPACE)
                        .eq(ScopeMembership::getUserId, userId)) != null;
    }

    /**
     * 是否拥有指定工作域、指定权限代码对应的有效授权。
     * 工作域创建者默认通过（视为拥有该工作域下全部权限）；非创建者须为成员且在集合表中有对应项且 {@code permission_value} 未显式关闭。
     */
    public boolean hasWorkspacePermission(Long workspaceId, Long userId, String permissionCode) {
        if (workspaceId == null || userId == null || !StringUtils.hasText(permissionCode)) {
            return false;
        }
        WorkspaceInfo workspace = workspaceMapper.selectById(workspaceId);
        if (workspace == null) {
            return false;
        }
        if (Objects.equals(workspace.getCreatorId(), userId)) {
            return true;
        }
        if (!isWorkspaceMember(workspaceId, userId)) {
            return false;
        }
        ScopePermissionItemInfo item = permissionItemMapper.selectOne(
                Wrappers.lambdaQuery(ScopePermissionItemInfo.class)
                        .eq(ScopePermissionItemInfo::getItemType, PermissionItemTypeEnum.PROJECT)
                        .eq(ScopePermissionItemInfo::getCode, permissionCode.trim()));
        if (item == null) {
            return false;
        }
        ScopeMemberPermissionCollectionInfo row = permissionCollectionMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, workspaceId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.WORKSPACE)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, userId)
                        .eq(ScopeMemberPermissionCollectionInfo::getPermissionItemId, item.getId()));
        if (row == null) {
            return false;
        }
        return ScopePermissionValueParser.isAllowed(row.getPermissionValue());
    }

    public boolean canCreateProjectInWorkspace(WorkspaceInfo workspace, Long userId) {
        if (workspace == null || userId == null) {
            return false;
        }
        return hasWorkspacePermission(workspace.getId(), userId, WorkspacePermissionCode.PROJECT_CREATE.getCode());
    }

    public boolean canViewProjectsUnderWorkspace(WorkspaceInfo workspace, Long userId) {
        if (workspace == null || userId == null) {
            return false;
        }
        return hasWorkspacePermission(workspace.getId(), userId, WorkspacePermissionCode.PROJECT_VIEW.getCode());
    }
}
