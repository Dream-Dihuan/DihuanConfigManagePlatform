package com.dihuan.dihuan_config_manage_platform_scope.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ApplicationInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMemberPermissionCollectionInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopePermissionItemInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.PermissionItemTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ApplicationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMemberPermissionCollectionInfoMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopePermissionItemInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * 应用维度权限（{@code scope_type=application}）。应用创建者（{@code application_info.create_id}）默认拥有该应用下全部已定义权限项。
 */
@Component
public class ApplicationPermissionHelper {

    @Autowired
    private ApplicationMapper applicationMapper;

    @Autowired
    private ScopeMembershipMapper scopeMembershipMapper;

    @Autowired
    private ScopePermissionItemInfoMapper permissionItemMapper;

    @Autowired
    private ScopeMemberPermissionCollectionInfoMapper permissionCollectionMapper;

    public boolean isApplicationMember(Long applicationId, Long userId) {
        if (applicationId == null || userId == null) {
            return false;
        }
        return scopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, applicationId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.APPLICATION)
                        .eq(ScopeMembership::getUserId, userId)) != null;
    }

    /**
     * 应用创建者默认拥有该应用下全部权限；非创建者须为应用成员且在集合表中有对应权限项且值未显式关闭。
     */
    public boolean hasApplicationPermission(Long applicationId, Long userId, String permissionCode) {
        if (applicationId == null || userId == null || !StringUtils.hasText(permissionCode)) {
            return false;
        }
        ApplicationInfo application = applicationMapper.selectById(applicationId);
        if (application == null) {
            return false;
        }
        if (Objects.equals(application.getCreateId(), userId)) {
            return true;
        }
        if (!isApplicationMember(applicationId, userId)) {
            return false;
        }
        ScopePermissionItemInfo item = permissionItemMapper.selectOne(
                Wrappers.lambdaQuery(ScopePermissionItemInfo.class)
                        .eq(ScopePermissionItemInfo::getItemType, PermissionItemTypeEnum.CONFIG)
                        .eq(ScopePermissionItemInfo::getCode, permissionCode.trim()));
        if (item == null) {
            return false;
        }
        ScopeMemberPermissionCollectionInfo row = permissionCollectionMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, applicationId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.APPLICATION)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, userId)
                        .eq(ScopeMemberPermissionCollectionInfo::getPermissionItemId, item.getId()));
        if (row == null) {
            return false;
        }
        return ScopePermissionValueParser.isAllowed(row.getPermissionValue());
    }
}
