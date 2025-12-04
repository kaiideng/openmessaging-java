package com.finance.messaging.tls;

import com.finance.messaging.core.model.TradeMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import javax.net.ssl.SSLEngine;
import java.util.concurrent.CompletableFuture;

/**
 * Netty TLS客户端
 * 实现基于TLS 1.3的加密通信
 */
@Slf4j
@Component
public class NettyTlsClient {
    
    private final String host;
    private final int port;
    private final SslContext sslContext;
    private final ObjectMapper objectMapper;
    
    private EventLoopGroup group;
    private Channel channel;
    
    @Autowired
    public NettyTlsClient(@Qualifier("clientSslContext") SslContext sslContext, ObjectMapper objectMapper) {
        this.host = "localhost"; // 默认服务器地址
        this.port = 8443; // 默认TLS端口
        this.sslContext = sslContext;
        this.objectMapper = objectMapper;
    }
    
    /**
     * 连接到服务器
     */
    public CompletableFuture<Void> connect() {
        CompletableFuture<Void> future = new CompletableFuture<>();
        
        group = new NioEventLoopGroup();
        
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(group)
                .channel(NioSocketChannel.class)
                .option(ChannelOption.TCP_NODELAY, true)
                .option(ChannelOption.SO_KEEPALIVE, true)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) throws Exception {
                        ChannelPipeline pipeline = ch.pipeline();
                        
                        // 添加SSL处理器
                        SSLEngine sslEngine = sslContext.newEngine(ch.alloc());
                        sslEngine.setUseClientMode(true);
                        pipeline.addLast(new SslHandler(sslEngine));
                        
                        // 添加字符串编解码器
                        pipeline.addLast(new StringDecoder());
                        pipeline.addLast(new StringEncoder());
                        
                        // 添加自定义业务处理器
                        pipeline.addLast(new TlsClientHandler(future, objectMapper));
                    }
                });
        
        bootstrap.connect(host, port).addListener((ChannelFutureListener) futureListener -> {
            if (futureListener.isSuccess()) {
                channel = futureListener.channel();
                log.info("Connected to server: {}:{}", host, port);
                future.complete(null);
            } else {
                log.error("Failed to connect to server: {}", futureListener.cause().getMessage());
                future.completeExceptionally(futureListener.cause());
            }
        });
        
        return future;
    }
    
    /**
     * 发送消息
     */
    public CompletableFuture<String> sendMessage(TradeMessage message) {
        CompletableFuture<String> future = new CompletableFuture<>();
        
        if (channel == null || !channel.isActive()) {
            future.completeExceptionally(new IllegalStateException("Not connected to server"));
            return future;
        }
        
        try {
            // 将消息转换为JSON字符串
            String jsonMessage = objectMapper.writeValueAsString(message);
            
            // 设置响应回调
            channel.attr(AttributeKey.valueOf("responseFuture")).set(future);
            
            // 发送消息
            channel.writeAndFlush(jsonMessage).addListener((ChannelFutureListener) futureListener -> {
                if (!futureListener.isSuccess()) {
                    log.error("Failed to send message: {}", futureListener.cause().getMessage());
                    future.completeExceptionally(futureListener.cause());
                }
            });
            
            log.info("Message sent: {}", message.getMessageId());
        } catch (Exception e) {
            log.error("Failed to serialize message: {}", e.getMessage(), e);
            future.completeExceptionally(e);
        }
        
        return future;
    }
    
    /**
     * 断开连接
     */
    public void disconnect() {
        if (channel != null) {
            channel.close().addListener(ChannelFutureListener.CLOSE);
        }
        if (group != null) {
            group.shutdownGracefully();
        }
        log.info("Disconnected from server");
    }
    
    /**
     * TLS客户端业务处理器
     */
    @Slf4j
    private static class TlsClientHandler extends SimpleChannelInboundHandler<String> {
        
        private final CompletableFuture<Void> connectFuture;
        private final ObjectMapper objectMapper;
        
        public TlsClientHandler(CompletableFuture<Void> connectFuture, ObjectMapper objectMapper) {
            this.connectFuture = connectFuture;
            this.objectMapper = objectMapper;
        }
        
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String msg) throws Exception {
            try {
                log.info("Received response: {}", msg);
                
                // 获取响应回调
                CompletableFuture<String> responseFuture = ctx.channel().attr(AttributeKey.valueOf("responseFuture")).get();
                
                if (responseFuture != null) {
                    responseFuture.complete(msg);
                    // 清除回调
                    ctx.channel().attr(AttributeKey.valueOf("responseFuture")).set(null);
                }
            } catch (Exception e) {
                log.error("Failed to process response: {}", e.getMessage(), e);
            }
        }
        
        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
            log.error("Channel exception: {}", cause.getMessage(), cause);
            
            // 完成连接回调（如果需要）
            if (!connectFuture.isDone()) {
                connectFuture.completeExceptionally(cause);
            }
            
            // 完成响应回调（如果需要）
            CompletableFuture<String> responseFuture = ctx.channel().attr(AttributeKey.valueOf("responseFuture")).get();
            if (responseFuture != null && !responseFuture.isDone()) {
                responseFuture.completeExceptionally(cause);
            }
            
            ctx.close();
        }
        
        @Override
        public void channelActive(ChannelHandlerContext ctx) throws Exception {
            log.info("Connected to server");
        }
        
        @Override
        public void channelInactive(ChannelHandlerContext ctx) throws Exception {
            log.info("Disconnected from server");
        }
    }
}