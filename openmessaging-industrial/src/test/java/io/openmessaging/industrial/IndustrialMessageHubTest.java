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

import io.openmessaging.Message;
import io.openmessaging.industrial.device.DeviceInfo;
import io.openmessaging.industrial.protocol.ProtocolType;
import io.openmessaging.industrial.routing.RoutingRule;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/**
 * 工业消息枢纽测试类
 */
public class IndustrialMessageHubTest {

    private IndustrialMessageHub messageHub;

    @Before
    public void setUp() {
        messageHub = new IndustrialMessageHub();
        messageHub.start();
    }

    @After
    public void tearDown() {
        messageHub.stop();
    }

    @Test
    public void testDeviceRegistrationAndConnection() throws InterruptedException {
        // 注册设备
        String deviceId = "robot-001";
        Map<String, String> properties = new HashMap<>();
        properties.put("model", "IRB 6700");
        properties.put("manufacturer", "ABB");
        properties.put("location", "Factory Floor A");

        messageHub.registerDevice(deviceId, "robot", ProtocolType.MQTT_SPARKPLUG, properties);

        // 验证设备已注册
        DeviceInfo deviceInfo = messageHub.getDeviceManager().getDeviceInfo(deviceId);
        assertNotNull("Device should be registered", deviceInfo);
        assertEquals("Device ID should match", deviceId, deviceInfo.getDeviceId());
        assertEquals("Device type should match", "robot", deviceInfo.getDeviceType());
        assertEquals("Protocol should match", ProtocolType.MQTT_SPARKPLUG.name(), deviceInfo.getProtocol());
        assertEquals("Model should match", "IRB 6700", deviceInfo.getProperties().get("model"));

        // 设备连接
        messageHub.deviceConnected(deviceId);
        Thread.sleep(100); // 等待异步操作完成

        // 验证设备已连接
        deviceInfo = messageHub.getDeviceManager().getDeviceInfo(deviceId);
        assertTrue("Device should be connected", deviceInfo.isConnected());
        assertTrue("Device should be online", deviceInfo.isOnline(5000));

        // 设备断开连接
        messageHub.deviceDisconnected(deviceId);
        Thread.sleep(100); // 等待异步操作完成

        // 验证设备已断开连接
        deviceInfo = messageHub.getDeviceManager().getDeviceInfo(deviceId);
        assertFalse("Device should be disconnected", deviceInfo.isConnected());
    }

    @Test
    public void testMessageProcessing() throws InterruptedException {
        // 注册设备
        String deviceId = "sensor-001";
        Map<String, String> properties = new HashMap<>();
        properties.put("type", "temperature");
        properties.put("unit", "Celsius");
        properties.put("location", "Oven 1");

        messageHub.registerDevice(deviceId, "sensor", ProtocolType.MQTT_SPARKPLUG, properties);
        messageHub.deviceConnected(deviceId);

        // 创建测试消息
        String rawMessage = "{\"temperature\": 25.5, \"timestamp\": 1234567890}";
        Map<String, String> messageProperties = new HashMap<>();
        messageProperties.put("messageType", "telemetry");

        // 处理工业消息
        messageHub.processIndustrialMessage(ProtocolType.MQTT_SPARKPLUG, deviceId, rawMessage.getBytes(), messageProperties);

        // 等待消息处理完成
        Thread.sleep(1000);

        // 验证消息计数已增加
        DeviceInfo deviceInfo = messageHub.getDeviceManager().getDeviceInfo(deviceId);
        assertEquals("Message count should be 1", 1, deviceInfo.getMessageCount());
        assertEquals("Error count should be 0", 0, deviceInfo.getErrorCount());

        // 验证协议转换统计
        SystemMonitor.SystemMonitoringStats stats = messageHub.getSystemStats();
        SystemMonitor.ProtocolConversionStats conversionStats = stats.getProtocolConversionStats().get(ProtocolType.MQTT_SPARKPLUG.name());
        assertNotNull("Protocol conversion stats should exist", conversionStats);
        assertEquals("Total conversions should be 1", 1, conversionStats.getTotalConversions());
        assertEquals("Successful conversions should be 1", 1, conversionStats.getSuccessfulConversions());
        assertEquals("Failed conversions should be 0", 0, conversionStats.getFailedConversions());
        assertTrue("Success rate should be 100%", conversionStats.getSuccessRate() == 100.0);
    }

    @Test
    public void testRoutingRule() throws InterruptedException {
        // 添加路由规则
        RoutingRule rule = RoutingRule.builder()
            .ruleId("rule-001")
            .workflowId("workflow-001")
            .condition("messageType == 'telemetry' AND temperature > 30")
            .destination("alert-topic")
            .priority(1)
            .build();

        messageHub.addRoutingRule(rule);

        // 验证规则已添加
        assertEquals("Number of routing rules should be 1", 1, messageHub.getMessageRouter().getRoutingRules().size());

        // 删除路由规则
        messageHub.removeRoutingRule("rule-001");

        // 验证规则已删除
        assertEquals("Number of routing rules should be 0", 0, messageHub.getMessageRouter().getRoutingRules().size());
    }

    @Test
    public void testMessageScheduling() throws InterruptedException {
        // 创建测试消息
        Message message = Message.builder()
            .topic("command-topic")
            .body("{\"command\": \"start\", \"parameter\": 10}".getBytes())
            .build();

        // 调度消息在5秒后发送
        long sendTime = System.currentTimeMillis() + 5000;
        String scheduleId = messageHub.scheduleMessage(message, "robot-001", sendTime);

        assertNotNull("Schedule ID should not be null", scheduleId);
        assertFalse("Schedule ID should not be empty", scheduleId.isEmpty());

        // 验证调度任务已创建
        assertEquals("Number of scheduled messages should be 1", 1, messageHub.getMessageScheduler().getScheduledMessageCount());

        // 等待调度任务完成
        Thread.sleep(6000);

        // 验证调度任务已执行
        assertEquals("Number of executed messages should be 1", 1, messageHub.getMessageScheduler().getExecutedMessageCount());
        assertEquals("Number of failed messages should be 0", 0, messageHub.getMessageScheduler().getFailedMessageCount());
    }

    @Test
    public void testSystemMonitoring() throws InterruptedException {
        // 注册几个设备
        for (int i = 0; i < 5; i++) {
            String deviceId = "device-" + String.format("%03d", i);
            Map<String, String> properties = new HashMap<>();
            properties.put("type", i % 2 == 0 ? "robot" : "sensor");
            properties.put("location", "Factory Floor A");

            messageHub.registerDevice(deviceId, properties.get("type"), 
                i % 2 == 0 ? ProtocolType.MQTT_SPARKPLUG : ProtocolType.OPC_UA, properties);

            // 一半设备连接
            if (i % 2 == 0) {
                messageHub.deviceConnected(deviceId);
            }
        }

        // 等待监控数据更新
        Thread.sleep(6000); // 系统监控每5秒更新一次

        // 获取系统统计信息
        SystemMonitor.SystemMonitoringStats stats = messageHub.getSystemStats();

        // 验证设备统计
        assertEquals("Total devices should be 5", 5, stats.getDeviceStats().getTotalDevices());
        assertEquals("Active devices should be 3", 3, stats.getDeviceStats().getActiveDevices()); // 设备0,2,4连接
        assertEquals("Robot count should be 3", 3L, stats.getDeviceStats().getDeviceTypeCount().get("robot"));
        assertEquals("Sensor count should be 2", 2L, stats.getDeviceStats().getDeviceTypeCount().get("sensor"));

        // 验证系统资源统计
        assertNotNull("System resource stats should not be null", stats.getSystemResourceStats());
        assertTrue("Used memory should be greater than 0", stats.getSystemResourceStats().getUsedMemory() > 0);
        assertTrue("Max memory should be greater than 0", stats.getSystemResourceStats().getMaxMemory() > 0);
        assertTrue("Active threads should be greater than 0", stats.getSystemResourceStats().getActiveThreads() > 0);
    }
}