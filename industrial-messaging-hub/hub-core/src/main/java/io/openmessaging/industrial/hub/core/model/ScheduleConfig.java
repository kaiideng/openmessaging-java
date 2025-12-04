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
 * Schedule configuration model
 */
public class ScheduleConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    // Schedule type (e.g., SEQUENTIAL, PARALLEL, CONDITIONAL)
    private String scheduleType;
    
    // Production process name
    private String processName;
    
    // Process steps configuration
    private Map<String, ProcessStep> processSteps;
    
    // Timeout for message processing in milliseconds
    private long timeout;
    
    // Maximum retry attempts
    private int maxRetries;
    
    // Priority level (0-9, 0 is highest)
    private int priority;
    
    // Enable/disable strict sequence enforcement
    private boolean strictSequence;
    
    // Enable/disable transactional processing
    private boolean transactional;

    // Constructor
    public ScheduleConfig() {}

    public ScheduleConfig(String scheduleType, String processName, long timeout) {
        this.scheduleType = scheduleType;
        this.processName = processName;
        this.timeout = timeout;
        this.maxRetries = 3;
        this.priority = 5;
        this.strictSequence = true;
        this.transactional = false;
    }

    // Getters and Setters
    public String getScheduleType() {
        return scheduleType;
    }

    public void setScheduleType(String scheduleType) {
        this.scheduleType = scheduleType;
    }

    public String getProcessName() {
        return processName;
    }

    public void setProcessName(String processName) {
        this.processName = processName;
    }

    public Map<String, ProcessStep> getProcessSteps() {
        return processSteps;
    }

    public void setProcessSteps(Map<String, ProcessStep> processSteps) {
        this.processSteps = processSteps;
    }

    public long getTimeout() {
        return timeout;
    }

    public void setTimeout(long timeout) {
        this.timeout = timeout;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public boolean isStrictSequence() {
        return strictSequence;
    }

    public void setStrictSequence(boolean strictSequence) {
        this.strictSequence = strictSequence;
    }

    public boolean isTransactional() {
        return transactional;
    }

    public void setTransactional(boolean transactional) {
        this.transactional = transactional;
    }

    @Override
    public String toString() {
        return "ScheduleConfig{" +
                "scheduleType='" + scheduleType + '\'' +
                ", processName='" + processName + '\'' +
                ", timeout=" + timeout +
                ", maxRetries=" + maxRetries +
                ", priority=" + priority +
                ", strictSequence=" + strictSequence +
                ", transactional=" + transactional +
                '}';
    }

    /**
     * Process step configuration
     */
    public static class ProcessStep implements Serializable {
        private static final long serialVersionUID = 1L;

        private String stepId;
        private String deviceId;
        private String messageType;
        private long delayBefore;
        private long expectedDuration;
        private Map<String, String> conditions;

        // Getters and Setters
        public String getStepId() {
            return stepId;
        }

        public void setStepId(String stepId) {
            this.stepId = stepId;
        }

        public String getDeviceId() {
            return deviceId;
        }

        public void setDeviceId(String deviceId) {
            this.deviceId = deviceId;
        }

        public String getMessageType() {
            return messageType;
        }

        public void setMessageType(String messageType) {
            this.messageType = messageType;
        }

        public long getDelayBefore() {
            return delayBefore;
        }

        public void setDelayBefore(long delayBefore) {
            this.delayBefore = delayBefore;
        }

        public long getExpectedDuration() {
            return expectedDuration;
        }

        public void setExpectedDuration(long expectedDuration) {
            this.expectedDuration = expectedDuration;
        }

        public Map<String, String> getConditions() {
            return conditions;
        }

        public void setConditions(Map<String, String> conditions) {
            this.conditions = conditions;
        }

        @Override
        public String toString() {
            return "ProcessStep{" +
                    "stepId='" + stepId + '\'' +
                    ", deviceId='" + deviceId + '\'' +
                    ", messageType='" + messageType + '\'' +
                    ", delayBefore=" + delayBefore +
                    ", expectedDuration=" + expectedDuration +
                    '}';
        }
    }
}