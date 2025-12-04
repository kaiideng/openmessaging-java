package com.finance.messaging.tls;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.SslProvider;
import io.netty.handler.ssl.util.SelfSignedCertificate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.SSLException;
import java.security.cert.CertificateException;

/**
 * TLS配置类
 * 配置TLS 1.3加密连接
 */
@Slf4j
@Configuration
public class TlsConfiguration {
    
    /**
     * 创建SSL上下文
     */
    @Bean
    public SslContext sslContext() {
        try {
            // 生成自签名证书（实际应用中应使用CA签发的证书）
            SelfSignedCertificate ssc = new SelfSignedCertificate();
            
            // 配置SSL上下文，使用TLS 1.3
            return SslContextBuilder.forServer(ssc.certificate(), ssc.privateKey())
                    .sslProvider(SslProvider.JDK)
                    .protocols("TLSv1.3")
                    .build();
        } catch (CertificateException | SSLException e) {
            log.error("Failed to create SSL context: {}", e.getMessage(), e);
            throw new RuntimeException("SSL context creation failed", e);
        }
    }
    
    /**
     * 创建客户端SSL上下文
     */
    @Bean(name = "clientSslContext")
    public SslContext clientSslContext() {
        try {
            // 配置客户端SSL上下文，使用TLS 1.3
            return SslContextBuilder.forClient()
                    .sslProvider(SslProvider.JDK)
                    .protocols("TLSv1.3")
                    .trustManager(null) // 信任所有证书（实际应用中应配置信任的CA证书）
                    .build();
        } catch (SSLException e) {
            log.error("Failed to create client SSL context: {}", e.getMessage(), e);
            throw new RuntimeException("Client SSL context creation failed", e);
        }
    }
}