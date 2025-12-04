package org.openmessaging.financial.broker;

import org.openmessaging.financial.broker.server.NettyServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import javax.annotation.Resource;
import java.security.cert.CertificateException;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.SelfSignedCertificate;

@SpringBootApplication
public class FinancialBrokerApplication {

    @Resource
    private NettyServer nettyServer;

    public static void main(String[] args) throws CertificateException {
        ApplicationContext context = SpringApplication.run(FinancialBrokerApplication.class, args);
        
        // 启动Netty服务器
        NettyServer nettyServer = context.getBean(NettyServer.class);
        try {
            nettyServer.start();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}