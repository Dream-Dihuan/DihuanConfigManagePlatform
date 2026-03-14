package com.dihuan.dihuan_config_manage_platform_gateway.config;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 网关内部标识过滤器
 * <p>
 * 为所有经网关转发的请求添加内部标识请求头 X-Internal-Request，
 * 下游服务通过校验该请求头是否存在来防止绕过网关的直接访问。
 */
@Component
public class GatewayInternalFilter implements GlobalFilter, Ordered {

    public static final String INTERNAL_REQUEST_HEADER = "X-Internal-Request";
    public static final String INTERNAL_REQUEST_VALUE = "dihuan-gateway";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(exchange.getRequest().mutate()
                        .header(INTERNAL_REQUEST_HEADER, INTERNAL_REQUEST_VALUE)
                        .build())
                .build();
        return chain.filter(mutatedExchange);
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
