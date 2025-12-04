package org.openmessaging.financial.broker.server;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.ssl.SslHandler;
import io.netty.handler.timeout.IdleStateHandler;
import org.openmessaging.financial.broker.config.BrokerConfig;
import org.openmessaging.financial.broker.config.TlsConfig;
import org.openmessaging.financial.broker.handler.MessageHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.net.ssl.SSLException;
import java.security.cert.CertificateException;
import java.util.concurrent.TimeUnit;

/**
 * Netty服务器类
 * 实现基于Netty和TLS 1.3的高性能消息服务器
 */
@Component
public class NettyServer {

    private static final Logger logger = LoggerFactory.getLogger(NettyServer.class);

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    @Resource
    private MessageHandler messageHandler;

    /**
     * 启动Netty服务器
     * @throws CertificateException 证书异常
     * @throws SSLException SSL异常
     * @throws InterruptedException 中断异常
     */
    public void start() throws CertificateException, SSLException, InterruptedException {
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();

        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, 1024)
                    .option(ChannelOption.SO_REUSEADDR, true)
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childOption(ChannelOption.SO_RCVBUF, 1024 * 64)
                    .childOption(ChannelOption.SO_SNDBUF, 1024 * 64)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) throws Exception {
                            // 添加TLS处理器
                            ch.pipeline().addLast(new SslHandler(TlsConfig.initSslContext().newEngine(ch.alloc())));
                            
                            // 添加心跳处理器
                            ch.pipeline().addLast(new IdleStateHandler(
                                    BrokerConfig.HEARTBEAT_TIMEOUT, 
                                    BrokerConfig.HEARTBEAT_INTERVAL, 
                                    0, 
                                    TimeUnit.MILLISECONDS));
                            
                            // 添加消息处理器
                            ch.pipeline().addLast(messageHandler);
                        }
                    });

            // 绑定端口并启动服务器
            ChannelFuture future = bootstrap.bind(BrokerConfig.BROKER_PORT).sync();
            logger.info("Netty server started on port {}", BrokerConfig.BROKER_PORT);
            logger.info("TLS protocol: {}", TlsConfig.getProtocol());

            // 等待服务器关闭
            future.channel().closeFuture().sync();
        } finally {
            workerGroup.shutdownGracefully();
            bossGroup.shutdownGracefully();
        }
    }

    /**
     * 停止Netty服务器
     */
    public void stop() {
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        logger.info("Netty server stopped");
    }
}