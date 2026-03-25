package com.dihuan.dihuan_config_manage_platform_permission.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.permission.PermissionAddDto;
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
     * 授予用户在某作用域下的一项权限；已存在则幂等跳过。
     */
    public void addPermission(PermissionAddDto dto) {
        if (dto == null
                || dto.getUserId() == null
                || dto.getScopeId() == null
                || dto.getScopeType() == null
                || dto.getPermissionType() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY);
        }
        ScopeTypeEnum scopeType = ScopeTypeEnum.fromCodeOrNull(dto.getScopeType());
        if (scopeType == null) {
            throw new DihuanException(ResultCodeEnum.ILLEGAL_ENUM_VALUE, "作用域类型不合法");
        }
        PermissionTypeEnum permissionType = PermissionTypeEnum.fromCodeOrNull(dto.getPermissionType());
        if (permissionType == null) {
            throw new DihuanException(ResultCodeEnum.ILLEGAL_ENUM_VALUE, "权限类型不合法");
        }
        if (hasPermission(dto.getUserId(), dto.getScopeId(), scopeType, permissionType)) {
            return;
        }
        PermissionRecord row = PermissionRecord.builder()
                .userId(dto.getUserId())
                .scopeId(dto.getScopeId())
                .scopeType(scopeType)
                .permissionType(permissionType)
                .build();
        permissionRecordMapper.insert(row);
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
