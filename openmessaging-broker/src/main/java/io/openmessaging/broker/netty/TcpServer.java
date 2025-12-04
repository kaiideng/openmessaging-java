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
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.openmessaging.broker.netty;

import io.openmessaging.broker.config.BrokerConfig;
import io.openmessaging.broker.service.MessageService;
import io.openmessaging.broker.manager.ClusterManager;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.codec.serialization.ClassResolvers;
import io.netty.handler.codec.serialization.ObjectDecoder;
import io.netty.handler.codec.serialization.ObjectEncoder;
import io.netty.handler.timeout.IdleStateHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 基于Netty的TCP服务器，支持百万级长连接
 */
public class TcpServer {

    private static final Logger logger = LoggerFactory.getLogger(TcpServer.class);
    private final BrokerConfig config;
    private final MessageService messageService;
    private final ClusterManager clusterManager;

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private Channel serverChannel;

    // 连接计数器
    private final AtomicInteger connectionCount = new AtomicInteger(0);

    public TcpServer(BrokerConfig config, MessageService messageService, ClusterManager clusterManager) {
        this.config = config;
        this.messageService = messageService;
        this.clusterManager = clusterManager;
    }

    public void start() throws Exception {
        // 配置Netty线程组
        bossGroup = new NioEventLoopGroup(config.getTcpBossThreads());
        workerGroup = new NioEventLoopGroup(config.getTcpWorkerThreads());

        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, config.getTcpBacklog())
                    .option(ChannelOption.SO_REUSEADDR, true)
                    .option(ChannelOption.SO_RCVBUF, 1024 * 64)
                    .option(ChannelOption.SO_SNDBUF, 1024 * 64)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childOption(ChannelOption.SO_RCVBUF, 1024 * 64)
                    .childOption(ChannelOption.SO_SNDBUF, 1024 * 64)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        public void initChannel(SocketChannel ch) throws Exception {
                            ChannelPipeline pipeline = ch.pipeline();

                            // 添加空闲状态处理器，检测心跳
                            pipeline.addLast(new IdleStateHandler(0, 0, config.getTcpSoTimeout() / 1000));

                            // 添加长度字段编解码器，解决粘包拆包问题
                            pipeline.addLast(new LengthFieldBasedFrameDecoder(
                                    Integer.MAX_VALUE, 0, 4, 0, 4));
                            pipeline.addLast(new LengthFieldPrepender(4));

                            // 添加对象编解码器
                            pipeline.addLast(new ObjectEncoder());
                            pipeline.addLast(new ObjectDecoder(
                                    Integer.MAX_VALUE, ClassResolvers.cacheDisabled(null)));

                            // 添加自定义业务处理器
                            pipeline.addLast(new TcpServerHandler(messageService, clusterManager, connectionCount));
                        }
                    });

            // 启动服务器
            ChannelFuture future = bootstrap.bind(config.getTcpPort()).sync();
            logger.info("TCP server bound to port {}", config.getTcpPort());

            // 更新集群节点的连接数
            updateClusterNodeConnections();

            // 等待服务器关闭
            serverChannel = future.channel();
            serverChannel.closeFuture().sync();
        } finally {
            workerGroup.shutdownGracefully();
            bossGroup.shutdownGracefully();
        }
    }

    public void stop() {
        if (serverChannel != null) {
            serverChannel.close();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        logger.info("TCP server stopped");
    }

    /**
     * 更新集群节点的连接数
     */
    private void updateClusterNodeConnections() {
        // 定期更新连接数到集群管理
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(5000); // 每5秒更新一次
                    int currentConnections = connectionCount.get();
                    updateNodeConnections(currentConnections);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    logger.error("Failed to update node connections", e);
                }
            }
        }).start();
    }

    /**
     * 更新节点连接数
     */
    private void updateNodeConnections(int connections) {
        try {
            // 更新本地节点信息
            io.openmessaging.broker.model.ClusterNode selfNode = clusterManager.getNodeInfo(config.getBrokerId());
            if (selfNode != null) {
                selfNode.setConnections(connections);
            }
        } catch (Exception e) {
            logger.error("Failed to update self node connections", e);
        }
    }

    public int getConnectionCount() {
        return connectionCount.get();
    }
}
