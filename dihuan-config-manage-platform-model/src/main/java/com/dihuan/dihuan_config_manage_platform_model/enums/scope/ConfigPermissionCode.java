package com.dihuan.dihuan_config_manage_platform_model.enums.scope;

import lombok.Getter;

/**
 * 配置对象权限项代码（对象类型见 {@code PermissionItemTypeEnum#CONFIG}）。
 */
@Getter
public enum ConfigPermissionCode {

    VIEW("config.view"),
    CREATE("config.create"),
    UPDATE("config.update"),
    DELETE("config.delete");

    private final String code;

    ConfigPermissionCode(String code) {
        this.code = code;
    }
}
