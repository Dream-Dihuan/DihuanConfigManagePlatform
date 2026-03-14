package com.dihuan.dihuan_config_manage_platform_user.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * user 模块 WebMvc 配置
 * <p>
 * 注册内部请求拦截器，防止绕过网关直接访问。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new InternalRequestInterceptor())
                .addPathPatterns("/**")
                // Knife4j 文档路径放行（网关聚合时直接请求 /v3/api-docs）
                .excludePathPatterns(
                );
    }
}
