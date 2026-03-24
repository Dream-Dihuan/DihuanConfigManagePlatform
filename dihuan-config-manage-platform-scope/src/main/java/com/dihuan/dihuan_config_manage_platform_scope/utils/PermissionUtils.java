package com.dihuan.dihuan_config_manage_platform_scope.utils;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ApplicationInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ProjectInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMemberPermissionCollectionInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.WorkspaceInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.permission.PermissionItemInfoEnum;
import com.dihuan.dihuan_config_manage_platform_model.permission.PermissionVo;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ApplicationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ProjectMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMemberPermissionCollectionInfoMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 作用域成员权限工具。
 * <p>
 * 权限项定义见 {@link PermissionItemInfoEnum}；集合表用 {@code scope_id}、{@code scope_type}、{@code permission_code} 定位授权行。
 */
@Component
public class PermissionUtils {

    private static PermissionUtils instance;

    @Autowired
    private WorkspaceMapper workspaceMapper;
    @Autowired
    private ProjectMapper projectMapper;
    @Autowired
    private ApplicationMapper applicationMapper;
    @Autowired
    private ScopeMembershipMapper scopeMembershipMapper;
    @Autowired
    private ScopeMemberPermissionCollectionInfoMapper permissionCollectionMapper;

    @PostConstruct
    public void registerInstance() {
        instance = this;
    }

    private static PermissionUtils inst() {
        return instance;
    }

    public static boolean hasPermission(Long userId, Long scopeId, ScopeTypeEnum scopeTypeEnum,
                                        PermissionItemInfoEnum permissionItemInfoEnum) {
        PermissionUtils u = inst();
        if (u == null || userId == null || scopeId == null || scopeTypeEnum == null || permissionItemInfoEnum == null) {
            return false;
        }
        return u.evaluatePermission(userId, scopeId, scopeTypeEnum, permissionItemInfoEnum);
    }

    public static PermissionVo getUserPermissionItem(Long userId, Long scopeId, ScopeTypeEnum scopeTypeEnum,
                                                       PermissionItemInfoEnum permissionItemInfoEnum) {
        PermissionUtils u = inst();
        if (u == null || userId == null || scopeId == null || scopeTypeEnum == null || permissionItemInfoEnum == null) {
            return new PermissionVo();
        }
        boolean allowed = u.evaluatePermission(userId, scopeId, scopeTypeEnum, permissionItemInfoEnum);
        ScopeMemberPermissionCollectionInfo row = u.findCollectionRow(
                scopeId, scopeTypeEnum, userId, permissionItemInfoEnum.getCode());
        return new PermissionVo(
                permissionItemInfoEnum.getCode(),
                permissionItemInfoEnum.getName(),
                allowed,
                row != null ? row.getPermissionValue() : null);
    }

    /**
     * 列出 {@link PermissionItemInfoEnum} 中全部权限项在当前作用域、当前用户下的生效情况及集合表取值。
     */
    public static List<PermissionVo> getUserPermissionItemList(Long userId, Long scopeId, ScopeTypeEnum scopeTypeEnum) {
        PermissionUtils u = inst();
        if (u == null || userId == null || scopeId == null || scopeTypeEnum == null) {
            return Collections.emptyList();
        }
        List<PermissionVo> result = new ArrayList<>();
        for (PermissionItemInfoEnum def : PermissionItemInfoEnum.values()) {
            boolean allowed = u.evaluatePermission(userId, scopeId, scopeTypeEnum, def);
            ScopeMemberPermissionCollectionInfo row = u.findCollectionRow(scopeId, scopeTypeEnum, userId, def.getCode());
            result.add(new PermissionVo(def.getCode(), def.getName(), allowed, row != null ? row.getPermissionValue() : null));
        }
        return result;
    }

    public static void addUserPermissionItem(Long userId, Long scopeId, ScopeTypeEnum scopeTypeEnum,
                                             PermissionItemInfoEnum permissionItemInfoEnum) {
        addUserPermissionItem(userId, scopeId, scopeTypeEnum, permissionItemInfoEnum, "");
    }

    public static void addUserPermissionItem(Long userId, Long scopeId, ScopeTypeEnum scopeTypeEnum,
                                             PermissionItemInfoEnum permissionItemInfoEnum, String permissionValue) {
        PermissionUtils u = inst();
        if (u == null || userId == null || scopeId == null || scopeTypeEnum == null || permissionItemInfoEnum == null) {
            return;
        }
        if (!u.isPermissionScope(scopeTypeEnum)) {
            return;
        }
        if (!u.scopeEntityExists(scopeId, scopeTypeEnum)) {
            return;
        }
        if (!u.isScopeMember(scopeId, scopeTypeEnum, userId)) {
            return;
        }
        u.upsertCollectionRow(scopeId, scopeTypeEnum, userId, permissionItemInfoEnum.getCode(), permissionValue);
    }

    public static void deleteUserPermissionItem(Long userId, Long scopeId, ScopeTypeEnum scopeTypeEnum,
                                                PermissionItemInfoEnum permissionItemInfoEnum) {
        PermissionUtils u = inst();
        if (u == null || userId == null || scopeId == null || scopeTypeEnum == null || permissionItemInfoEnum == null) {
            return;
        }
        ScopeMemberPermissionCollectionInfo row = u.findCollectionRow(
                scopeId, scopeTypeEnum, userId, permissionItemInfoEnum.getCode());
        if (row != null) {
            u.permissionCollectionMapper.deleteById(row.getId());
        }
    }

    private ScopeMemberPermissionCollectionInfo findCollectionRow(Long scopeId, ScopeTypeEnum scopeType, Long userId,
                                                                    Integer permissionCode) {
        return permissionCollectionMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, scopeId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, scopeType)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, userId)
                        .eq(ScopeMemberPermissionCollectionInfo::getPermissionCode, permissionCode));
    }

    private boolean evaluatePermission(Long userId, Long scopeId, ScopeTypeEnum scopeType,
                                       PermissionItemInfoEnum def) {
        if (!isPermissionScope(scopeType)) {
            return false;
        }
        if (!scopeEntityExists(scopeId, scopeType)) {
            return false;
        }
        if (isScopeCreator(scopeId, scopeType, userId)) {
            return true;
        }
        if (!isScopeMember(scopeId, scopeType, userId)) {
            return false;
        }
        ScopeMemberPermissionCollectionInfo row = findCollectionRow(scopeId, scopeType, userId, def.getCode());
        if (row == null) {
            return false;
        }
        return isPermissionValueAllowed(row.getPermissionValue());
    }

    /**
     * {@code 0|false|no|off|disabled}（忽略大小写）视为关闭，空或其余值视为开启。
     */
    private static boolean isPermissionValueAllowed(String permissionValue) {
        if (!StringUtils.hasText(permissionValue)) {
            return true;
        }
        String v = permissionValue.trim().toLowerCase();
        return !("0".equals(v) || "false".equals(v) || "no".equals(v) || "off".equals(v) || "disabled".equals(v));
    }

    private boolean isPermissionScope(ScopeTypeEnum scopeType) {
        return scopeType == ScopeTypeEnum.WORKSPACE
                || scopeType == ScopeTypeEnum.PROJECT
                || scopeType == ScopeTypeEnum.APPLICATION;
    }

    private boolean scopeEntityExists(Long scopeId, ScopeTypeEnum scopeType) {
        return switch (scopeType) {
            case WORKSPACE -> workspaceMapper.selectById(scopeId) != null;
            case PROJECT -> projectMapper.selectById(scopeId) != null;
            case APPLICATION -> applicationMapper.selectById(scopeId) != null;
            default -> false;
        };
    }

    private boolean isScopeCreator(Long scopeId, ScopeTypeEnum scopeType, Long userId) {
        return switch (scopeType) {
            case WORKSPACE -> {
                WorkspaceInfo w = workspaceMapper.selectById(scopeId);
                yield w != null && Objects.equals(w.getCreatorId(), userId);
            }
            case PROJECT -> {
                ProjectInfo p = projectMapper.selectById(scopeId);
                yield p != null && Objects.equals(p.getCreateId(), userId);
            }
            case APPLICATION -> {
                ApplicationInfo a = applicationMapper.selectById(scopeId);
                yield a != null && Objects.equals(a.getCreateId(), userId);
            }
            default -> false;
        };
    }

    private boolean isScopeMember(Long scopeId, ScopeTypeEnum scopeType, Long userId) {
        return scopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, scopeId)
                        .eq(ScopeMembership::getScopeType, scopeType)
                        .eq(ScopeMembership::getUserId, userId)) != null;
    }

    private void upsertCollectionRow(Long scopeId, ScopeTypeEnum scopeType, Long userId, Integer permissionCode,
                                     String permissionValue) {
        String val = permissionValue != null ? permissionValue : "";
        ScopeMemberPermissionCollectionInfo existing = findCollectionRow(scopeId, scopeType, userId, permissionCode);
        if (existing == null) {
            ScopeMemberPermissionCollectionInfo row = ScopeMemberPermissionCollectionInfo.builder()
                    .scopeId(scopeId)
                    .scopeType(scopeType)
                    .userId(userId)
                    .permissionCode(permissionCode)
                    .permissionValue(val)
                    .build();
            permissionCollectionMapper.insert(row);
        } else {
            existing.setPermissionValue(val);
            permissionCollectionMapper.updateById(existing);
        }
    }
}
