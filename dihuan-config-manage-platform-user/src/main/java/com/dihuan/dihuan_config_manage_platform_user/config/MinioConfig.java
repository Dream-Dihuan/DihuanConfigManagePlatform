package com.dihuan.dihuan_config_manage_platform_user.config;

import io.minio.MinioClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;

/**
 * MinIO 客户端
 */
@Configuration
public class MinioConfig {

    @Bean
    public MinioClient minioClient(MinioProperties props) {
        URI uri = URI.create(props.getEndpoint().replaceAll("/$", ""));
        String host = uri.getHost();
        int port = uri.getPort() > 0 ? uri.getPort() : ("https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80);
        boolean secure = "https".equalsIgnoreCase(uri.getScheme());
        return MinioClient.builder()
                .endpoint(host, port, secure)
                .credentials(props.getAccessKey(), props.getSecretKey())
                .build();
    }
}
