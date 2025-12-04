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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 设备管理类，用于管理工业设备的连接状态和信息
 */
public class DeviceManager {

    private final Map<String, DeviceInfo> deviceMap = new ConcurrentHashMap<>();
    private final AtomicLong totalConnections = new AtomicLong(0);
    private final AtomicLong activeConnections = new AtomicLong(0);

    /**
     * 注册设备
     *
     * @param deviceId   设备ID
     * @param deviceType 设备类型（如机器人、传感器等）
     * @param protocol   设备使用的协议
     * @param properties 设备属性
     */
    public void registerDevice(String deviceId, String deviceType, String protocol, Map<String, String> properties) {
        DeviceInfo deviceInfo = new DeviceInfo(
            deviceId,
            deviceType,
            protocol,
            properties,
            System.currentTimeMillis(),
            System.currentTimeMillis()
        );
        deviceMap.put(deviceId, deviceInfo);
    }

    /**
     * 设备连接
     *
     * @param deviceId 设备ID
     */
    public void deviceConnected(String deviceId) {
        DeviceInfo deviceInfo = deviceMap.get(deviceId);
        if (deviceInfo != null) {
            deviceInfo.setConnected(true);
            deviceInfo.setLastConnectionTime(System.currentTimeMillis());
            deviceInfo.setLastHeartbeatTime(System.currentTimeMillis());
            activeConnections.incrementAndGet();
        }
    }

    /**
     * 设备断开连接
     *
     * @param deviceId 设备ID
     */
    public void deviceDisconnected(String deviceId) {
        DeviceInfo deviceInfo = deviceMap.get(deviceId);
        if (deviceInfo != null && deviceInfo.isConnected()) {
            deviceInfo.setConnected(false);
            deviceInfo.setLastDisconnectionTime(System.currentTimeMillis());
            activeConnections.decrementAndGet();
        }
    }

    /**
     * 设备心跳
     *
     * @param deviceId 设备ID
     */
    public void deviceHeartbeat(String deviceId) {
        DeviceInfo deviceInfo = deviceMap.get(deviceId);
        if (deviceInfo != null) {
            deviceInfo.setLastHeartbeatTime(System.currentTimeMillis());
            // 如果设备之前处于断开状态，可能是网络波动导致，这里可以考虑重新标记为连接状态
            if (!deviceInfo.isConnected()) {
                deviceInfo.setConnected(true);
                activeConnections.incrementAndGet();
            }
        }
    }

    /**
     * 获取设备信息
     *
     * @param deviceId 设备ID
     * @return 设备信息，如果设备不存在返回null
     */
    public DeviceInfo getDeviceInfo(String deviceId) {
        return deviceMap.get(deviceId);
    }

    /**
     * 获取所有设备信息
     *
     * @return 所有设备信息列表
     */
    public Iterable<DeviceInfo> getAllDevices() {
        return deviceMap.values();
    }

    /**
     * 获取活跃设备信息
     *
     * @return 活跃设备信息列表
     */
    public Iterable<DeviceInfo> getActiveDevices() {
        return deviceMap.values().stream()
            .filter(DeviceInfo::isConnected)
            .collect(Collectors.toList());
    }

    /**
     * 获取设备统计信息
     *
     * @return 设备统计信息
     */
    public DeviceStats getStats() {
        Map<String, Long> deviceTypeCount = deviceMap.values().stream()
            .collect(Collectors.groupingBy(DeviceInfo::getDeviceType, Collectors.counting()));

        Map<String, Long> protocolCount = deviceMap.values().stream()
            .collect(Collectors.groupingBy(DeviceInfo::getProtocol, Collectors.counting()));

        Map<String, Long> activeDeviceTypeCount = deviceMap.values().stream()
            .filter(DeviceInfo::isConnected)
            .collect(Collectors.groupingBy(DeviceInfo::getDeviceType, Collectors.counting()));

        return new DeviceStats(
            deviceMap.size(),
            activeConnections.get(),
            deviceTypeCount,
            protocolCount,
            activeDeviceTypeCount
        );
    }

    /**
     * 移除设备
     *
     * @param deviceId 设备ID
     */
    public void removeDevice(String deviceId) {
        DeviceInfo deviceInfo = deviceMap.remove(deviceId);
        if (deviceInfo != null && deviceInfo.isConnected()) {
            activeConnections.decrementAndGet();
        }
    }

    /**
     * 设备统计信息类
     */
    public static class DeviceStats {
        private final long totalDevices;
        private final long activeDevices;
        private final Map<String, Long> deviceTypeCount;
        private final Map<String, Long> protocolCount;
        private final Map<String, Long> activeDeviceTypeCount;

        public DeviceStats(long totalDevices, long activeDevices, Map<String, Long> deviceTypeCount, Map<String, Long> protocolCount, Map<String, Long> activeDeviceTypeCount) {
            this.totalDevices = totalDevices;
            this.activeDevices = activeDevices;
            this.deviceTypeCount = deviceTypeCount;
            this.protocolCount = protocolCount;
            this.activeDeviceTypeCount = activeDeviceTypeCount;
        }

        public long getTotalDevices() {
            return totalDevices;
        }

        public long getActiveDevices() {
            return activeDevices;
        }

        public Map<String, Long> getDeviceTypeCount() {
            return deviceTypeCount;
        }

        public Map<String, Long> getProtocolCount() {
            return protocolCount;
        }

        public Map<String, Long> getActiveDeviceTypeCount() {
            return activeDeviceTypeCount;
        }

        @Override
        public String toString() {
            return "DeviceStats{" +
                "totalDevices=" + totalDevices +
                ", activeDevices=" + activeDevices +
                ", deviceTypeCount=" + deviceTypeCount +
                ", protocolCount=" + protocolCount +
                ", activeDeviceTypeCount=" + activeDeviceTypeCount +
                '}';
        }
    }
}