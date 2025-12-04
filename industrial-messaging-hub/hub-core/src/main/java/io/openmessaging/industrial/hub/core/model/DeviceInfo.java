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
package io.openmessaging.industrial.hub.core.model;

import java.io.Serializable;
import java.util.Map;

/**
 * Device information model
 */
public class DeviceInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    // Device unique identifier
    private String deviceId;
    
    // Device name
    private String deviceName;
    
    // Device type (e.g., ROBOT, SENSOR, PLC)
    private String deviceType;
    
    // Protocol type (OPCUA, MQTT_SPARKPLUG, etc.)
    private String protocolType;
    
    // Connection status (CONNECTED, DISCONNECTED, ERROR)
    private String connectionStatus;
    
    // Device metadata
    private Map<String, String> metadata;
    
    // Last connection timestamp
    private long lastConnectedTime;
    
    // Last message timestamp
    private long lastMessageTime;

    // Constructor
    public DeviceInfo() {}

    public DeviceInfo(String deviceId, String deviceName, String deviceType, String protocolType) {
        this.deviceId = deviceId;
        this.deviceName = deviceName;
        this.deviceType = deviceType;
        this.protocolType = protocolType;
        this.connectionStatus = "DISCONNECTED";
    }

    // Getters and Setters
    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getProtocolType() {
        return protocolType;
    }

    public void setProtocolType(String protocolType) {
        this.protocolType = protocolType;
    }

    public String getConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(String connectionStatus) {
        this.connectionStatus = connectionStatus;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    public long getLastConnectedTime() {
        return lastConnectedTime;
    }

    public void setLastConnectedTime(long lastConnectedTime) {
        this.lastConnectedTime = lastConnectedTime;
    }

    public long getLastMessageTime() {
        return lastMessageTime;
    }

    public void setLastMessageTime(long lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    @Override
    public String toString() {
        return "DeviceInfo{" +
                "deviceId='" + deviceId + '\'' +
                ", deviceName='" + deviceName + '\'' +
                ", deviceType='" + deviceType + '\'' +
                ", protocolType='" + protocolType + '\'' +
                ", connectionStatus='" + connectionStatus + '\'' +
                ", lastConnectedTime=" + lastConnectedTime +
                ", lastMessageTime=" + lastMessageTime +
                '}';
    }
}