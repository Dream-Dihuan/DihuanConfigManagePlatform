package com.dihuan.dihuan_config_manage_platform_model.enums.configuration;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 配置环境（与库表 {@code configuration_info.environment} 整型取值一致）
 */
@Getter
@Schema(description = "配置环境：0-默认 1-开发 2-测试 3-生产")
public enum ConfigurationEnvironmentEnum {

    DEFAULT(0),
    DEVELOPMENT(1),
    TEST(2),
    PRODUCTION(3);

    private final int code;

    ConfigurationEnvironmentEnum(int code) {
        this.code = code;
    }

    public static boolean isValid(Integer code) {
        if (code == null) {
            return false;
        }
        for (ConfigurationEnvironmentEnum e : values()) {
            if (e.code == code) {
                return true;
            }
        }
        return false;
    }
}
