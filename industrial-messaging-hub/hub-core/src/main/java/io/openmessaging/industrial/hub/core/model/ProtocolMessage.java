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
 * Protocol message model
 */
public class ProtocolMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    // Message unique identifier
    private String messageId;
    
    // Source device identifier
    private String sourceDeviceId;
    
    // Target device identifier (optional)
    private String targetDeviceId;
    
    // Message type (e.g., DATA, COMMAND, EVENT)
    private String messageType;
    
    // Protocol type
    private String protocolType;
    
    // Message payload
    private byte[] payload;
    
    // Message metadata
    private Map<String, String> metadata;
    
    // Timestamp when message was created
    private long timestamp;
    
    // Sequence number for ordering
    private long sequenceNumber;

    // Constructor
    public ProtocolMessage() {}

    public ProtocolMessage(String sourceDeviceId, String messageType, String protocolType, byte[] payload) {
        this.sourceDeviceId = sourceDeviceId;
        this.messageType = messageType;
        this.protocolType = protocolType;
        this.payload = payload;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getSourceDeviceId() {
        return sourceDeviceId;
    }

    public void setSourceDeviceId(String sourceDeviceId) {
        this.sourceDeviceId = sourceDeviceId;
    }

    public String getTargetDeviceId() {
        return targetDeviceId;
    }

    public void setTargetDeviceId(String targetDeviceId) {
        this.targetDeviceId = targetDeviceId;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getProtocolType() {
        return protocolType;
    }

    public void setProtocolType(String protocolType) {
        this.protocolType = protocolType;
    }

    public byte[] getPayload() {
        return payload;
    }

    public void setPayload(byte[] payload) {
        this.payload = payload;
    }

    public Map<String, String> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(long sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    @Override
    public String toString() {
        return "ProtocolMessage{" +
                "messageId='" + messageId + '\'' +
                ", sourceDeviceId='" + sourceDeviceId + '\'' +
                ", targetDeviceId='" + targetDeviceId + '\'' +
                ", messageType='" + messageType + '\'' +
                ", protocolType='" + protocolType + '\'' +
                ", timestamp=" + timestamp +
                ", sequenceNumber=" + sequenceNumber +
                '}';
    }
}