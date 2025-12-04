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
 * Monitor statistics model
 */
public class MonitorStats implements Serializable {
    private static final long serialVersionUID = 1L;

    // Total registered devices
    private long totalDevices;
    
    // Connected devices count
    private long connectedDevices;
    
    // Disconnected devices count
    private long disconnectedDevices;
    
    // Error state devices count
    private long errorDevices;
    
    // Total messages processed
    private long totalMessagesProcessed;
    
    // Successful messages processed
    private long successfulMessages;
    
    // Failed messages processed
    private long failedMessages;
    
    // Total protocol conversions
    private long totalConversions;
    
    // Successful protocol conversions
    private long successfulConversions;
    
    // Failed protocol conversions
    private long failedConversions;
    
    // Average message processing time in milliseconds
    private double avgMessageProcessingTime;
    
    // Average protocol conversion time in milliseconds
    private double avgConversionTime;
    
    // Message distribution by protocol type
    private Map<String, Long> protocolMessageDistribution;
    
    // Conversion success rate by protocol type
    private Map<String, Double> protocolConversionSuccessRate;
    
    // Device distribution by protocol type
    private Map<String, Long> protocolDeviceDistribution;
    
    // Device distribution by device type
    private Map<String, Long> deviceTypeDistribution;
    
    // System uptime in milliseconds
    private long systemUptime;
    
    // Last update timestamp
    private long lastUpdated;

    // Constructor
    public MonitorStats() {}

    // Getters and Setters
    public long getTotalDevices() {
        return totalDevices;
    }

    public void setTotalDevices(long totalDevices) {
        this.totalDevices = totalDevices;
    }

    public long getConnectedDevices() {
        return connectedDevices;
    }

    public void setConnectedDevices(long connectedDevices) {
        this.connectedDevices = connectedDevices;
    }

    public long getDisconnectedDevices() {
        return disconnectedDevices;
    }

    public void setDisconnectedDevices(long disconnectedDevices) {
        this.disconnectedDevices = disconnectedDevices;
    }

    public long getErrorDevices() {
        return errorDevices;
    }

    public void setErrorDevices(long errorDevices) {
        this.errorDevices = errorDevices;
    }

    public long getTotalMessagesProcessed() {
        return totalMessagesProcessed;
    }

    public void setTotalMessagesProcessed(long totalMessagesProcessed) {
        this.totalMessagesProcessed = totalMessagesProcessed;
    }

    public long getSuccessfulMessages() {
        return successfulMessages;
    }

    public void setSuccessfulMessages(long successfulMessages) {
        this.successfulMessages = successfulMessages;
    }

    public long getFailedMessages() {
        return failedMessages;
    }

    public void setFailedMessages(long failedMessages) {
        this.failedMessages = failedMessages;
    }

    public long getTotalConversions() {
        return totalConversions;
    }

    public void setTotalConversions(long totalConversions) {
        this.totalConversions = totalConversions;
    }

    public long getSuccessfulConversions() {
        return successfulConversions;
    }

    public void setSuccessfulConversions(long successfulConversions) {
        this.successfulConversions = successfulConversions;
    }

    public long getFailedConversions() {
        return failedConversions;
    }

    public void setFailedConversions(long failedConversions) {
        this.failedConversions = failedConversions;
    }

    public double getAvgMessageProcessingTime() {
        return avgMessageProcessingTime;
    }

    public void setAvgMessageProcessingTime(double avgMessageProcessingTime) {
        this.avgMessageProcessingTime = avgMessageProcessingTime;
    }

    public double getAvgConversionTime() {
        return avgConversionTime;
    }

    public void setAvgConversionTime(double avgConversionTime) {
        this.avgConversionTime = avgConversionTime;
    }

    public Map<String, Long> getProtocolMessageDistribution() {
        return protocolMessageDistribution;
    }

    public void setProtocolMessageDistribution(Map<String, Long> protocolMessageDistribution) {
        this.protocolMessageDistribution = protocolMessageDistribution;
    }

    public Map<String, Double> getProtocolConversionSuccessRate() {
        return protocolConversionSuccessRate;
    }

    public void setProtocolConversionSuccessRate(Map<String, Double> protocolConversionSuccessRate) {
        this.protocolConversionSuccessRate = protocolConversionSuccessRate;
    }

    public Map<String, Long> getProtocolDeviceDistribution() {
        return protocolDeviceDistribution;
    }

    public void setProtocolDeviceDistribution(Map<String, Long> protocolDeviceDistribution) {
        this.protocolDeviceDistribution = protocolDeviceDistribution;
    }

    public Map<String, Long> getDeviceTypeDistribution() {
        return deviceTypeDistribution;
    }

    public void setDeviceTypeDistribution(Map<String, Long> deviceTypeDistribution) {
        this.deviceTypeDistribution = deviceTypeDistribution;
    }

    public long getSystemUptime() {
        return systemUptime;
    }

    public void setSystemUptime(long systemUptime) {
        this.systemUptime = systemUptime;
    }

    public long getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(long lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public String toString() {
        return "MonitorStats{" +
                "totalDevices=" + totalDevices +
                ", connectedDevices=" + connectedDevices +
                ", disconnectedDevices=" + disconnectedDevices +
                ", errorDevices=" + errorDevices +
                ", totalMessagesProcessed=" + totalMessagesProcessed +
                ", successfulMessages=" + successfulMessages +
                ", failedMessages=" + failedMessages +
                ", totalConversions=" + totalConversions +
                ", successfulConversions=" + successfulConversions +
                ", failedConversions=" + failedConversions +
                '}';
    }
}