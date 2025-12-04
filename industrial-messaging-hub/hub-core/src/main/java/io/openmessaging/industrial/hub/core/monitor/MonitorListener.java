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

/**
 * Monitor listener interface for receiving monitor events
 */
public interface MonitorListener {
    
    /**
     * Called when a device is registered
     * @param deviceInfo device information
     */
    void onDeviceRegistered(DeviceInfo deviceInfo);
    
    /**
     * Called when a device is unregistered
     * @param deviceId device identifier
     */
    void onDeviceUnregistered(String deviceId);
    
    /**
     * Called when device connection status changes
     * @param deviceId device identifier
     * @param oldStatus old connection status
     * @param newStatus new connection status
     */
    void onConnectionStatusChanged(String deviceId, String oldStatus, String newStatus);
    
    /**
     * Called when message processing is completed
     * @param deviceId device identifier
     * @param messageType message type
     * @param success true if processing was successful
     * @param processingTime processing time in milliseconds
     */
    void onMessageProcessed(String deviceId, String messageType, boolean success, long processingTime);
    
    /**
     * Called when protocol conversion is completed
     * @param protocolType protocol type
     * @param success true if conversion was successful
     * @param conversionTime conversion time in milliseconds
     */
    void onProtocolConverted(String protocolType, boolean success, long conversionTime);
    
    /**
     * Called when monitor statistics are updated
     * @param stats monitor statistics
     */
    void onStatsUpdated(MonitorStats stats);
    
    /**
     * Called when an error occurs on a device
     * @param deviceId device identifier
     * @param error error message
     * @param timestamp error timestamp
     */
    void onDeviceError(String deviceId, String error, long timestamp);
}