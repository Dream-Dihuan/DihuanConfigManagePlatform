package com.dihuan.dihuan_config_manage_platform_model.enums.scope;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 资源/容器维度类型（历史命名；权限项定义已迁至 {@link com.dihuan.dihuan_config_manage_platform_model.permission.PermissionItemInfoEnum}）。
 */
@Getter
@AllArgsConstructor
public enum PermissionScopeTypeEnum implements BaseEnum {

    WORKSPACE(1, "工作域"),
    PROJECT(2, "项目"),
    APPLICATION(3, "应用"),
    CONFIG(4, "配置");

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static PermissionScopeTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PermissionScopeTypeEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Unknown permission item type code: " + code);
    }

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String name;
}
