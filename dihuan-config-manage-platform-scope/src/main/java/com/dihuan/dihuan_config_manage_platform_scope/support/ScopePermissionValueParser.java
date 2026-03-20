package com.dihuan.dihuan_config_manage_platform_scope.support;

import org.springframework.util.StringUtils;

/**
 * 解析 {@code scope_member_permission_collection_info.permission_value} 是否表示「允许」。
 */
public final class ScopePermissionValueParser {

    private ScopePermissionValueParser() {
    }

    /**
     * {@code 0|false|no|off|disabled}（忽略大小写）视为关闭，空或其余值视为开启。
     */
    public static boolean isAllowed(String permissionValue) {
        if (!StringUtils.hasText(permissionValue)) {
            return true;
        }
        String v = permissionValue.trim().toLowerCase();
        return !("0".equals(v) || "false".equals(v) || "no".equals(v) || "off".equals(v) || "disabled".equals(v));
    }
}
