package com.dihuan.dihuan_config_manage_platform_model.enums.scope;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 群组/权限作用域类型（与库中 scope_type 整型一致：1-workspace / 2-project / 3-application）。
 * 编码与 {@link com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum} 前三项一致，便于与 resource_relation 对照。
 *
 * @author 迪幻
 */
@Getter
@AllArgsConstructor
public enum ScopeTypeEnum implements BaseEnum {

    WORKSPACE(1, "工作域"),
    PROJECT(2, "项目"),
    APPLICATION(3, "应用");

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ScopeTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ScopeTypeEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Unknown scope type code: " + code);
    }

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String name;

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getName() {
        return name;
    }
}
