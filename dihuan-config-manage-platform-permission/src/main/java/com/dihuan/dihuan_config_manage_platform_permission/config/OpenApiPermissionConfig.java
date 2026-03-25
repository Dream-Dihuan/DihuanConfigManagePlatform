package com.dihuan.dihuan_config_manage_platform_permission.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / SpringDoc 文档：服务说明与 Sa-Token 请求头（与网关、其他微服务一致）。
 */
@Configuration
public class OpenApiPermissionConfig {

    public static final String TOKEN_HEADER = "dihuan_config_manage_platform_token";

    @Bean
    public OpenAPI permissionServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("权限服务")
                        .description("permission_record 查询；经网关访问前缀 /api/permission，须携带 Sa-Token 请求头")
                        .version("1.0")
                        .contact(new Contact().name("迪幻")))
                .components(new Components().addSecuritySchemes("sa-token",
                        new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name(TOKEN_HEADER)
                                .description("登录后由网关或用户服务下发的 Token，与网关 sa-token.token-name 一致")))
                .addSecurityItem(new SecurityRequirement().addList("sa-token"));
    }
}
