package com.dihuan.dihuan_config_manage_platform_model.enums.configuration;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 配置内容类型（与库表 {@code configuration_info.type} 整型取值一致）
 */
@Getter
@Schema(description = "配置类别：0-默认 1-JSON 2-YAML")
public enum ConfigurationTypeEnum {

    DEFAULT(0),
    JSON(1),
    YAML(2);

    private final int code;

    ConfigurationTypeEnum(int code) {
        this.code = code;
    }

    public static boolean isValid(Integer code) {
        if (code == null) {
            return false;
        }
        for (ConfigurationTypeEnum e : values()) {
            if (e.code == code) {
                return true;
            }
        }
        return false;
    }
}
