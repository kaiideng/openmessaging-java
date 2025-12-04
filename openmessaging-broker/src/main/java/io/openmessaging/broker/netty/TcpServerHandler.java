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

import io.openmessaging.broker.service.MessageService;
import io.openmessaging.broker.manager.ClusterManager;
import io.openmessaging.broker.protocol.MessageProtocol;
import io.openmessaging.broker.protocol.ProtocolFactory;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleStateEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * TCP服务器业务处理器
 */
public class TcpServerHandler extends SimpleChannelInboundHandler<Object> {

    private static final Logger logger = LoggerFactory.getLogger(TcpServerHandler.class);
    private final MessageService messageService;
    private final ClusterManager clusterManager;
    private final AtomicInteger connectionCount;

    private MessageProtocol protocol;
    private String consumerId;

    public TcpServerHandler(MessageService messageService, ClusterManager clusterManager, AtomicInteger connectionCount) {
        this.messageService = messageService;
        this.clusterManager = clusterManager;
        this.connectionCount = connectionCount;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        int currentCount = connectionCount.incrementAndGet();
        logger.info("New connection established: {}, total connections: {}", ctx.channel().remoteAddress(), currentCount);

        // 初始化协议处理器
        protocol = ProtocolFactory.createProtocol();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);
        int currentCount = connectionCount.decrementAndGet();
        logger.info("Connection closed: {}, total connections: {}", ctx.channel().remoteAddress(), currentCount);

        // 清理资源
        if (consumerId != null) {
            // 取消所有订阅
            messageService.getAllTopics().forEach(topic -> {
                messageService.unsubscribeTopic(consumerId, topic);
            });
        }
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg == null) {
            return;
        }

        try {
            // 使用协议处理器处理消息
            Object response = protocol.handleMessage(msg, messageService, clusterManager, consumerId);

            // 如果有响应，发送回客户端
            if (response != null) {
                ctx.writeAndFlush(response);
            }

            // 更新消费者ID（如果是连接请求）
            if (protocol.isConnectionRequest(msg)) {
                consumerId = protocol.getConsumerId(msg);
                logger.info("Consumer connected: {} from {}", consumerId, ctx.channel().remoteAddress());
            }
        } catch (Exception e) {
            logger.error("Failed to handle message from {}", ctx.channel().remoteAddress(), e);
            // 发送错误响应
            Object errorResponse = protocol.createErrorResponse(e.getMessage());
            if (errorResponse != null) {
                ctx.writeAndFlush(errorResponse);
            }
        }
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        super.userEventTriggered(ctx, evt);

        // 处理空闲状态事件，关闭长时间无操作的连接
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent e = (IdleStateEvent) evt;
            switch (e.state()) {
                case READER_IDLE:
                    logger.info("Connection idle (no read), closing: {}", ctx.channel().remoteAddress());
                    ctx.close();
                    break;
                case WRITER_IDLE:
                    // 可以发送心跳包
                    break;
                case ALL_IDLE:
                    logger.info("Connection idle (no read/write), closing: {}", ctx.channel().remoteAddress());
                    ctx.close();
                    break;
            }
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        logger.error("Exception caught from connection: {}", ctx.channel().remoteAddress(), cause);
        ctx.close();
    }
}
