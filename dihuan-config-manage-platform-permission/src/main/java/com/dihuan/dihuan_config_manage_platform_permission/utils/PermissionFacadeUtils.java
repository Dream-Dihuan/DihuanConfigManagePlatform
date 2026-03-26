package com.dihuan.dihuan_config_manage_platform_permission.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dihuan.dihuan_config_manage_platform_model.entity.permission.PermissionRecord;
import com.dihuan.dihuan_config_manage_platform_model.entity.relation.ResourceRelation;
import com.dihuan.dihuan_config_manage_platform_model.enums.permission.PermissionTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.permission.PermissionItemInfoVo;
import com.dihuan.dihuan_config_manage_platform_permission.mapper.PermissionRecordMapper;
import com.dihuan.dihuan_config_manage_platform_permission.mapper.ResourceRelationMapper;

import java.util.Set;

/**
 * {@link PermissionFacade} 内部使用的纯逻辑与查询辅助，不对外作为业务入口。
 */
public final class PermissionFacadeUtils {

    private PermissionFacadeUtils() {
    }

    /**
     * 父容器在递归中的最小快照。
     *
     * @param scopeId   父资源主键
     * @param scopeType 父容器类型（与 resource_relation.parent_type 一致）
     */
    public record ParentRef(Long scopeId, ScopeTypeEnum scopeType) {
    }

    public static PermissionItemInfoVo toVo(PermissionRecord r) {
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

    /**
     * 已在某作用域上命中目标权限时，判断该命中落点的作用域类型是否允许结束查找。
     *
     * @param hitScopeType       命中权限所在那一层的作用域类型
     * @param theAimScopeTypeSet null 或 empty：任意类型均可结束；非空则 hitScopeType 须属于集合
     */
    public static boolean hitScopeQualifiesToFinish(ScopeTypeEnum hitScopeType,
                                                    Set<ScopeTypeEnum> theAimScopeTypeSet) {
        if (theAimScopeTypeSet == null || theAimScopeTypeSet.isEmpty()) {
            return true;
        }
        return hitScopeType != null && theAimScopeTypeSet.contains(hitScopeType);
    }

    /**
     * 根据 {@code resource_relation} 查询一条「子 → 父」边。
     */
    public static ParentRef resolveDirectParent(ResourceRelationMapper resourceRelationMapper,
                                                Long childScopeId,
                                                ScopeTypeEnum childAsScopeType) {
        ResourceKindEnum childKind = ResourceKindEnum.fromScopeType(childAsScopeType);
        if (childKind == null) {
            return null;
        }
        ResourceRelation edge = resourceRelationMapper.selectOne(new LambdaQueryWrapper<ResourceRelation>()
                .eq(ResourceRelation::getChildId, childScopeId)
                .eq(ResourceRelation::getChildType, childKind)
                .last("LIMIT 1"));
        if (edge == null || edge.getParentId() == null || edge.getParentType() == null) {
            return null;
        }
        return new ParentRef(edge.getParentId(), edge.getParentType());
    }

    /**
     * 按四元组精确查询一条 {@link PermissionRecord} 并转为 VO；不存在则 null。
     */
    public static PermissionItemInfoVo findPermissionRecordVo(PermissionRecordMapper permissionRecordMapper,
                                                              Long userId,
                                                              Long scopeId,
                                                              ScopeTypeEnum scopeType,
                                                              PermissionTypeEnum permissionType) {
        PermissionRecord r = permissionRecordMapper.selectOne(new LambdaQueryWrapper<PermissionRecord>()
                .eq(PermissionRecord::getUserId, userId)
                .eq(PermissionRecord::getScopeId, scopeId)
                .eq(PermissionRecord::getScopeType, scopeType)
                .eq(PermissionRecord::getPermissionType, permissionType)
                .last("LIMIT 1"));
        return r == null ? null : toVo(r);
    }
}
