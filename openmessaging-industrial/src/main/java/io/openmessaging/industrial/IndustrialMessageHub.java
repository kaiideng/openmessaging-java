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
package io.openmessaging.industrial;

import io.openmessaging.industrial.device.DeviceManager;
import io.openmessaging.industrial.monitoring.SystemMonitor;
import io.openmessaging.industrial.routing.MessageRouter;
import io.openmessaging.industrial.routing.RoutingRule;
import io.openmessaging.industrial.scheduling.MessageScheduler;
import io.openmessaging.industrial.protocol.ProtocolConverter;
import io.openmessaging.industrial.protocol.ProtocolConverterFactory;
import io.openmessaging.industrial.protocol.ProtocolConverter.ProtocolType;
import io.openmessaging.message.MessageFactory;
import io.openmessaging.producer.Producer;
import io.openmessaging.MessagingAccessPoint;
import io.openmessaging.OMS;
import io.openmessaging.OMSRuntimeException;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * 工业消息枢纽核心类，整合所有组件并提供统一入口
 */
public class IndustrialMessageHub {

    private final DeviceManager deviceManager;
    private final MessageRouter messageRouter;
    private final MessageScheduler messageScheduler;
    private final SystemMonitor systemMonitor;
    private final ProtocolConverterFactory protocolConverterFactory;
    private final ExecutorService workerPool;
    private volatile boolean running = false;

    /**
     * 构造函数
     */
    public IndustrialMessageHub() {
        this.deviceManager = new DeviceManager();
        
        // 创建MessageFactory和Producer
        MessageFactory messageFactory = null;
        Producer producer = null;
        try {
            // 这里需要根据实际的OpenMessaging实现来创建MessageFactory和Producer
            // 暂时使用默认实现
            MessagingAccessPoint messagingAccessPoint = OMS.getMessagingAccessPoint("oms:rocketmq://localhost:9876/default");
            messagingAccessPoint.startup();
            producer = messagingAccessPoint.createProducer();
            messageFactory = messagingAccessPoint.getMessageFactory();
        } catch (OMSRuntimeException e) {
            // 如果创建失败，使用null值，后续需要处理
            e.printStackTrace();
        }
        
        // 初始化组件
        this.messageRouter = new MessageRouter(producer, Runtime.getRuntime().availableProcessors());
        this.messageScheduler = new MessageScheduler(producer, Runtime.getRuntime().availableProcessors());
        this.systemMonitor = new SystemMonitor(deviceManager, messageRouter, messageScheduler);
        this.protocolConverterFactory = new ProtocolConverterFactory(messageFactory);
        this.workerPool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors() * 2);
    }

    /**
     * 启动工业消息枢纽
     */
    public void start() {
        if (running) {
            return;
        }

        running = true;
        System.out.println("Starting Industrial Message Hub...");

        // 初始化协议转换器（ProtocolConverterFactory自动管理转换器）

        // 启动系统监控
        // 系统监控在构造函数中已经启动

        System.out.println("Industrial Message Hub started successfully!");
    }



    /**
     * 停止工业消息枢纽
     */
    public void stop() {
        if (!running) {
            return;
        }

        running = false;
        System.out.println("Stopping Industrial Message Hub...");

        // 停止系统监控
        systemMonitor.stop();

        // 关闭工作线程池
        workerPool.shutdown();
        try {
            if (!workerPool.awaitTermination(10, TimeUnit.SECONDS)) {
                workerPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            workerPool.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("Industrial Message Hub stopped successfully!");
    }

    /**
     * 处理工业设备消息
     *
     * @param protocol  协议类型
     * @param deviceId  设备ID
     * @param rawMessage 原始消息
     * @param properties 消息属性
     */
    public void processIndustrialMessage(ProtocolType protocol, String deviceId, byte[] rawMessage, Map<String, String> properties) {
        if (!running) {
            throw new IllegalStateException("Industrial Message Hub is not running");
        }

        workerPool.submit(() -> {
            try {
                // 1. 更新设备心跳
                deviceManager.deviceHeartbeat(deviceId);
                deviceManager.getDeviceInfo(deviceId).incrementMessageCount();

                // 2. 协议转换
                long conversionStartTime = System.currentTimeMillis();
                ProtocolConverter converter = protocolConverterFactory.getConverter(protocol);
                // 这里需要根据具体协议创建对应的工业消息对象
                // 暂时使用简单的包装方式
                Object industrialMessage = new SimpleIndustrialMessage(deviceId, rawMessage, properties);
                io.openmessaging.message.Message omMessage = converter.fromIndustrialMessage(industrialMessage, protocol);
                long conversionDuration = System.currentTimeMillis() - conversionStartTime;

                // 3. 记录协议转换统计
                systemMonitor.recordProtocolConversionSuccess(protocol.name(), conversionDuration);

                // 4. 消息路由
                messageRouter.routeMessage(omMessage);

            } catch (Exception e) {
                // 记录错误统计
                deviceManager.getDeviceInfo(deviceId).incrementErrorCount();
                systemMonitor.recordProtocolConversionFailure(protocol.name());
                System.err.println("Failed to process message from device " + deviceId + ": " + e.getMessage());
            }
        });
    }

    /**
     * 发送消息到工业设备
     *
     * @param protocol  协议类型
     * @param deviceId  设备ID
     * @param omMessage OpenMessaging消息
     */
    public void sendMessageToDevice(ProtocolType protocol, String deviceId, io.openmessaging.Message omMessage) {
        if (!running) {
            throw new IllegalStateException("Industrial Message Hub is not running");
        }

        workerPool.submit(() -> {
            try {
                // 1. 检查设备是否在线
                if (!deviceManager.getDeviceInfo(deviceId).isOnline(30000)) { // 30秒超时
                    throw new RuntimeException("Device " + deviceId + " is not online");
                }

                // 2. 协议转换
                long conversionStartTime = System.currentTimeMillis();
                ProtocolConverter converter = protocolConverterFactory.getConverter(protocol);
                Object industrialMessage = converter.toIndustrialMessage(omMessage, protocol);
                // 这里需要根据具体协议将工业消息对象转换为字节数组
                // 暂时使用简单的转换方式
                byte[] messageBytes = industrialMessage.toString().getBytes();
                long conversionDuration = System.currentTimeMillis() - conversionStartTime;

                // 3. 记录协议转换统计
                systemMonitor.recordProtocolConversionSuccess(protocol.name(), conversionDuration);

                // 4. 实际发送消息到设备（这里需要根据具体协议实现发送逻辑）
                sendToDevice(protocol, deviceId, messageBytes);

            } catch (Exception e) {
                // 记录错误统计
                deviceManager.getDeviceInfo(deviceId).incrementErrorCount();
                systemMonitor.recordProtocolConversionFailure(protocol.name());
                System.err.println("Failed to send message to device " + deviceId + ": " + e.getMessage());
            }
        });
    }

    /**
     * 实际发送消息到设备（需要根据具体协议实现）
     *
     * @param protocol  协议类型
     * @param deviceId  设备ID
     * @param message   工业协议消息
     */
    private void sendToDevice(ProtocolType protocol, String deviceId, byte[] message) {
        // TODO: 根据具体协议实现发送逻辑
        // 例如：对于MQTT Sparkplug，使用MQTT客户端发送消息
        // 对于OPC UA，使用OPC UA客户端发送消息
        System.out.println("Sending message to device " + deviceId + " via " + protocol + ": " + new String(message));
    }

    /**
     * 简单的工业消息包装类
     */
    private static class SimpleIndustrialMessage {
        private final String deviceId;
        private final byte[] rawMessage;
        private final Map<String, String> properties;

        public SimpleIndustrialMessage(String deviceId, byte[] rawMessage, Map<String, String> properties) {
            this.deviceId = deviceId;
            this.rawMessage = rawMessage;
            this.properties = properties;
        }

        public String getDeviceId() {
            return deviceId;
        }

        public byte[] getRawMessage() {
            return rawMessage;
        }

        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String toString() {
            return "SimpleIndustrialMessage{" +
                    "deviceId='" + deviceId + '\'' +
                    ", rawMessage.length=" + rawMessage.length +
                    ", properties=" + properties +
                    '}';
        }
    }

    /**
     * 注册设备
     *
     * @param deviceId   设备ID
     * @param deviceType 设备类型
     * @param protocol   设备使用的协议
     * @param properties 设备属性
     */
    public void registerDevice(String deviceId, String deviceType, ProtocolType protocol, Map<String, String> properties) {
        deviceManager.registerDevice(deviceId, deviceType, protocol.name(), properties);
    }

    /**
     * 设备连接
     *
     * @param deviceId 设备ID
     */
    public void deviceConnected(String deviceId) {
        deviceManager.deviceConnected(deviceId);
    }

    /**
     * 设备断开连接
     *
     * @param deviceId 设备ID
     */
    public void deviceDisconnected(String deviceId) {
        deviceManager.deviceDisconnected(deviceId);
    }

    /**
     * 添加路由规则
     *
     * @param rule 路由规则
     */
    public void addRoutingRule(RoutingRule rule) {
        messageRouter.addRoutingRule(rule);
    }

    /**
     * 删除路由规则
     *
     * @param ruleId 规则ID
     */
    public void removeRoutingRule(String ruleId) {
        messageRouter.removeRoutingRule(ruleId);
    }

    /**
     * 调度消息在指定时间发送
     *
     * @param message     消息
     * @param destination 目的地
     * @param sendTime    发送时间（时间戳）
     * @return 调度任务ID
     */
    public String scheduleMessage(io.openmessaging.Message message, String destination, long sendTime) {
        return messageScheduler.scheduleMessage(message, destination, sendTime);
    }

    /**
     * 按流程顺序调度消息
     *
     * @param workflowId 工作流ID
     * @param messages   消息列表
     * @param destinations 目的地列表
     * @param delays     延迟列表（毫秒）
     * @return 调度任务ID
     */
    public String scheduleWorkflow(String workflowId, io.openmessaging.Message[] messages, String[] destinations, long[] delays) {
        return messageScheduler.scheduleWorkflow(workflowId, messages, destinations, delays);
    }

    /**
     * 获取系统监控统计信息
     *
     * @return 系统监控统计信息
     */
    public SystemMonitor.SystemMonitoringStats getSystemStats() {
        return systemMonitor.getSystemStats();
    }

    /**
     * 获取设备管理器
     *
     * @return 设备管理器
     */
    public DeviceManager getDeviceManager() {
        return deviceManager;
    }

    /**
     * 获取消息路由器
     *
     * @return 消息路由器
     */
    public MessageRouter getMessageRouter() {
        return messageRouter;
    }

    /**
     * 获取消息调度器
     *
     * @return 消息调度器
     */
    public MessageScheduler getMessageScheduler() {
        return messageScheduler;
    }

    /**
     * 获取系统监控器
     *
     * @return 系统监控器
     */
    public SystemMonitor getSystemMonitor() {
        return systemMonitor;
    }

    /**
     * 检查是否正在运行
     *
     * @return 如果正在运行返回true，否则返回false
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * 主方法，用于测试工业消息枢纽
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        IndustrialMessageHub hub = new IndustrialMessageHub();
        hub.start();

        // 添加关闭钩子
        Runtime.getRuntime().addShutdownHook(new Thread(hub::stop));

        // 保持程序运行
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}