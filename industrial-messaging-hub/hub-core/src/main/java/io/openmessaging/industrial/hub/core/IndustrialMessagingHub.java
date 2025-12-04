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
package io.openmessaging.industrial.hub.core;

import io.openmessaging.industrial.hub.core.model.DeviceInfo;
import io.openmessaging.industrial.hub.core.model.MonitorStats;
import io.openmessaging.industrial.hub.core.model.ProtocolMessage;
import io.openmessaging.industrial.hub.core.model.RouteRule;
import io.openmessaging.industrial.hub.core.model.ScheduleConfig;
import io.openmessaging.industrial.hub.core.monitor.MonitorListener;
import io.openmessaging.industrial.hub.core.protocol.MessageListener;
import io.openmessaging.industrial.hub.core.router.RouterStats;
import io.openmessaging.industrial.hub.core.scheduler.SchedulerStats;

import java.util.List;
import java.util.Map;

/**
 * Industrial Messaging Hub main interface
 */
public interface IndustrialMessagingHub {
    
    /**
     * Initialize the hub with configuration
     * @param config hub configuration
     */
    void init(Map<String, String> config);
    
    /**
     * Start the hub
     */
    void start();
    
    /**
     * Stop the hub
     */
    void stop();
    
    /**
     * Register a device
     * @param deviceInfo device information
     * @return true if registered successfully
     */
    boolean registerDevice(DeviceInfo deviceInfo);
    
    /**
     * Unregister a device
     * @param deviceId device identifier
     * @return true if unregistered successfully
     */
    boolean unregisterDevice(String deviceId);
    
    /**
     * Connect to a device
     * @param deviceId device identifier
     * @return true if connected successfully
     */
    boolean connectDevice(String deviceId);
    
    /**
     * Disconnect from a device
     * @param deviceId device identifier
     */
    void disconnectDevice(String deviceId);
    
    /**
     * Send message to device
     * @param deviceId device identifier
     * @param message protocol message
     * @return true if sent successfully
     */
    boolean sendMessage(String deviceId, ProtocolMessage message);
    
    /**
     * Subscribe to device messages
     * @param deviceId device identifier
     * @param messageListener message listener
     */
    void subscribe(String deviceId, MessageListener messageListener);
    
    /**
     * Unsubscribe from device messages
     * @param deviceId device identifier
     */
    void unsubscribe(String deviceId);
    
    /**
     * Add a routing rule
     * @param rule routing rule
     * @return true if added successfully
     */
    boolean addRouteRule(RouteRule rule);
    
    /**
     * Remove a routing rule
     * @param ruleId rule identifier
     * @return true if removed successfully
     */
    boolean removeRouteRule(String ruleId);
    
    /**
     * Update a routing rule
     * @param rule updated routing rule
     * @return true if updated successfully
     */
    boolean updateRouteRule(RouteRule rule);
    
    /**
     * Get all routing rules
     * @return list of routing rules
     */
    List<RouteRule> getAllRouteRules();
    
    /**
     * Set schedule configuration
     * @param config schedule configuration
     */
    void setScheduleConfig(ScheduleConfig config);
    
    /**
     * Get current schedule configuration
     * @return schedule configuration
     */
    ScheduleConfig getScheduleConfig();
    
    /**
     * Get all connected devices
     * @return list of device information
     */
    List<DeviceInfo> getConnectedDevices();
    
    /**
     * Get device information
     * @param deviceId device identifier
     * @return device information
     */
    DeviceInfo getDeviceInfo(String deviceId);
    
    /**
     * Get monitor statistics
     * @return monitor statistics
     */
    MonitorStats getMonitorStats();
    
    /**
     * Get router statistics
     * @return router statistics
     */
    RouterStats getRouterStats();
    
    /**
     * Get scheduler statistics
     * @return scheduler statistics
     */
    SchedulerStats getSchedulerStats();
    
    /**
     * Add a monitor listener
     * @param listener monitor listener
     */
    void addMonitorListener(MonitorListener listener);
    
    /**
     * Remove a monitor listener
     * @param listener monitor listener
     */
    void removeMonitorListener(MonitorListener listener);
    
    /**
     * Check if the hub is running
     * @return true if running
     */
    boolean isRunning();
    
    /**
     * Get hub version
     * @return hub version
     */
    String getVersion();
}