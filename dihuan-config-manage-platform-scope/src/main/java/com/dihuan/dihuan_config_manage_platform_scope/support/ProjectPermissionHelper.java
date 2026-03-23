package com.dihuan.dihuan_config_manage_platform_scope.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ProjectInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMemberPermissionCollectionInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopePermissionItemInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.PermissionItemTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ProjectPermissionCode;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ProjectMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMemberPermissionCollectionInfoMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopePermissionItemInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * 项目维度权限（{@code scope_type=project}）。项目创建者（{@code project_info.create_id}）默认拥有该项目下全部已定义权限项。
 */
@Component
public class ProjectPermissionHelper {

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private ScopeMembershipMapper scopeMembershipMapper;

    @Autowired
    private ScopePermissionItemInfoMapper permissionItemMapper;

    @Autowired
    private ScopeMemberPermissionCollectionInfoMapper permissionCollectionMapper;

    public boolean isProjectMember(Long projectId, Long userId) {
        if (projectId == null || userId == null) {
            return false;
        }
        return scopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, projectId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.PROJECT)
                        .eq(ScopeMembership::getUserId, userId)) != null;
    }

    /**
     * 项目创建者默认拥有该项目下全部权限；非创建者须为项目成员且在集合表中有对应权限项且值未显式关闭。
     */
    public boolean hasProjectPermission(Long projectId, Long userId, String permissionCode) {
        if (projectId == null || userId == null || !StringUtils.hasText(permissionCode)) {
            return false;
        }
        ProjectInfo project = projectMapper.selectById(projectId);
        if (project == null) {
            return false;
        }
        if (Objects.equals(project.getCreateId(), userId)) {
            return true;
        }
        if (!isProjectMember(projectId, userId)) {
            return false;
        }
        ScopePermissionItemInfo item = permissionItemMapper.selectOne(
                Wrappers.lambdaQuery(ScopePermissionItemInfo.class)
                        .eq(ScopePermissionItemInfo::getItemType, PermissionItemTypeEnum.APPLICATION)
                        .eq(ScopePermissionItemInfo::getCode, permissionCode.trim()));
        if (item == null) {
            return false;
        }
        ScopeMemberPermissionCollectionInfo row = permissionCollectionMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, projectId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.PROJECT)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, userId)
                        .eq(ScopeMemberPermissionCollectionInfo::getPermissionItemId, item.getId()));
        if (row == null) {
            return false;
        }
        return ScopePermissionValueParser.isAllowed(row.getPermissionValue());
    }

    /**
     * 在项目下创建应用：项目创建者默认拥有全部项目权限；其他成员须具备 {@link ProjectPermissionCode#APPLICATION_CREATE}。
     */
    public boolean canCreateApplicationInProject(ProjectInfo project, Long userId) {
        if (project == null || userId == null) {
            return false;
        }
        return hasProjectPermission(project.getId(), userId, ProjectPermissionCode.APPLICATION_CREATE.getCode());
    }

    /**
     * 在指定项目上下文中浏览应用列表：项目创建者默认可浏览；其他成员须具备 {@link ProjectPermissionCode#APPLICATION_VIEW}。
     */
    public boolean canViewApplicationsUnderProject(ProjectInfo project, Long userId) {
        if (project == null || userId == null) {
            return false;
        }
        return hasProjectPermission(project.getId(), userId, ProjectPermissionCode.APPLICATION_VIEW.getCode());
    }
}
