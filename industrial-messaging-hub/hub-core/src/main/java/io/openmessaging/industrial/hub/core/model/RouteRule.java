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
import java.util.List;
import java.util.Map;

/**
 * Route rule model
 */
public class RouteRule implements Serializable {
    private static final long serialVersionUID = 1L;

    // Rule unique identifier
    private String ruleId;
    
    // Rule name
    private String ruleName;
    
    // Rule description
    private String description;
    
    // Rule priority (0-9, 0 is highest)
    private int priority;
    
    // Enable/disable rule
    private boolean enabled;
    
    // Source filter conditions
    private SourceFilter sourceFilter;
    
    // Message filter conditions
    private MessageFilter messageFilter;
    
    // Target destinations
    private List<TargetDestination> destinations;
    
    // Action to perform (e.g., FORWARD, TRANSFORM, FILTER)
    private String action;
    
    // Transformation configuration
    private Map<String, String> transformation;
    
    // Rule creation timestamp
    private long createdAt;
    
    // Rule last update timestamp
    private long updatedAt;

    // Constructor
    public RouteRule() {}

    public RouteRule(String ruleId, String ruleName, int priority, boolean enabled) {
        this.ruleId = ruleId;
        this.ruleName = ruleName;
        this.priority = priority;
        this.enabled = enabled;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public SourceFilter getSourceFilter() {
        return sourceFilter;
    }

    public void setSourceFilter(SourceFilter sourceFilter) {
        this.sourceFilter = sourceFilter;
    }

    public MessageFilter getMessageFilter() {
        return messageFilter;
    }

    public void setMessageFilter(MessageFilter messageFilter) {
        this.messageFilter = messageFilter;
    }

    public List<TargetDestination> getDestinations() {
        return destinations;
    }

    public void setDestinations(List<TargetDestination> destinations) {
        this.destinations = destinations;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Map<String, String> getTransformation() {
        return transformation;
    }

    public void setTransformation(Map<String, String> transformation) {
        this.transformation = transformation;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "RouteRule{" +
                "ruleId='" + ruleId + '\'' +
                ", ruleName='" + ruleName + '\'' +
                ", priority=" + priority +
                ", enabled=" + enabled +
                ", action='" + action + '\'' +
                '}';
    }

    /**
     * Source filter configuration
     */
    public static class SourceFilter implements Serializable {
        private static final long serialVersionUID = 1L;

        private List<String> deviceIds;
        private List<String> deviceTypes;
        private List<String> protocolTypes;
        private List<String> sourceIpAddresses;

        // Getters and Setters
        public List<String> getDeviceIds() {
            return deviceIds;
        }

        public void setDeviceIds(List<String> deviceIds) {
            this.deviceIds = deviceIds;
        }

        public List<String> getDeviceTypes() {
            return deviceTypes;
        }

        public void setDeviceTypes(List<String> deviceTypes) {
            this.deviceTypes = deviceTypes;
        }

        public List<String> getProtocolTypes() {
            return protocolTypes;
        }

        public void setProtocolTypes(List<String> protocolTypes) {
            this.protocolTypes = protocolTypes;
        }

        public List<String> getSourceIpAddresses() {
            return sourceIpAddresses;
        }

        public void setSourceIpAddresses(List<String> sourceIpAddresses) {
            this.sourceIpAddresses = sourceIpAddresses;
        }
    }

    /**
     * Message filter configuration
     */
    public static class MessageFilter implements Serializable {
        private static final long serialVersionUID = 1L;

        private List<String> messageTypes;
        private List<String> messageContents;
        private Map<String, String> metadataFilters;
        private long minTimestamp;
        private long maxTimestamp;

        // Getters and Setters
        public List<String> getMessageTypes() {
            return messageTypes;
        }

        public void setMessageTypes(List<String> messageTypes) {
            this.messageTypes = messageTypes;
        }

        public List<String> getMessageContents() {
            return messageContents;
        }

        public void setMessageContents(List<String> messageContents) {
            this.messageContents = messageContents;
        }

        public Map<String, String> getMetadataFilters() {
            return metadataFilters;
        }

        public void setMetadataFilters(Map<String, String> metadataFilters) {
            this.metadataFilters = metadataFilters;
        }

        public long getMinTimestamp() {
            return minTimestamp;
        }

        public void setMinTimestamp(long minTimestamp) {
            this.minTimestamp = minTimestamp;
        }

        public long getMaxTimestamp() {
            return maxTimestamp;
        }

        public void setMaxTimestamp(long maxTimestamp) {
            this.maxTimestamp = maxTimestamp;
        }
    }

    /**
     * Target destination configuration
     */
    public static class TargetDestination implements Serializable {
        private static final long serialVersionUID = 1L;

        private String destinationId;
        private String destinationType;
        private String protocolType;
        private int priority;
        private boolean required;

        // Getters and Setters
        public String getDestinationId() {
            return destinationId;
        }

        public void setDestinationId(String destinationId) {
            this.destinationId = destinationId;
        }

        public String getDestinationType() {
            return destinationType;
        }

        public void setDestinationType(String destinationType) {
            this.destinationType = destinationType;
        }

        public String getProtocolType() {
            return protocolType;
        }

        public void setProtocolType(String protocolType) {
            this.protocolType = protocolType;
        }

        public int getPriority() {
            return priority;
        }

        public void setPriority(int priority) {
            this.priority = priority;
        }

        public boolean isRequired() {
            return required;
        }

        public void setRequired(boolean required) {
            this.required = required;
        }

        @Override
        public String toString() {
            return "TargetDestination{" +
                    "destinationId='" + destinationId + '\'' +
                    ", destinationType='" + destinationType + '\'' +
                    ", protocolType='" + protocolType + '\'' +
                    ", priority=" + priority +
                    '}';
        }
    }
}