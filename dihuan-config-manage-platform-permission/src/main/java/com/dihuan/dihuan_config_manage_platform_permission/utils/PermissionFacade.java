package com.dihuan.dihuan_config_manage_platform_permission.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dihuan.dihuan_config_manage_platform_model.entity.permission.PermissionRecord;
import com.dihuan.dihuan_config_manage_platform_model.enums.permission.PermissionTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.permission.PermissionItemInfoVo;
import com.dihuan.dihuan_config_manage_platform_permission.mapper.PermissionRecordMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限查询门面，基于 {@code permission_record} 表。
 */
@Component
public class PermissionFacade {

    private final PermissionRecordMapper permissionRecordMapper;

    public PermissionFacade(PermissionRecordMapper permissionRecordMapper) {
        this.permissionRecordMapper = permissionRecordMapper;
    }

    /**
     * 判断用户是否有某个权限
     */
    public boolean hasPermission(Long userId, Long scopeId, ScopeTypeEnum scopeType, PermissionTypeEnum permissionType) {
        if (userId == null || scopeId == null || scopeType == null || permissionType == null) {
            return false;
        }
        Long count = permissionRecordMapper.selectCount(new LambdaQueryWrapper<PermissionRecord>()
                .eq(PermissionRecord::getUserId, userId)
                .eq(PermissionRecord::getScopeId, scopeId)
                .eq(PermissionRecord::getScopeType, scopeType)
                .eq(PermissionRecord::getPermissionType, permissionType));
        return count != null && count > 0;
    }

    /**
     * 获取用户在某个作用域下的权限列表
     */
    public List<PermissionItemInfoVo> getUserPermissionListInScope(Long userId, Long scopeId, ScopeTypeEnum scopeType) {
        if (userId == null || scopeId == null || scopeType == null) {
            return Collections.emptyList();
        }
        List<PermissionRecord> list = permissionRecordMapper.selectList(new LambdaQueryWrapper<PermissionRecord>()
                .eq(PermissionRecord::getUserId, userId)
                .eq(PermissionRecord::getScopeId, scopeId)
                .eq(PermissionRecord::getScopeType, scopeType));
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(this::toVo).collect(Collectors.toList());
    }

    private PermissionItemInfoVo toVo(PermissionRecord r) {
        Integer permCode = r.getPermissionType() != null ? r.getPermissionType().getCode() : null;
        Integer scopeCode = r.getScopeType() != null ? r.getScopeType().getCode() : null;
        return PermissionItemInfoVo.builder()
                .id(r.getId())
                .userId(r.getUserId())
                .permissionType(permCode)
                .scopeType(scopeCode)
                .scopeId(r.getScopeId())
                .build();
    }
}
