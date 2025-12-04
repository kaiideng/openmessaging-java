/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.openmessaging.broker.network;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.codec.serialization.ClassResolvers;
import io.netty.handler.codec.serialization.ObjectDecoder;
import io.netty.handler.codec.serialization.ObjectEncoder;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.SelfSignedCertificate;
import io.openmessaging.broker.config.BrokerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.security.cert.CertificateException;

/**
 * Netty Server for handling high-performance TCP connections
 */
@Component
public class NettyServer {

    private static final Logger logger = LoggerFactory.getLogger(NettyServer.class);

    @Autowired
    private BrokerConfig brokerConfig;

    @Autowired
    private BrokerChannelHandler brokerChannelHandler;

    private NioEventLoopGroup bossGroup;
    private NioEventLoopGroup workerGroup;
    private ChannelFuture channelFuture;

    /**
     * Start the Netty server
     */
    @PostConstruct
    public void start() {
        logger.info("Starting Netty server on {}:{}", brokerConfig.getHost(), brokerConfig.getPort());

        // Configure SSL.
        final SslContext sslCtx;
        try {
            SelfSignedCertificate ssc = new SelfSignedCertificate();
            sslCtx = SslContextBuilder.forServer(ssc.certificate(), ssc.privateKey()).build();
        } catch (CertificateException e) {
            logger.error("Failed to create SSL context", e);
            throw new RuntimeException(e);
        }

        bossGroup = new NioEventLoopGroup(brokerConfig.getBossThreadCount());
        workerGroup = new NioEventLoopGroup(brokerConfig.getWorkerThreadCount());

        try {
            ServerBootstrap b = new ServerBootstrap();
            b.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, brokerConfig.getSoBacklog())
                    .handler(new LoggingHandler(LogLevel.INFO))
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        public void initChannel(SocketChannel ch) throws Exception {
                            ChannelPipeline p = ch.pipeline();
                            p.addLast(sslCtx.newHandler(ch.alloc()));
                            p.addLast(new LengthFieldBasedFrameDecoder(
                                    brokerConfig.getMaxMessageSize(), 0, 4, 0, 4));
                            p.addLast(new LengthFieldPrepender(4));
                            p.addLast(new ObjectEncoder());
                            p.addLast(new ObjectDecoder(
                                    brokerConfig.getMaxMessageSize(),
                                    ClassResolvers.cacheDisabled(null)));
                            p.addLast(brokerChannelHandler);
                        }
                    })
                    .childOption(ChannelOption.TCP_NODELAY, brokerConfig.isTcpNoDelay())
                    .childOption(ChannelOption.SO_KEEPALIVE, brokerConfig.isSoKeepalive())
                    .childOption(ChannelOption.SO_RCVBUF, brokerConfig.getSoRcvbuf())
                    .childOption(ChannelOption.SO_SNDBUF, brokerConfig.getSoSndbuf());

            // Bind and start to accept incoming connections.
            channelFuture = b.bind(brokerConfig.getHost(), brokerConfig.getPort()).sync();
            logger.info("Netty server started successfully on {}:{}", 
                    brokerConfig.getHost(), brokerConfig.getPort());

            // Wait until the server socket is closed.
            // channelFuture.channel().closeFuture().sync();
        } catch (InterruptedException e) {
            logger.error("Failed to start Netty server", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Stop the Netty server
     */
    @PreDestroy
    public void stop() {
        logger.info("Stopping Netty server");

        if (channelFuture != null) {
            channelFuture.channel().close();
        }

        workerGroup.shutdownGracefully();
        bossGroup.shutdownGracefully();

        logger.info("Netty server stopped successfully");
    }

    /**
     * Get the current channel future
     */
    public ChannelFuture getChannelFuture() {
        return channelFuture;
    }
}