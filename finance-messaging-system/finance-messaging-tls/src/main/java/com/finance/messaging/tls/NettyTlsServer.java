package com.finance.messaging.tls;

import com.finance.messaging.core.model.TradeMessage;
import com.finance.messaging.core.service.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.net.ssl.SSLEngine;
import java.util.concurrent.TimeUnit;

/**
 * Netty TLS服务器
 * 实现基于TLS 1.3的加密通信
 */
@Slf4j
@Component
public class NettyTlsServer {
    
    private final int port;
    private final SslContext sslContext;
    private final MessageService messageService;
    private final ObjectMapper objectMapper;
    
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    
    @Autowired
    public NettyTlsServer(SslContext sslContext, MessageService messageService, ObjectMapper objectMapper) {
        this.port = 8443; // 默认TLS端口
        this.sslContext = sslContext;
        this.messageService = messageService;
        this.objectMapper = objectMapper;
    }
    
    /**
     * 启动服务器
     */
    public void start() throws InterruptedException {
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();
        
        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, 1024)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) throws Exception {
                            ChannelPipeline pipeline = ch.pipeline();
                            
                            // 添加SSL处理器
                            SSLEngine sslEngine = sslContext.newEngine(ch.alloc());
                            sslEngine.setUseClientMode(false);
                            pipeline.addLast(new SslHandler(sslEngine));
                            
                            // 添加空闲状态处理器
                            pipeline.addLast(new IdleStateHandler(0, 0, 30, TimeUnit.SECONDS));
                            
                            // 添加字符串编解码器
                            pipeline.addLast(new StringDecoder());
                            pipeline.addLast(new StringEncoder());
                            
                            // 添加自定义业务处理器
                            pipeline.addLast(new TlsServerHandler(messageService, objectMapper));
                        }
                    });
            
            ChannelFuture future = bootstrap.bind(port).sync();
            log.info("Netty TLS server started on port: {}", port);
            
            future.channel().closeFuture().sync();
        } finally {
            workerGroup.shutdownGracefully();
            bossGroup.shutdownGracefully();
            log.info("Netty TLS server stopped");
        }
    }
    
    /**
     * 停止服务器
     */
    public void stop() {
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
    }
    
    /**
     * TLS服务器业务处理器
     */
    @Slf4j
    private static class TlsServerHandler extends SimpleChannelInboundHandler<String> {
        
        private final MessageService messageService;
        private final ObjectMapper objectMapper;
        
        public TlsServerHandler(MessageService messageService, ObjectMapper objectMapper) {
            this.messageService = messageService;
            this.objectMapper = objectMapper;
        }
        
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String msg) throws Exception {
            try {
                log.info("Received message: {}", msg);
                
                // 解析JSON消息为TradeMessage对象
                TradeMessage message = objectMapper.readValue(msg, TradeMessage.class);
                
                // 处理消息
                messageService.receiveMessage(message);
                
                // 发送响应
                String response = objectMapper.writeValueAsString("{\"status\": \"success\", \"messageId\": \"" + message.getMessageId() + "\"}");
                ctx.writeAndFlush(response);
                
                log.info("Message processed successfully: {}", message.getMessageId());
            } catch (Exception e) {
                log.error("Failed to process message: {}", e.getMessage(), e);
                
                // 发送错误响应
                String errorResponse = objectMapper.writeValueAsString("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
                ctx.writeAndFlush(errorResponse);
            }
        }
        
        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
            log.error("Channel exception: {}", cause.getMessage(), cause);
            ctx.close();
        }
        
        @Override
        public void channelActive(ChannelHandlerContext ctx) throws Exception {
            log.info("Client connected: {}", ctx.channel().remoteAddress());
        }
        
        @Override
        public void channelInactive(ChannelHandlerContext ctx) throws Exception {
            log.info("Client disconnected: {}", ctx.channel().remoteAddress());
        }
    }
}