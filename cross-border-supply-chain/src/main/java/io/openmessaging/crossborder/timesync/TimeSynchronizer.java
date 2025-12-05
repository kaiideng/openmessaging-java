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

package io.openmessaging.crossborder.timesync;

import io.openmessaging.KeyValue;
import io.openmessaging.ServiceLifecycle;
import io.openmessaging.message.Message;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 跨时区时序同步器，负责实现消息的跨时区时序同步功能。
 *
 * @version 1.0.0
 * @since 1.0.0
 */
public class TimeSynchronizer implements ServiceLifecycle {

    private KeyValue config;
    private Map<String, ZoneId> zoneIdMap = new ConcurrentHashMap<>();
    private boolean started = false;

    /**
     * 初始化跨时区时序同步器。
     *
     * @param config 配置参数
     */
    public TimeSynchronizer(KeyValue config) {
        this.config = config;
        initializeZoneIdMap();
    }

    /**
     * 初始化时区映射表。
     */
    private void initializeZoneIdMap() {
        // 从配置中加载支持的时区
        String[] supportedTimeZones = config.getString("timesync.supported.timezones", 
                "UTC,Asia/Shanghai,America/New_York,Europe/London,Asia/Tokyo").split(",");

        // 初始化时区映射表
        for (String timeZone : supportedTimeZones) {
            String normalizedTimeZone = timeZone.trim();
            try {
                ZoneId zoneId = ZoneId.of(normalizedTimeZone);
                zoneIdMap.put(normalizedTimeZone, zoneId);
            } catch (Exception e) {
                // 如果时区无效，则忽略
                System.err.println("Invalid time zone: " + normalizedTimeZone);
            }
        }
    }

    /**
     * 同步消息的时间戳到目标时区。
     *
     * @param message 要同步时间的消息
     * @param targetTimeZone 目标时区
     * @return 时间同步后的消息
     */
    public Message synchronizeTime(Message message, String targetTimeZone) {
        if (!started) {
            throw new IllegalStateException("TimeSynchronizer has not been started yet");
        }

        // 检查目标时区是否支持
        String normalizedTargetTimeZone = targetTimeZone.trim();
        if (!zoneIdMap.containsKey(normalizedTargetTimeZone)) {
            throw new IllegalArgumentException("Unsupported target time zone: " + targetTimeZone);
        }

        // 获取原始消息的时间戳
        KeyValue properties = message.properties();
        long originalTimestamp = properties.getLong("message_timestamp", System.currentTimeMillis());

        // 将原始时间戳转换为目标时区的时间
        ZoneId targetZoneId = zoneIdMap.get(normalizedTargetTimeZone);
        LocalDateTime originalLocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(originalTimestamp), ZoneOffset.UTC);
        LocalDateTime targetLocalDateTime = originalLocalDateTime.atZone(ZoneOffset.UTC).withZoneSameInstant(targetZoneId).toLocalDateTime();
        long targetTimestamp = targetLocalDateTime.atZone(targetZoneId).toInstant().toEpochMilli();

        // 创建时间同步后的消息
        Message synchronizedMessage = new DefaultMessage();
        synchronizedMessage.header().setQueueName(message.header().getQueueName());
        synchronizedMessage.header().setMessageId(message.header().getMessageId());

        // 复制所有属性
        KeyValue originalProperties = message.properties();
        KeyValue synchronizedProperties = synchronizedMessage.properties();
        for (String key : originalProperties.keySet()) {
            synchronizedProperties.put(key, originalProperties.getString(key));
        }

        // 更新消息时间戳属性
        synchronizedProperties.put("message_timestamp", String.valueOf(targetTimestamp));
        synchronizedProperties.put("message_timezone", normalizedTargetTimeZone);

        // 格式化时间并添加到属性中（可选）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
        String formattedTime = targetLocalDateTime.format(formatter);
        synchronizedProperties.put("formatted_message_time", formattedTime);

        // 设置消息内容（保持不变）
        synchronizedMessage.setData(message.getData());

        return synchronizedMessage;
    }

    /**
     * 启动跨时区时序同步器。
     */
    @Override
    public void start() {
        started = true;
        // 这里可以添加启动时的初始化逻辑，例如连接时间服务器等
    }

    /**
     * 停止跨时区时序同步器。
     */
    @Override
    public void stop() {
        started = false;
        // 这里可以添加停止时的清理逻辑，例如断开时间服务器连接等
    }

    /**
     * 获取当前服务状态。
     *
     * @return 服务状态
     */
    @Override
    public ServiceLifeState currentState() {
        return started ? ServiceLifeState.STARTED : ServiceLifeState.STOPPED;
    }
}
