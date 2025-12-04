package org.openmessaging.financial.broker.config;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.SelfSignedCertificate;

import javax.net.ssl.SSLException;
import java.security.cert.CertificateException;

/**
 * TLS配置类
 * 配置和管理TLS 1.3加密连接
 */
public class TlsConfig {

    private static final String PROTOCOL = "TLSv1.3";
    private static SslContext sslContext;

    /**
     * 初始化TLS上下文
     * @return SslContext实例
     * @throws SSLException SSL异常
     * @throws CertificateException 证书异常
     */
    public static SslContext initSslContext() throws SSLException, CertificateException {
        if (sslContext == null) {
            // 使用自签名证书（生产环境应该使用CA颁发的证书）
            SelfSignedCertificate ssc = new SelfSignedCertificate();
            sslContext = SslContextBuilder.forServer(ssc.certificate(), ssc.privateKey())
                    .protocols(PROTOCOL)
                    .build();
        }
        return sslContext;
    }

    /**
     * 获取TLS上下文
     * @return SslContext实例
     */
    public static SslContext getSslContext() {
        return sslContext;
    }

    /**
     * 获取支持的TLS协议
     * @return 协议名称
     */
    public static String getProtocol() {
        return PROTOCOL;
    }
}