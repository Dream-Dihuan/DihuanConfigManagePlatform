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
import java.util.HashSet;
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

    public boolean hasPermission(Long userId, Long currentScopeId, ScopeTypeEnum currentScopeType,
                                 PermissionTypeEnum theAimPermissionType,
                                 Set<ScopeTypeEnum> theAimScopeTypeSet){

        //如果theAimScopeTypeSet为空的话，默认就只看本层是否有权限
        if(theAimScopeTypeSet == null || theAimScopeTypeSet.isEmpty()){
            theAimScopeTypeSet = new HashSet<>();
            theAimScopeTypeSet.add(currentScopeType);
        }

        PermissionItemInfoVo permissionItemInfoVo = trackAncestorPermission(userId, currentScopeId, currentScopeType, theAimPermissionType, theAimScopeTypeSet);
        return permissionItemInfoVo != null;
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
     * @param userId                 用户主键
     * @param currentScopeId         当前层作用域资源 id（递归中会变为各祖先 id）
     * @param currentScopeType       当前层 {@link ScopeTypeEnum}
     * @param theAimPermissionType   要匹配的权限类型
     * @param theAimScopeTypeSet     命中目标权限时，权限<strong>所在</strong>作用域类型须属于此集合才结束；null/空 = 任意类型命中即结束
     * @return 满足结束条件的那条权限 VO；整条链上都不满足则 null
     */
    public PermissionItemInfoVo trackAncestorPermission(Long userId, Long currentScopeId, ScopeTypeEnum currentScopeType,
                                                         PermissionTypeEnum theAimPermissionType,
                                                         Set<ScopeTypeEnum> theAimScopeTypeSet) {
        if (userId == null || currentScopeId == null || currentScopeType == null || theAimPermissionType == null) {
            return null;
        }

        PermissionItemInfoVo atCurrent = PermissionFacadeUtils.findPermissionRecordVo(
                permissionRecordMapper, userId, currentScopeId, currentScopeType, theAimPermissionType);
        if (atCurrent != null && PermissionFacadeUtils.hitScopeQualifiesToFinish(currentScopeType, theAimScopeTypeSet)) {
            return atCurrent;
        }

        PermissionFacadeUtils.ParentRef parent = PermissionFacadeUtils.resolveDirectParent(
                resourceRelationMapper, currentScopeId, currentScopeType);
        if (parent == null) {
            return null;
        }
        return trackAncestorPermission(userId, parent.scopeId(), parent.scopeType(), theAimPermissionType,
                theAimScopeTypeSet);
    }
}
