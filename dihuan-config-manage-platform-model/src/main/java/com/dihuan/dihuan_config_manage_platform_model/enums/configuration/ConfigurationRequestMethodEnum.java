package com.dihuan.dihuan_config_manage_platform_model.enums.configuration;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ConfigurationRequestMethodEnum implements BaseEnum {

    NORMAL(0, "常规获取"),
    SCHEDULED(1, "周期性轮询获取");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String name;

    ConfigurationRequestMethodEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ConfigurationRequestMethodEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ConfigurationRequestMethodEnum e : values()) {
            if (e.code.equals(code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Unknown configuration request method code: " + code);
    }


    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getName() {
        return name;
    }
}
