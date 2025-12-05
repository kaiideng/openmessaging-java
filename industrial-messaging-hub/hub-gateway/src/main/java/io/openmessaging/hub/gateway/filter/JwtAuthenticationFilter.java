package io.openmessaging.hub.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * JWT认证过滤器
 * 用于网关层的JWT验证
 */
@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {
    
    private static final String SECRET_KEY = "industrial-messaging-hub-secret-key";
    
    public static class Config {
        // 可以添加配置参数
    }
    
    public JwtAuthenticationFilter() {
        super(Config.class);
    }
    
    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            // 跳过认证路径
            String path = exchange.getRequest().getPath().toString();
            if (path.startsWith("/api/auth/login") || path.startsWith("/api/public/")) {
                return chain.filter(exchange);
            }
            
            // 获取JWT令牌
            String token = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (token == null || !token.startsWith("Bearer ")) {
                return onError(exchange, "Missing or invalid Authorization header", HttpStatus.UNAUTHORIZED);
            }
            
            token = token.substring(7);
            
            try {
                // 验证JWT令牌
                Claims claims = Jwts.parser()
                        .setSigningKey(SECRET_KEY.getBytes())
                        .parseClaimsJws(token)
                        .getBody();
                
                // 将用户信息添加到请求头
                exchange.getRequest().mutate()
                        .header("X-User-Id", claims.getSubject())
                        .header("X-Username", claims.get("username", String.class))
                        .header("X-Department-Id", claims.get("departmentId", String.class))
                        .header("X-Department-Name", claims.get("departmentName", String.class));
                
            } catch (Exception e) {
                return onError(exchange, "Invalid JWT token", HttpStatus.UNAUTHORIZED);
            }
            
            return chain.filter(exchange);
        };
    }
    
    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }
}