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

import java.io.Serializable;
import java.util.Map;

/**
 * Device statistics model
 */
public class DeviceStats implements Serializable {
    private static final long serialVersionUID = 1L;

    // Device identifier
    private String deviceId;
    
    // Current connection status
    private String connectionStatus;
    
    // Connection start timestamp
    private long connectionStartTimestamp;
    
    // Total connection duration in milliseconds
    private long totalConnectionDuration;
    
    // Total messages received
    private long totalMessagesReceived;
    
    // Total messages sent
    private long totalMessagesSent;
    
    // Successful messages processed
    private long successfulMessages;
    
    // Failed messages processed
    private long failedMessages;
    
    // Average message processing time in milliseconds
    private double avgProcessingTime;
    
    // Maximum message processing time in milliseconds
    private long maxProcessingTime;
    
    // Minimum message processing time in milliseconds
    private long minProcessingTime;
    
    // Message distribution by type
    private Map<String, Long> messageTypeDistribution;
    
    // Last message received timestamp
    private long lastMessageReceivedTimestamp;
    
    // Last message sent timestamp
    private long lastMessageSentTimestamp;
    
    // Total errors occurred
    private long totalErrors;
    
    // Last error timestamp
    private long lastErrorTimestamp;
    
    // Last error message
    private String lastErrorMessage;

    // Constructor
    public DeviceStats() {}

    public DeviceStats(String deviceId, String connectionStatus) {
        this.deviceId = deviceId;
        this.connectionStatus = connectionStatus;
        this.connectionStartTimestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(String connectionStatus) {
        this.connectionStatus = connectionStatus;
    }

    public long getConnectionStartTimestamp() {
        return connectionStartTimestamp;
    }

    public void setConnectionStartTimestamp(long connectionStartTimestamp) {
        this.connectionStartTimestamp = connectionStartTimestamp;
    }

    public long getTotalConnectionDuration() {
        return totalConnectionDuration;
    }

    public void setTotalConnectionDuration(long totalConnectionDuration) {
        this.totalConnectionDuration = totalConnectionDuration;
    }

    public long getTotalMessagesReceived() {
        return totalMessagesReceived;
    }

    public void setTotalMessagesReceived(long totalMessagesReceived) {
        this.totalMessagesReceived = totalMessagesReceived;
    }

    public long getTotalMessagesSent() {
        return totalMessagesSent;
    }

    public void setTotalMessagesSent(long totalMessagesSent) {
        this.totalMessagesSent = totalMessagesSent;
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

    public double getAvgProcessingTime() {
        return avgProcessingTime;
    }

    public void setAvgProcessingTime(double avgProcessingTime) {
        this.avgProcessingTime = avgProcessingTime;
    }

    public long getMaxProcessingTime() {
        return maxProcessingTime;
    }

    public void setMaxProcessingTime(long maxProcessingTime) {
        this.maxProcessingTime = maxProcessingTime;
    }

    public long getMinProcessingTime() {
        return minProcessingTime;
    }

    public void setMinProcessingTime(long minProcessingTime) {
        this.minProcessingTime = minProcessingTime;
    }

    public Map<String, Long> getMessageTypeDistribution() {
        return messageTypeDistribution;
    }

    public void setMessageTypeDistribution(Map<String, Long> messageTypeDistribution) {
        this.messageTypeDistribution = messageTypeDistribution;
    }

    public long getLastMessageReceivedTimestamp() {
        return lastMessageReceivedTimestamp;
    }

    public void setLastMessageReceivedTimestamp(long lastMessageReceivedTimestamp) {
        this.lastMessageReceivedTimestamp = lastMessageReceivedTimestamp;
    }

    public long getLastMessageSentTimestamp() {
        return lastMessageSentTimestamp;
    }

    public void setLastMessageSentTimestamp(long lastMessageSentTimestamp) {
        this.lastMessageSentTimestamp = lastMessageSentTimestamp;
    }

    public long getTotalErrors() {
        return totalErrors;
    }

    public void setTotalErrors(long totalErrors) {
        this.totalErrors = totalErrors;
    }

    public long getLastErrorTimestamp() {
        return lastErrorTimestamp;
    }

    public void setLastErrorTimestamp(long lastErrorTimestamp) {
        this.lastErrorTimestamp = lastErrorTimestamp;
    }

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public void setLastErrorMessage(String lastErrorMessage) {
        this.lastErrorMessage = lastErrorMessage;
    }

    @Override
    public String toString() {
        return "DeviceStats{" +
                "deviceId='" + deviceId + '\'' +
                ", connectionStatus='" + connectionStatus + '\'' +
                ", totalMessagesReceived=" + totalMessagesReceived +
                ", totalMessagesSent=" + totalMessagesSent +
                ", successfulMessages=" + successfulMessages +
                ", failedMessages=" + failedMessages +
                ", avgProcessingTime=" + avgProcessingTime +
                '}';
    }
}