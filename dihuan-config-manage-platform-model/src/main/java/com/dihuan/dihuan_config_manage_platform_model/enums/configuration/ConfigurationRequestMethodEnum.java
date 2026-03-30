package com.dihuan.dihuan_config_manage_platform_model.enums.configuration;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.dihuan.dihuan_config_manage_platform_model.enums.BaseEnum;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ConfigurationRequestMethodEnum implements BaseEnum{

    NORMAL(0,"常规获取"),
    SCHEDULED(1,"周期性轮询获取");

    @EnumValue
    @JsonValue
    private Integer code;

    private String name;

    ConfigurationRequestMethodEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }


    @Override
    public Integer getCode() {
        return 0;
    }

    @Override
    public String getName() {
        return "";
    }
}
