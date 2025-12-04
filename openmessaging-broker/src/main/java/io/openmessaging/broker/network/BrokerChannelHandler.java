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

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.openmessaging.Message;
import io.openmessaging.broker.deduplication.DeduplicationService;
import io.openmessaging.broker.message.MessageService;
import io.openmessaging.broker.model.Request;
import io.openmessaging.broker.model.Response;
import io.openmessaging.broker.model.RequestType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * ChannelHandler for processing broker requests and responses
 */
@Component
public class BrokerChannelHandler extends SimpleChannelInboundHandler<Request> {

    private static final Logger logger = LoggerFactory.getLogger(BrokerChannelHandler.class);

    @Autowired
    private MessageService messageService;

    @Autowired
    private DeduplicationService deduplicationService;

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        logger.info("New connection established: {}", ctx.channel().remoteAddress());
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        logger.info("Connection closed: {}", ctx.channel().remoteAddress());
        super.channelInactive(ctx);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Request request) throws Exception {
        logger.debug("Received request: {} from {}", request.getType(), ctx.channel().remoteAddress());

        Response response = new Response();
        response.setRequestId(request.getRequestId());

        try {
            switch (request.getType()) {
                case SEND_MESSAGE:
                    handleSendMessage(ctx, request, response);
                    break;
                case SUBSCRIBE:
                    handleSubscribe(ctx, request, response);
                    break;
                case UNSUBSCRIBE:
                    handleUnsubscribe(ctx, request, response);
                    break;
                case PULL_MESSAGE:
                    handlePullMessage(ctx, request, response);
                    break;
                case ACK_MESSAGE:
                    handleAckMessage(ctx, request, response);
                    break;
                case QUERY_MESSAGE:
                    handleQueryMessage(ctx, request, response);
                    break;
                case BROADCAST_MESSAGE:
                    handleBroadcastMessage(ctx, request, response);
                    break;
                case RECOVER_MESSAGE:
                    handleRecoverMessage(ctx, request, response);
                    break;
                case GET_STATS:
                    handleGetStats(ctx, request, response);
                    break;
                case GET_TOPOLOGY:
                    handleGetTopology(ctx, request, response);
                    break;
                case GET_CACHED_MESSAGES:
                    handleGetCachedMessages(ctx, request, response);
                    break;
                case REPLAY_MESSAGE:
                    handleReplayMessage(ctx, request, response);
                    break;
                default:
                    response.setSuccess(false);
                    response.setErrorMessage("Unsupported request type: " + request.getType());
                    logger.warn("Unsupported request type: {} from {}", 
                            request.getType(), ctx.channel().remoteAddress());
            }
        } catch (Exception e) {
            response.setSuccess(false);
            response.setErrorMessage("Request processing failed: " + e.getMessage());
            logger.error("Failed to process request: {} from {}", 
                    request.getType(), ctx.channel().remoteAddress(), e);
        }

        ctx.writeAndFlush(response);
        logger.debug("Sent response: {} to {}", response.isSuccess() ? "success" : "failure", 
                ctx.channel().remoteAddress());
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        logger.error("Exception caught in channel handler: {}", ctx.channel().remoteAddress(), cause);
        ctx.close();
    }

    private void handleSendMessage(ChannelHandlerContext ctx, Request request, Response response) {
        Message message = (Message) request.getData();
        String messageId = messageService.sendMessage(message);
        response.setSuccess(true);
        response.setData(messageId);
        logger.info("Message sent successfully: {} from {}", messageId, ctx.channel().remoteAddress());
    }

    private void handleSubscribe(ChannelHandlerContext ctx, Request request, Response response) {
        String topic = (String) request.getData();
        messageService.subscribe(topic, ctx.channel());
        response.setSuccess(true);
        logger.info("Subscribed to topic: {} from {}", topic, ctx.channel().remoteAddress());
    }

    private void handleUnsubscribe(ChannelHandlerContext ctx, Request request, Response response) {
        String topic = (String) request.getData();
        messageService.unsubscribe(topic, ctx.channel());
        response.setSuccess(true);
        logger.info("Unsubscribed from topic: {} from {}", topic, ctx.channel().remoteAddress());
    }

    private void handlePullMessage(ChannelHandlerContext ctx, Request request, Response response) {
        String topic = (String) request.getData();
        Message message = messageService.pullMessage(topic);
        response.setSuccess(true);
        response.setData(message);
        logger.debug("Message pulled: {} for topic: {} from {}", 
                message != null ? message.headers().getMessageId() : "null", 
                topic, ctx.channel().remoteAddress());
    }

    private void handleAckMessage(ChannelHandlerContext ctx, Request request, Response response) {
        String messageId = (String) request.getData();
        messageService.ackMessage(messageId);
        response.setSuccess(true);
        logger.info("Message acknowledged: {} from {}", messageId, ctx.channel().remoteAddress());
    }

    private void handleQueryMessage(ChannelHandlerContext ctx, Request request, Response response) {
        String messageId = (String) request.getData();
        Message message = messageService.queryMessage(messageId);
        response.setSuccess(true);
        response.setData(message);
        logger.debug("Message queried: {} from {}", messageId, ctx.channel().remoteAddress());
    }

    private void handleBroadcastMessage(ChannelHandlerContext ctx, Request request, Response response) {
        Message message = (Message) request.getData();
        messageService.broadcastMessage(message);
        response.setSuccess(true);
        logger.info("Message broadcast: {} from {}", 
                message.headers().get("MESSAGE_ID"), ctx.channel().remoteAddress());
    }

    private void handleRecoverMessage(ChannelHandlerContext ctx, Request request, Response response) {
        String topic = (String) request.getData();
        messageService.recoverMessages(topic);
        response.setSuccess(true);
        logger.info("Messages recovered for topic: {} from {}", topic, ctx.channel().remoteAddress());
    }

    private void handleGetStats(ChannelHandlerContext ctx, Request request, Response response) {
        MessageService.BrokerStats stats = messageService.getStats();
        response.setSuccess(true);
        response.setData(stats);
        logger.debug("Stats requested from {}", ctx.channel().remoteAddress());
    }

    private void handleGetTopology(ChannelHandlerContext ctx, Request request, Response response) {
        MessageService.ClusterTopology topology = messageService.getTopology();
        response.setSuccess(true);
        response.setData(topology);
        logger.debug("Topology requested from {}", ctx.channel().remoteAddress());
    }

    private void handleGetCachedMessages(ChannelHandlerContext ctx, Request request, Response response) {
        Map<String, Object> data = (Map<String, Object>) request.getData();
        String topic = (String) data.get("topic");
        int limit = (int) data.get("limit");
        List<Message> messages = messageService.getCachedMessages(topic, limit);
        response.setSuccess(true);
        response.setData(messages);
        logger.debug("Cached messages requested for topic: {} (limit: {}) from {}", 
                topic, limit, ctx.channel().remoteAddress());
    }

    private void handleReplayMessage(ChannelHandlerContext ctx, Request request, Response response) {
        String messageId = (String) request.getData();
        messageService.replayMessage(messageId);
        response.setSuccess(true);
        logger.info("Message replayed: {} from {}", messageId, ctx.channel().remoteAddress());
    }
}