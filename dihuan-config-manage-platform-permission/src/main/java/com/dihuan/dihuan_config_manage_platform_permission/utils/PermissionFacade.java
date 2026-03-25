package com.dihuan.dihuan_config_manage_platform_permission.utils;

import com.dihuan.dihuan_config_manage_platform_model.enums.permission.PermissionTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.permission.PermissionItemInfoVo;

import java.util.List;

public class PermissionFacade {

    /**
     * 判断用户是否有某个权限
     * @param userId
     * @param scopeId
     * @param scopeType
     * @param permissionType
     * @return
     */
    public static boolean hasPermission(Long userId, Long scopeId, ScopeTypeEnum scopeType, PermissionTypeEnum permissionType) {

        return true;
    }

    /**
     * 获取用户在某个作用域下的权限列表
     * @param userId
     * @param scopeId
     * @param scopeType
     * @return
     */
    public static List<PermissionItemInfoVo> getUserPermissionListInScope(Long userId, Long scopeId, ScopeTypeEnum scopeType) {
        return null;
    }
}
