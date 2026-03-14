package com.dihuan.dihuan_config_manage_platform_user.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 内部请求拦截器
 * <p>
 * 校验请求头 X-Internal-Request 是否包含网关标识，
 * 防止绕过网关直接访问业务服务接口。
 * 生产环境应配合网络防火墙使用，此拦截器作为代码层面的二次防护。
 */
public class InternalRequestInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(InternalRequestInterceptor.class);

    public static final String INTERNAL_HEADER = "X-Internal-Request";
    public static final String INTERNAL_VALUE = "dihuan-gateway";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String headerValue = request.getHeader(INTERNAL_HEADER);
        if (!INTERNAL_VALUE.equals(headerValue)) {
            logger.warn("【安全拦截】拒绝非网关请求，来源IP：{}，路径：{}", request.getRemoteAddr(), request.getRequestURI());
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":403,\"message\":\"禁止直接访问，请通过网关\"}");
            return false;
        }
        return true;
    }
}
