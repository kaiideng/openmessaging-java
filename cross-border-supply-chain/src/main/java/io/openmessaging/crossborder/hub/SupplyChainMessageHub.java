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

package io.openmessaging.crossborder.hub;

import io.openmessaging.MessagingAccessPoint;
import io.openmessaging.OMS;
import io.openmessaging.producer.Producer;
import io.openmessaging.consumer.Consumer;
import io.openmessaging.crossborder.compliance.ComplianceChecker;
import io.openmessaging.crossborder.transcoding.MessageTranscoder;
import io.openmessaging.crossborder.timesync.TimeSynchronizer;

/**
 * 跨境供应链消息枢纽，负责协调消息流转、合规校验、转码和时序同步等功能。
 *
 * @version 1.0.0
 * @since 1.0.0
 */
public class SupplyChainMessageHub implements ServiceLifecycle {

    private MessagingAccessPoint messagingAccessPoint;
    private Producer producer;
    private Consumer consumer;
    private ComplianceChecker complianceChecker;
    private MessageTranscoder messageTranscoder;
    private TimeSynchronizer timeSynchronizer;
    private KeyValue config;

    /**
     * 初始化消息枢纽。
     *
     * @param config 配置参数
     */
    public SupplyChainMessageHub(KeyValue config) {
        this.config = config;
        initializeComponents();
    }

    /**
     * 初始化所有组件。
     */
    private void initializeComponents() {
        // 初始化MessagingAccessPoint
        String accessPoint = config.getString("oms.access.point", "oms:rocketmq://localhost:9876/default_namespace");
        messagingAccessPoint = OMS.getMessagingAccessPoint(accessPoint, config);

        // 初始化Producer
        producer = messagingAccessPoint.createProducer();

        // 初始化Consumer
        consumer = messagingAccessPoint.createConsumer();

        // 初始化合规校验器
        complianceChecker = new ComplianceChecker(config);

        // 初始化消息转码器
        messageTranscoder = new MessageTranscoder(config);

        // 初始化时序同步器
        timeSynchronizer = new TimeSynchronizer(config);
    }

    /**
     * 启动消息枢纽。
     */
    @Override
    public void start() {
        // 启动所有组件
        producer.start();
        consumer.start();
        complianceChecker.start();
        messageTranscoder.start();
        timeSynchronizer.start();

        // 注册消息监听器
        registerMessageListener();
    }

    /**
     * 注册消息监听器，处理接收到的消息。
     */
    private void registerMessageListener() {
        consumer.addInterceptor(new SupplyChainMessageInterceptor(
                complianceChecker, messageTranscoder, timeSynchronizer
        ));

        // 绑定到所有相关的队列
        Set<String> queues = config.getStringSet("hub.queues", Collections.singleton("supply_chain_queue"));
        for (String queue : queues) {
            consumer.bindQueue(queue, new SupplyChainMessageListener(producer));
        }
    }

    /**
     * 停止消息枢纽。
     */
    @Override
    public void stop() {
        // 停止所有组件
        consumer.stop();
        producer.stop();
        complianceChecker.stop();
        messageTranscoder.stop();
        timeSynchronizer.stop();
    }

    /**
     * 获取当前服务状态。
     *
     * @return 服务状态
     */
    @Override
    public ServiceLifeState currentState() {
        // 这里可以实现更复杂的状态检查逻辑
        return producer.currentState();
    }

    /**
     * 发送消息到供应链系统。
     *
     * @param message 要发送的消息
     * @return 发送结果
     */
    public SendResult sendMessage(Message message) {
        // 这里可以添加发送前的处理逻辑
        return producer.send(message);
    }

    /**
     * 异步发送消息到供应链系统。
     *
     * @param message 要发送的消息
     * @return 发送结果的Future
     */
    public Future<SendResult> sendMessageAsync(Message message) {
        // 这里可以添加发送前的处理逻辑
        return producer.sendAsync(message);
    }
}
