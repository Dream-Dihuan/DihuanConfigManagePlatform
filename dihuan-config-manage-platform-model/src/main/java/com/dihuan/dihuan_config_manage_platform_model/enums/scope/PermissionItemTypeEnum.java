package com.dihuan.dihuan_config_manage_platform_model.enums.scope;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 权限项对象类型（表 {@code scope_permission_item_info.item_type}）。
 */
@Getter
@AllArgsConstructor
public enum PermissionItemTypeEnum implements BaseEnum {

    WORKSPACE(1, "工作域"),
    PROJECT(2, "项目"),
    APPLICATION(3, "应用"),
    CONFIG(4, "配置");

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static PermissionItemTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PermissionItemTypeEnum e : values()) {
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
