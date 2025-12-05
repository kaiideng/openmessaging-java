package io.openmessaging.hub.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

/**
 * Spring Boot应用主类
 * 启动网关服务
 */
@SpringBootApplication(scanBasePackages = "io.openmessaging.hub")
public class GatewayApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
    
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 审计服务路由
                .route("audit-service", r -> r.path("/api/audit/**")
                        .filters(f -> f.stripPrefix(2))
                        .uri("http://localhost:8081"))
                // 消息服务路由
                .route("message-service", r -> r.path("/api/message/**")
                        .filters(f -> f.stripPrefix(2))
                        .uri("http://localhost:8082"))
                // 安全服务路由
                .route("security-service", r -> r.path("/api/auth/**")
                        .filters(f -> f.stripPrefix(2))
                        .uri("http://localhost:8083"))
                .build();
    }
}