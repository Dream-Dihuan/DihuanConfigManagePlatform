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
import com.dihuan.dihuan_config_manage_platform_permission.mapper.ResourceRelationMapper;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限查询门面。
 * <ul>
 *   <li>主数据来自 {@code permission_record}：谁在哪个作用域上拥有哪种权限。</li>
 *   <li>父链解析依赖 {@code resource_relation}：作用域资源之间的父子归属（与 scope 服务一致）。</li>
 * </ul>
 */
@Component
public class PermissionFacade {

    /** 用户—作用域—权限类型的显式授权记录 */
    private final PermissionRecordMapper permissionRecordMapper;

    /**
     * 资源父子关系；用于把「当前文件夹/应用/项目」解析为上一级容器，
     * 从而支持「只在某几层作用域类型上」向上查找权限。
     */
    private final ResourceRelationMapper resourceRelationMapper;

    public PermissionFacade(PermissionRecordMapper permissionRecordMapper,
                            ResourceRelationMapper resourceRelationMapper) {
        this.permissionRecordMapper = permissionRecordMapper;
        this.resourceRelationMapper = resourceRelationMapper;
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
        if (hasPermission(dto.getUserId(), dto.getScopeId(), scopeType, permissionType, null)) {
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
     * 判断用户是否拥有目标权限。
     * <ul>
     *   <li>{@code theAimScopeTypeSet} 为 {@code null} 或空：只查当前作用域（{@code currentScopeId} + {@code currentScopeType}），不向父级递归。</li>
     *   <li>非空：自当前作用域起沿 {@code resource_relation} 向上递归，命中规则同 {@link PermissionFacadeUtils} 的 {@code trackAncestorPermission}。</li>
     * </ul>
     */
    public boolean hasPermission(Long userId, Long currentScopeId, ScopeTypeEnum currentScopeType,
                                 PermissionTypeEnum theAimPermissionType,
                                 Set<ScopeTypeEnum> theAimScopeTypeSet) {
        if (userId == null || currentScopeId == null || currentScopeType == null || theAimPermissionType == null) {
            return false;
        }
        if (theAimScopeTypeSet == null || theAimScopeTypeSet.isEmpty()) {
            Long count = permissionRecordMapper.selectCount(new LambdaQueryWrapper<PermissionRecord>()
                    .eq(PermissionRecord::getUserId, userId)
                    .eq(PermissionRecord::getScopeId, currentScopeId)
                    .eq(PermissionRecord::getScopeType, currentScopeType)
                    .eq(PermissionRecord::getPermissionType, theAimPermissionType));
            return count != null && count > 0;
        }
        return PermissionFacadeUtils.trackAncestorPermission(permissionRecordMapper, resourceRelationMapper,
                userId, currentScopeId, currentScopeType, theAimPermissionType, theAimScopeTypeSet) != null;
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
        return list.stream().map(PermissionFacadeUtils::toVo).collect(Collectors.toList());
    }
}
