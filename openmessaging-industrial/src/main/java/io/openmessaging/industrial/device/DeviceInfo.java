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
package io.openmessaging.industrial.device;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 设备信息类，用于存储设备的详细信息
 */
public class DeviceInfo {

    private final String deviceId;
    private final String deviceType;
    private final String protocol;
    private final Map<String, String> properties;
    private final long registrationTime;
    private volatile boolean connected;
    private volatile long lastConnectionTime;
    private volatile long lastDisconnectionTime;
    private volatile long lastHeartbeatTime;
    private final AtomicLong messageCount = new AtomicLong(0);
    private final AtomicLong errorCount = new AtomicLong(0);

    /**
     * 构造函数
     *
     * @param deviceId           设备ID
     * @param deviceType         设备类型
     * @param protocol           设备使用的协议
     * @param properties         设备属性
     * @param registrationTime   注册时间
     * @param lastHeartbeatTime  最后心跳时间
     */
    public DeviceInfo(String deviceId, String deviceType, String protocol, Map<String, String> properties, long registrationTime, long lastHeartbeatTime) {
        this.deviceId = deviceId;
        this.deviceType = deviceType;
        this.protocol = protocol;
        this.properties = properties;
        this.registrationTime = registrationTime;
        this.lastHeartbeatTime = lastHeartbeatTime;
        this.connected = false;
        this.lastConnectionTime = -1;
        this.lastDisconnectionTime = -1;
    }

    /**
     * 获取设备ID
     *
     * @return 设备ID
     */
    public String getDeviceId() {
        return deviceId;
    }

    /**
     * 获取设备类型
     *
     * @return 设备类型
     */
    public String getDeviceType() {
        return deviceType;
    }

    /**
     * 获取设备使用的协议
     *
     * @return 协议名称
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * 获取设备属性
     *
     * @return 设备属性映射
     */
    public Map<String, String> getProperties() {
        return properties;
    }

    /**
     * 获取设备注册时间
     *
     * @return 注册时间戳
     */
    public long getRegistrationTime() {
        return registrationTime;
    }

    /**
     * 检查设备是否连接
     *
     * @return 如果设备已连接返回true，否则返回false
     */
    public boolean isConnected() {
        return connected;
    }

    /**
     * 设置设备连接状态
     *
     * @param connected 连接状态
     */
    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    /**
     * 获取最后连接时间
     *
     * @return 最后连接时间戳
     */
    public long getLastConnectionTime() {
        return lastConnectionTime;
    }

    /**
     * 设置最后连接时间
     *
     * @param lastConnectionTime 最后连接时间戳
     */
    public void setLastConnectionTime(long lastConnectionTime) {
        this.lastConnectionTime = lastConnectionTime;
    }

    /**
     * 获取最后断开连接时间
     *
     * @return 最后断开连接时间戳
     */
    public long getLastDisconnectionTime() {
        return lastDisconnectionTime;
    }

    /**
     * 设置最后断开连接时间
     *
     * @param lastDisconnectionTime 最后断开连接时间戳
     */
    public void setLastDisconnectionTime(long lastDisconnectionTime) {
        this.lastDisconnectionTime = lastDisconnectionTime;
    }

    /**
     * 获取最后心跳时间
     *
     * @return 最后心跳时间戳
     */
    public long getLastHeartbeatTime() {
        return lastHeartbeatTime;
    }

    /**
     * 设置最后心跳时间
     *
     * @param lastHeartbeatTime 最后心跳时间戳
     */
    public void setLastHeartbeatTime(long lastHeartbeatTime) {
        this.lastHeartbeatTime = lastHeartbeatTime;
    }

    /**
     * 获取设备发送的消息总数
     *
     * @return 消息总数
     */
    public long getMessageCount() {
        return messageCount.get();
    }

    /**
     * 增加消息计数
     */
    public void incrementMessageCount() {
        messageCount.incrementAndGet();
    }

    /**
     * 获取设备发生的错误总数
     *
     * @return 错误总数
     */
    public long getErrorCount() {
        return errorCount.get();
    }

    /**
     * 增加错误计数
     */
    public void incrementErrorCount() {
        errorCount.incrementAndGet();
    }

    /**
     * 获取设备在线时长（毫秒）
     *
     * @return 在线时长
     */
    public long getUptime() {
        if (!connected || lastConnectionTime == -1) {
            return 0;
        }
        return System.currentTimeMillis() - lastConnectionTime;
    }

    /**
     * 检查设备是否在线（基于心跳时间）
     *
     * @param timeout 超时时间（毫秒）
     * @return 如果设备在线返回true，否则返回false
     */
    public boolean isOnline(long timeout) {
        return connected && (System.currentTimeMillis() - lastHeartbeatTime) < timeout;
    }

    @Override
    public String toString() {
        return "DeviceInfo{" +
            "deviceId='" + deviceId + '\'' +
            ", deviceType='" + deviceType + '\'' +
            ", protocol='" + protocol + '\'' +
            ", connected=" + connected +
            ", registrationTime=" + registrationTime +
            ", lastConnectionTime=" + lastConnectionTime +
            ", lastDisconnectionTime=" + lastDisconnectionTime +
            ", lastHeartbeatTime=" + lastHeartbeatTime +
            ", messageCount=" + messageCount +
            ", errorCount=" + errorCount +
            '}';
    }
}