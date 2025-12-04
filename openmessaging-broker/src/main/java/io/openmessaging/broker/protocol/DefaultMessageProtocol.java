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

package io.openmessaging.broker.protocol;

import io.openmessaging.broker.service.MessageService;
import io.openmessaging.broker.manager.ClusterManager;
import io.openmessaging.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 默认消息协议实现
 */
public class DefaultMessageProtocol implements MessageProtocol {

    private static final Logger logger = LoggerFactory.getLogger(DefaultMessageProtocol.class);

    // 消息类型
    public static final String TYPE_CONNECT = "CONNECT";
    public static final String TYPE_DISCONNECT = "DISCONNECT";
    public static final String TYPE_PUBLISH = "PUBLISH";
    public static final String TYPE_SUBSCRIBE = "SUBSCRIBE";
    public static final String TYPE_UNSUBSCRIBE = "UNSUBSCRIBE";
    public static final String TYPE_ACK = "ACK";
    public static final String TYPE_HEARTBEAT = "HEARTBEAT";
    public static final String TYPE_MESSAGE = "MESSAGE";
    public static final String TYPE_RESPONSE = "RESPONSE";

    @Override
    public Object handleMessage(Object msg, MessageService messageService, ClusterManager clusterManager, String consumerId) {
        if (!(msg instanceof Map)) {
            logger.error("Invalid message type: {}", msg.getClass().getName());
            return createErrorResponse("Invalid message type");
        }

        Map<String, Object> message = (Map<String, Object>) msg;
        String type = (String) message.get("type");

        switch (type) {
            case TYPE_CONNECT:
                return handleConnect(message);
            case TYPE_DISCONNECT:
                return handleDisconnect(message);
            case TYPE_PUBLISH:
                return handlePublish(message, messageService);
            case TYPE_SUBSCRIBE:
                return handleSubscribe(message, messageService);
            case TYPE_UNSUBSCRIBE:
                return handleUnsubscribe(message, messageService);
            case TYPE_ACK:
                return handleAck(message, messageService);
            case TYPE_HEARTBEAT:
                return handleHeartbeat(message);
            default:
                logger.error("Unknown message type: {}", type);
                return createErrorResponse("Unknown message type");
        }
    }

    private Object handleConnect(Map<String, Object> message) {
        String consumerId = (String) message.get("consumerId");
        logger.info("Consumer connected: {}", consumerId);
        return createSuccessResponse("Connected successfully");
    }

    private Object handleDisconnect(Map<String, Object> message) {
        String consumerId = (String) message.get("consumerId");
        logger.info("Consumer disconnected: {}", consumerId);
        return createSuccessResponse("Disconnected successfully");
    }

    private Object handlePublish(Map<String, Object> message, MessageService messageService) {
        String topic = (String) message.get("topic");
        Message msg = (Message) message.get("message");

        if (topic == null || msg == null) {
            return createErrorResponse("Missing topic or message");
        }

        try {
            long offset = messageService.storeMessage(topic, msg);
            logger.debug("Message published to topic {} with offset {}", topic, offset);
            return createSuccessResponse(offset);
        } catch (Exception e) {
            logger.error("Failed to publish message to topic {}", topic, e);
            return createErrorResponse("Failed to publish message: " + e.getMessage());
        }
    }

    private Object handleSubscribe(Map<String, Object> message, MessageService messageService) {
        String consumerId = (String) message.get("consumerId");
        String topic = (String) message.get("topic");
        long offset = (Long) message.getOrDefault("offset", 0L);

        if (consumerId == null || topic == null) {
            return createErrorResponse("Missing consumerId or topic");
        }

        try {
            messageService.subscribeTopic(consumerId, topic, offset);
            logger.info("Consumer {} subscribed to topic {} starting from offset {}", consumerId, topic, offset);

            // 返回当前可用的消息
            List<Message> messages = messageService.getMessages(topic, offset, 100);
            return createSuccessResponse(messages);
        } catch (Exception e) {
            logger.error("Failed to subscribe to topic {} for consumer {}", topic, consumerId, e);
            return createErrorResponse("Failed to subscribe: " + e.getMessage());
        }
    }

    private Object handleUnsubscribe(Map<String, Object> message, MessageService messageService) {
        String consumerId = (String) message.get("consumerId");
        String topic = (String) message.get("topic");

        if (consumerId == null || topic == null) {
            return createErrorResponse("Missing consumerId or topic");
        }

        try {
            messageService.unsubscribeTopic(consumerId, topic);
            logger.info("Consumer {} unsubscribed from topic {}", consumerId, topic);
            return createSuccessResponse("Unsubscribed successfully");
        } catch (Exception e) {
            logger.error("Failed to unsubscribe from topic {} for consumer {}", topic, consumerId, e);
            return createErrorResponse("Failed to unsubscribe: " + e.getMessage());
        }
    }

    private Object handleAck(Map<String, Object> message, MessageService messageService) {
        String consumerId = (String) message.get("consumerId");
        String topic = (String) message.get("topic");
        long offset = (Long) message.get("offset");

        if (consumerId == null || topic == null) {
            return createErrorResponse("Missing consumerId or topic");
        }

        try {
            messageService.acknowledgeMessage(consumerId, topic, offset);
            logger.debug("Message acknowledged: consumer={}, topic={}, offset={}", consumerId, topic, offset);
            return createSuccessResponse("Acknowledged successfully");
        } catch (Exception e) {
            logger.error("Failed to acknowledge message for consumer {} on topic {} at offset {}", 
                    consumerId, topic, offset, e);
            return createErrorResponse("Failed to acknowledge: " + e.getMessage());
        }
    }

    private Object handleHeartbeat(Map<String, Object> message) {
        // 心跳响应，不返回任何数据或返回简单响应
        return null; // 心跳通常不需要响应，或者返回一个空的响应
    }

    @Override
    public boolean isConnectionRequest(Object msg) {
        if (!(msg instanceof Map)) {
            return false;
        }
        Map<String, Object> message = (Map<String, Object>) msg;
        return TYPE_CONNECT.equals(message.get("type"));
    }

    @Override
    public String getConsumerId(Object msg) {
        if (!(msg instanceof Map)) {
            return null;
        }
        Map<String, Object> message = (Map<String, Object>) msg;
        return (String) message.get("consumerId");
    }

    @Override
    public Object createErrorResponse(String errorMessage) {
        Map<String, Object> response = new HashMap<>();
        response.put("type", TYPE_RESPONSE);
        response.put("success", false);
        response.put("error", errorMessage);
        return response;
    }

    @Override
    public Object createSuccessResponse(Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("type", TYPE_RESPONSE);
        response.put("success", true);
        response.put("data", data);
        return response;
    }

    @Override
    public Object createPublishRequest(String topic, Message message) {
        Map<String, Object> request = new HashMap<>();
        request.put("type", TYPE_PUBLISH);
        request.put("topic", topic);
        request.put("message", message);
        return request;
    }

    @Override
    public Object createSubscribeRequest(String consumerId, String topic) {
        Map<String, Object> request = new HashMap<>();
        request.put("type", TYPE_SUBSCRIBE);
        request.put("consumerId", consumerId);
        request.put("topic", topic);
        request.put("offset", 0L);
        return request;
    }

    @Override
    public Object createAckRequest(String consumerId, String topic, long offset) {
        Map<String, Object> request = new HashMap<>();
        request.put("type", TYPE_ACK);
        request.put("consumerId", consumerId);
        request.put("topic", topic);
        request.put("offset", offset);
        return request;
    }

    @Override
    public Object createHeartbeatRequest() {
        Map<String, Object> request = new HashMap<>();
        request.put("type", TYPE_HEARTBEAT);
        return request;
    }
}
