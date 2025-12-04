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
package io.openmessaging.industrial.hub.core.monitor;

import io.openmessaging.industrial.hub.core.model.DeviceInfo;
import io.openmessaging.industrial.hub.core.model.MonitorStats;

import java.util.List;
import java.util.Map;

/**
 * Device monitor interface for monitoring device collaboration status
 */
public interface DeviceMonitor {
    
    /**
     * Initialize the monitor with configuration
     * @param config monitor configuration
     */
    void init(Map<String, String> config);
    
    /**
     * Start the monitor
     */
    void start();
    
    /**
     * Stop the monitor
     */
    void stop();
    
    /**
     * Register a device for monitoring
     * @param deviceInfo device information
     */
    void registerDevice(DeviceInfo deviceInfo);
    
    /**
     * Unregister a device from monitoring
     * @param deviceId device identifier
     */
    void unregisterDevice(String deviceId);
    
    /**
     * Update device connection status
     * @param deviceId device identifier
     * @param status connection status
     */
    void updateConnectionStatus(String deviceId, String status);
    
    /**
     * Record message processing statistics
     * @param deviceId device identifier
     * @param messageType message type
     * @param success true if processing was successful
     * @param processingTime processing time in milliseconds
     */
    void recordMessageProcessing(String deviceId, String messageType, boolean success, long processingTime);
    
    /**
     * Record protocol conversion statistics
     * @param protocolType protocol type
     * @param success true if conversion was successful
     * @param conversionTime conversion time in milliseconds
     */
    void recordProtocolConversion(String protocolType, boolean success, long conversionTime);
    
    /**
     * Get device information
     * @param deviceId device identifier
     * @return device information
     */
    DeviceInfo getDeviceInfo(String deviceId);
    
    /**
     * Get all monitored devices
     * @return list of device information
     */
    List<DeviceInfo> getAllDevices();
    
    /**
     * Get devices by connection status
     * @param status connection status
     * @return list of device information
     */
    List<DeviceInfo> getDevicesByStatus(String status);
    
    /**
     * Get monitor statistics
     * @return monitor statistics
     */
    MonitorStats getStats();
    
    /**
     * Get device statistics
     * @param deviceId device identifier
     * @return device statistics
     */
    DeviceStats getDeviceStats(String deviceId);
    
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
}