package com.dihuan.dihuan_config_manage_platform_user.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MinIO 配置（endpoint 不含 bucket；对外访问 URL 用于写入 avatar_url）
 */
@Data
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {

    /**
     * 如 http://127.0.0.1:9000
     */
    private String endpoint = "http://127.0.0.1:9000";

    private String accessKey = "";

    private String secretKey = "";

    private String bucket = "dihuan";

    /**
     * 浏览器/前端访问文件时的 URL 前缀，须与实际上传后访问路径一致。
     * 例如 path 风格：http://127.0.0.1:9000/dihuan
     */
    private String publicUrlPrefix = "http://127.0.0.1:9000/dihuan";

    /**
     * 是否为桶设置匿名可读（GetObject），便于头像 URL 直接在浏览器访问
     */
    private boolean publicReadBucket = true;
}
