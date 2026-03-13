package com.dihuan.dihuan_config_manage_platform_common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 迪幻平台配置属性
 * 
 * @author 迪幻
 */
@Data
@Component
@ConfigurationProperties(prefix = "dihuan")
public class DihuanProperties {

    /**
     * 加密密钥
     */
    private String encryptKey;

}

