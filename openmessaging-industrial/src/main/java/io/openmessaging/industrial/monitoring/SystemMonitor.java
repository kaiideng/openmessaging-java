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
package io.openmessaging.industrial.monitoring;

import io.openmessaging.industrial.device.DeviceManager;
import io.openmessaging.industrial.routing.MessageRouter;
import io.openmessaging.industrial.scheduling.MessageScheduler;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 系统监控类，用于收集和统计系统的各项指标
 */
public class SystemMonitor {

    private final DeviceManager deviceManager;
    private final MessageRouter messageRouter;
    private final MessageScheduler messageScheduler;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    // 协议转换统计
    private final Map<String, ProtocolConversionStats> protocolConversionStats = new HashMap<>();
    // 系统资源统计
    private final SystemResourceStats systemResourceStats = new SystemResourceStats();

    /**
     * 构造函数
     *
     * @param deviceManager    设备管理器
     * @param messageRouter    消息路由器
     * @param messageScheduler 消息调度器
     */
    public SystemMonitor(DeviceManager deviceManager, MessageRouter messageRouter, MessageScheduler messageScheduler) {
        this.deviceManager = deviceManager;
        this.messageRouter = messageRouter;
        this.messageScheduler = messageScheduler;
        startMonitoring();
    }

    /**
     * 启动监控任务
     */
    private void startMonitoring() {
        // 每5秒收集一次系统资源信息
        scheduler.scheduleAtFixedRate(() -> {
            updateSystemResourceStats();
        }, 0, 5, TimeUnit.SECONDS);
    }

    /**
     * 更新系统资源统计信息
     */
    private void updateSystemResourceStats() {
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;

        double cpuUsage = getCpuUsage();

        systemResourceStats.update(
            usedMemory,
            maxMemory,
            cpuUsage,
            Thread.activeCount()
        );
    }

    /**
     * 获取CPU使用率（简化实现）
     *
     * @return CPU使用率百分比
     */
    private double getCpuUsage() {
        // 这里使用简化的CPU使用率计算，实际项目中可以使用更精确的方法
        try {
            com.sun.management.OperatingSystemMXBean osBean = 
                (com.sun.management.OperatingSystemMXBean) java.lang.management.ManagementFactory.getOperatingSystemMXBean();
            return osBean.getSystemCpuLoad() * 100;
        } catch (Exception e) {
            // 如果无法获取CPU使用率，返回-1表示未知
            return -1.0;
        }
    }

    /**
     * 记录协议转换成功
     *
     * @param protocol 协议类型
     * @param duration 转换耗时（毫秒）
     */
    public void recordProtocolConversionSuccess(String protocol, long duration) {
        ProtocolConversionStats stats = protocolConversionStats.computeIfAbsent(protocol, 
            k -> new ProtocolConversionStats());
        stats.recordSuccess(duration);
    }

    /**
     * 记录协议转换失败
     *
     * @param protocol 协议类型
     */
    public void recordProtocolConversionFailure(String protocol) {
        ProtocolConversionStats stats = protocolConversionStats.computeIfAbsent(protocol, 
            k -> new ProtocolConversionStats());
        stats.recordFailure();
    }

    /**
     * 获取系统监控统计信息
     *
     * @return 系统监控统计信息
     */
    public SystemMonitoringStats getSystemStats() {
        DeviceManager.DeviceStats deviceStats = deviceManager.getStats();
        MessageRouter.RoutingStats routingStats = messageRouter.getStats();
        MessageScheduler.SchedulerStats schedulerStats = messageScheduler.getStats();

        return new SystemMonitoringStats(
            deviceStats,
            routingStats,
            schedulerStats,
            new HashMap<>(protocolConversionStats),
            systemResourceStats.getSnapshot()
        );
    }

    /**
     * 停止监控
     */
    public void stop() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 协议转换统计类
     */
    public static class ProtocolConversionStats {
        private final AtomicLong totalConversions = new AtomicLong(0);
        private final AtomicLong successfulConversions = new AtomicLong(0);
        private final AtomicLong failedConversions = new AtomicLong(0);
        private final AtomicLong totalDuration = new AtomicLong(0);
        private volatile long lastConversionTime = -1;

        public void recordSuccess(long duration) {
            totalConversions.incrementAndGet();
            successfulConversions.incrementAndGet();
            totalDuration.addAndGet(duration);
            lastConversionTime = System.currentTimeMillis();
        }

        public void recordFailure() {
            totalConversions.incrementAndGet();
            failedConversions.incrementAndGet();
            lastConversionTime = System.currentTimeMillis();
        }

        public long getTotalConversions() {
            return totalConversions.get();
        }

        public long getSuccessfulConversions() {
            return successfulConversions.get();
        }

        public long getFailedConversions() {
            return failedConversions.get();
        }

        public long getTotalDuration() {
            return totalDuration.get();
        }

        public double getSuccessRate() {
            long total = totalConversions.get();
            return total == 0 ? 0.0 : (double) successfulConversions.get() / total * 100;
        }

        public double getAverageDuration() {
            long total = successfulConversions.get();
            return total == 0 ? 0.0 : (double) totalDuration.get() / total;
        }

        public long getLastConversionTime() {
            return lastConversionTime;
        }
    }

    /**
     * 系统资源统计类
     */
    public static class SystemResourceStats {
        private volatile long usedMemory;
        private volatile long maxMemory;
        private volatile double cpuUsage;
        private volatile int activeThreads;
        private volatile long timestamp;

        public void update(long usedMemory, long maxMemory, double cpuUsage, int activeThreads) {
            this.usedMemory = usedMemory;
            this.maxMemory = maxMemory;
            this.cpuUsage = cpuUsage;
            this.activeThreads = activeThreads;
            this.timestamp = System.currentTimeMillis();
        }

        public SystemResourceSnapshot getSnapshot() {
            return new SystemResourceSnapshot(
                usedMemory,
                maxMemory,
                cpuUsage,
                activeThreads,
                timestamp
            );
        }
    }

    /**
     * 系统资源快照类
     */
    public static class SystemResourceSnapshot {
        private final long usedMemory;
        private final long maxMemory;
        private final double cpuUsage;
        private final int activeThreads;
        private final long timestamp;

        public SystemResourceSnapshot(long usedMemory, long maxMemory, double cpuUsage, int activeThreads, long timestamp) {
            this.usedMemory = usedMemory;
            this.maxMemory = maxMemory;
            this.cpuUsage = cpuUsage;
            this.activeThreads = activeThreads;
            this.timestamp = timestamp;
        }

        public long getUsedMemory() {
            return usedMemory;
        }

        public long getMaxMemory() {
            return maxMemory;
        }

        public double getCpuUsage() {
            return cpuUsage;
        }

        public int getActiveThreads() {
            return activeThreads;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public double getMemoryUsagePercent() {
            return maxMemory == 0 ? 0.0 : (double) usedMemory / maxMemory * 100;
        }
    }

    /**
     * 系统监控统计信息类
     */
    public static class SystemMonitoringStats {
        private final DeviceManager.DeviceStats deviceStats;
        private final MessageRouter.RoutingStats routingStats;
        private final MessageScheduler.SchedulerStats schedulerStats;
        private final Map<String, ProtocolConversionStats> protocolConversionStats;
        private final SystemResourceSnapshot systemResourceStats;

        public SystemMonitoringStats(DeviceManager.DeviceStats deviceStats, MessageRouter.RoutingStats routingStats, 
                                    MessageScheduler.SchedulerStats schedulerStats, 
                                    Map<String, ProtocolConversionStats> protocolConversionStats, 
                                    SystemResourceSnapshot systemResourceStats) {
            this.deviceStats = deviceStats;
            this.routingStats = routingStats;
            this.schedulerStats = schedulerStats;
            this.protocolConversionStats = protocolConversionStats;
            this.systemResourceStats = systemResourceStats;
        }

        public DeviceManager.DeviceStats getDeviceStats() {
            return deviceStats;
        }

        public MessageRouter.RoutingStats getRoutingStats() {
            return routingStats;
        }

        public MessageScheduler.SchedulerStats getSchedulerStats() {
            return schedulerStats;
        }

        public Map<String, ProtocolConversionStats> getProtocolConversionStats() {
            return protocolConversionStats;
        }

        public SystemResourceSnapshot getSystemResourceStats() {
            return systemResourceStats;
        }
    }
}