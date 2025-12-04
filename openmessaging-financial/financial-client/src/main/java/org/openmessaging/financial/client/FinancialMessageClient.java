package org.openmessaging.financial.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import org.openmessaging.financial.common.model.TransactionMessage;
import org.openmessaging.financial.common.util.MessageSerializer;
import org.openmessaging.financial.common.util.MessageSigner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.SSLException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 金融交易消息客户端
 * 实现与broker的TLS 1.3加密连接和消息发送功能
 */
public class FinancialMessageClient {

    private static final Logger logger = LoggerFactory.getLogger(FinancialMessageClient.class);

    private static final String BROKER_HOST = "localhost";
    private static final int BROKER_PORT = 8888;
    private static final String TLS_PROTOCOL = "TLSv1.3";

    private final EventLoopGroup group;
    private final Bootstrap bootstrap;
    private final SslContext sslContext;

    private ChannelFuture channelFuture;

    public FinancialMessageClient() throws SSLException {
        group = new NioEventLoopGroup();
        bootstrap = new Bootstrap();

        // 初始化TLS上下文（信任所有证书，生产环境应该使用信任的证书）
        sslContext = SslContextBuilder.forClient()
                .trustManager(InsecureTrustManagerFactory.INSTANCE)
                .protocols(TLS_PROTOCOL)
                .build();

        bootstrap.group(group)
                .channel(NioSocketChannel.class)
                .option(ChannelOption.TCP_NODELAY, true)
                .option(ChannelOption.SO_KEEPALIVE, true)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) throws Exception {
                        ch.pipeline().addLast(sslContext.newHandler(ch.alloc(), BROKER_HOST, BROKER_PORT));
                        ch.pipeline().addLast(new ClientMessageHandler());
                    }
                });
    }

    /**
     * 连接到broker
     * @return true if connection successful, false otherwise
     */
    public boolean connect() {
        try {
            channelFuture = bootstrap.connect(BROKER_HOST, BROKER_PORT).sync();
            logger.info("Connected to broker: {}:{}", BROKER_HOST, BROKER_PORT);
            return true;
        } catch (InterruptedException e) {
            logger.error("Failed to connect to broker", e);
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 发送交易消息
     * @param message 交易消息
     * @return true if send successful, false otherwise
     */
    public boolean sendMessage(TransactionMessage message) {
        if (channelFuture == null || !channelFuture.channel().isActive()) {
            logger.error("Channel not connected");
            return false;
        }

        try {
            // 设置发送时间
            message.setSendTime(LocalDateTime.now());
            
            // 生成消息签名
            message.setSignature(MessageSigner.sign(message));

            // 序列化消息
            byte[] messageBytes = MessageSerializer.serialize(message);

            // 发送消息
            channelFuture.channel().writeAndFlush(messageBytes);
            logger.info("Message sent successfully: {}", message.getMessageId());
            return true;
        } catch (IOException e) {
            logger.error("Failed to send message", e);
            return false;
        }
    }

    /**
     * 断开与broker的连接
     */
    public void disconnect() {
        try {
            if (channelFuture != null && channelFuture.channel().isActive()) {
                channelFuture.channel().close().sync();
            }
        } catch (InterruptedException e) {
            logger.error("Failed to disconnect", e);
            Thread.currentThread().interrupt();
        } finally {
            group.shutdownGracefully();
        }
        logger.info("Disconnected from broker");
    }

    /**
     * 等待连接关闭
     * @throws InterruptedException 中断异常
     */
    public void awaitClose() throws InterruptedException {
        if (channelFuture != null) {
            channelFuture.channel().closeFuture().await();
        }
    }

    /**
     * 检查连接状态
     * @return true if connected, false otherwise
     */
    public boolean isConnected() {
        return channelFuture != null && channelFuture.channel().isActive();
    }
}