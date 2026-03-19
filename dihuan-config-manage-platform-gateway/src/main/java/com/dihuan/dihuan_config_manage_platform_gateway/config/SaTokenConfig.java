package com.dihuan.dihuan_config_manage_platform_gateway.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;

/**
 * Sa-Token WebFlux 全局鉴权过滤器配置
 * <p>
 * 使用 SaReactorFilter（响应式版本），在网关层统一校验登录状态。
 * Order(-100) 确保在 CorsWebFilter(-101) 之后执行，OPTIONS 预检请求不会被拦截。
 */
@Configuration
public class SaTokenConfig {

    @Bean
    @Order(-100)
    public SaReactorFilter getSaReactorFilter() {
        return new SaReactorFilter()
                .addInclude("/**")
                // 文档相关路径完全跳过 Sa-Token，由 knife4j basic auth 独立保护
                .addExclude(
                        "/doc.html",
                        "/webjars/**",
                        // 直接路径（knife4j 内部端点）
                        "/v3/api-docs",
                        "/v3/api-docs/**",
                        "/swagger-resources",
                        "/swagger-resources/**",
                        // 经网关路由的各服务 api-docs 路径，如 /api/user/v3/api-docs/default
                        // * 匹配单个路径段（user、config 等），** 在末尾匹配剩余路径（PathPatternParser 合法）
                        "/api/*/v3/api-docs",
                        "/api/*/v3/api-docs/**",
                        "/actuator/**"
                )
                .setAuth(obj -> {
                    // 业务接口白名单（无需登录可访问）
                    SaRouter.match("/**")
                            .notMatch(
                                    "/api/user/login",
                                    "/api/user/register",
                                    "/api/user/resetPassword",
                                    "/api/user/email/registerCode",
                                    "/api/user/email/resetPasswordCode"
                            )
                            .check(r -> StpUtil.checkLogin());
                })
                .setError(e -> {
                    // Sa-Token 异常统一转换为 JSON 响应
                    if (e instanceof NotLoginException) {
                        return buildJson(401, "未登录，请先登录");
                    }
                    return buildJson(HttpStatus.UNAUTHORIZED.value(), e.getMessage());
                });
    }

    private String buildJson(int code, String message) {
        return "{\"code\":" + code + ",\"message\":\"" + message + "\"}";
    }
}
