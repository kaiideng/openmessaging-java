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

/**
 * 消息协议接口，定义消息的编解码和处理逻辑
 */
public interface MessageProtocol {

    /**
     * 处理消息
     *
     * @param msg            接收到的消息
     * @param messageService 消息服务
     * @param clusterManager 集群管理器
     * @param consumerId     消费者ID
     * @return 响应消息
     */
    Object handleMessage(Object msg, MessageService messageService, ClusterManager clusterManager, String consumerId);

    /**
     * 判断是否是连接请求
     *
     * @param msg 消息
     * @return 是否是连接请求
     */
    boolean isConnectionRequest(Object msg);

    /**
     * 获取消费者ID
     *
     * @param msg 消息
     * @return 消费者ID
     */
    String getConsumerId(Object msg);

    /**
     * 创建错误响应
     *
     * @param errorMessage 错误信息
     * @return 错误响应
     */
    Object createErrorResponse(String errorMessage);

    /**
     * 创建成功响应
     *
     * @param data 响应数据
     * @return 成功响应
     */
    Object createSuccessResponse(Object data);

    /**
     * 创建消息发布请求
     *
     * @param topic   主题
     * @param message 消息
     * @return 消息发布请求
     */
    Object createPublishRequest(String topic, Message message);

    /**
     * 创建消息订阅请求
     *
     * @param consumerId 消费者ID
     * @param topic      主题
     * @return 消息订阅请求
     */
    Object createSubscribeRequest(String consumerId, String topic);

    /**
     * 创建消息确认请求
     *
     * @param consumerId 消费者ID
     * @param topic      主题
     * @param offset     偏移量
     * @return 消息确认请求
     */
    Object createAckRequest(String consumerId, String topic, long offset);

    /**
     * 创建心跳请求
     *
     * @return 心跳请求
     */
    Object createHeartbeatRequest();
}
