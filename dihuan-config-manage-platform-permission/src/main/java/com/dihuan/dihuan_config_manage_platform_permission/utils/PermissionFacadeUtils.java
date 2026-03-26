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
 * 权限解析辅助：含沿父链的 {@link #trackAncestorPermission} 等静态方法；
 * {@link PermissionFacade} 注入 Mapper 后委托调用。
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

    /**
     * 自当前作用域起向上递归，查找用户是否在某层拥有 {@code theAimPermissionType}。
     * <p>
     * <b>与 {@code theAimScopeTypeSet} 的配合（结束条件，不是「只在哪些层查库」）：</b>
     * 每一层都会查 {@code permission_record}。若<strong>当前层</strong>已存在目标权限，则再看
     * 该层作用域类型是否属于 {@code theAimScopeTypeSet}：
     * <ul>
     *   <li>属于（或集合为 {@code null}/空，表示不限制类型）→ <strong>立即返回</strong>该条权限的 VO，递归结束。</li>
     *   <li>不属于 → <strong>不返回</strong>，继续向父节点递归，直到在某层命中且类型符合集合，或已无父节点。</li>
     * </ul>
     * 例如集合为 {@code {PROJECT, WORKSPACE}} 时：若文件夹层已有该权限，因文件夹类型不在集合内，会继续向上；
     * 直到在项目或工作域层命中同一权限类型时才返回。
     *
     * @param permissionRecordMapper   权限记录 Mapper
     * @param resourceRelationMapper   资源父子关系 Mapper
     * @param userId                   用户主键
     * @param currentScopeId           当前层作用域资源 id（递归中会变为各祖先 id）
     * @param currentScopeType         当前层 {@link ScopeTypeEnum}
     * @param theAimPermissionType     要匹配的权限类型
     * @param theAimScopeTypeSet       命中目标权限时，权限<strong>所在</strong>作用域类型须属于此集合才结束；null/空 = 任意类型命中即结束
     * @return 满足结束条件的那条权限 VO；整条链上都不满足则 null
     */
    public static PermissionItemInfoVo trackAncestorPermission(PermissionRecordMapper permissionRecordMapper,
                                                               ResourceRelationMapper resourceRelationMapper,
                                                               Long userId,
                                                               Long currentScopeId,
                                                               ScopeTypeEnum currentScopeType,
                                                               PermissionTypeEnum theAimPermissionType,
                                                               Set<ScopeTypeEnum> theAimScopeTypeSet) {
        if (userId == null || currentScopeId == null || currentScopeType == null || theAimPermissionType == null) {
            return null;
        }

        PermissionItemInfoVo atCurrent = findPermissionRecordVo(
                permissionRecordMapper, userId, currentScopeId, currentScopeType, theAimPermissionType);
        if (atCurrent != null && hitScopeQualifiesToFinish(currentScopeType, theAimScopeTypeSet)) {
            return atCurrent;
        }

        ParentRef parent = resolveDirectParent(resourceRelationMapper, currentScopeId, currentScopeType);
        if (parent == null) {
            return null;
        }
        return trackAncestorPermission(permissionRecordMapper, resourceRelationMapper,
                userId, parent.scopeId(), parent.scopeType(), theAimPermissionType, theAimScopeTypeSet);
    }
}
