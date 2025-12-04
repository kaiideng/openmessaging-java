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
package io.openmessaging.industrial.hub.core.protocol;

import io.openmessaging.industrial.hub.core.model.DeviceInfo;
import io.openmessaging.industrial.hub.core.model.ProtocolMessage;

import java.util.List;
import java.util.Map;

/**
 * Protocol adapter interface for industrial protocols
 */
public interface ProtocolAdapter {
    
    /**
     * Initialize the protocol adapter with configuration
     * @param config configuration parameters
     */
    void init(Map<String, String> config);
    
    /**
     * Start the protocol adapter
     */
    void start();
    
    /**
     * Stop the protocol adapter
     */
    void stop();
    
    /**
     * Get the protocol type supported by this adapter
     * @return protocol type
     */
    String getProtocolType();
    
    /**
     * Connect to a device
     * @param deviceInfo device information
     * @return true if connected successfully
     */
    boolean connect(DeviceInfo deviceInfo);
    
    /**
     * Disconnect from a device
     * @param deviceId device identifier
     */
    void disconnect(String deviceId);
    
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
     * Get all connected devices
     * @return list of device information
     */
    List<DeviceInfo> getConnectedDevices();
    
    /**
     * Get device connection status
     * @param deviceId device identifier
     * @return connection status
     */
    String getConnectionStatus(String deviceId);
}