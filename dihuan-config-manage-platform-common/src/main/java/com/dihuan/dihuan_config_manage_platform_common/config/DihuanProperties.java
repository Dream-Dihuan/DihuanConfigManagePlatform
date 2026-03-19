package com.dihuan.dihuan_config_manage_platform_common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 迪幻平台配置属性。
 * encryptKey 为可选：不配置时 EncryptionUtil 使用内置默认密钥，各微服务无需重复配置。
 *
 * @author 迪幻
 */
@Data
@Component
@ConfigurationProperties(prefix = "dihuan")
public class DihuanProperties {

    /**
     * 加密密钥（可选）。不配置时使用 EncryptionUtil 中的默认密钥。
     */
    private String encryptKey;

}

