package io.openmessaging.hub.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 网关配置类
 * 配置路由和过滤器
 */
@Configuration
public class GatewayConfig {
    
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 审计服务路由
                .route("audit-service", r -> r.path("/api/audit/**")
                        .uri("http://localhost:8081"))
                // 消息服务路由
                .route("message-service", r -> r.path("/api/message/**")
                        .uri("http://localhost:8082"))
                // 安全服务路由
                .route("security-service", r -> r.path("/api/auth/**")
                        .uri("http://localhost:8083"))
                .build();
    }
}