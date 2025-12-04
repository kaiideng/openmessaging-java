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
package io.openmessaging.industrial.hub.core.router;

import java.io.Serializable;
import java.util.Map;

/**
 * Router statistics model
 */
public class RouterStats implements Serializable {
    private static final long serialVersionUID = 1L;

    // Total messages routed
    private long totalRouted;
    
    // Total messages filtered out
    private long totalFiltered;
    
    // Total messages transformed
    private long totalTransformed;
    
    // Total routing errors
    private long totalErrors;
    
    // Current active rules
    private int activeRules;
    
    // Total rules defined
    private int totalRules;
    
    // Average routing time in milliseconds
    private double avgRoutingTime;
    
    // Maximum routing time in milliseconds
    private long maxRoutingTime;
    
    // Minimum routing time in milliseconds
    private long minRoutingTime;
    
    // Message distribution by protocol type
    private Map<String, Long> protocolDistribution;
    
    // Message distribution by device type
    private Map<String, Long> deviceTypeDistribution;
    
    // Message distribution by action type
    private Map<String, Long> actionDistribution;
    
    // Top rules by usage
    private Map<String, Long> topRulesByUsage;

    // Constructor
    public RouterStats() {}

    // Getters and Setters
    public long getTotalRouted() {
        return totalRouted;
    }

    public void setTotalRouted(long totalRouted) {
        this.totalRouted = totalRouted;
    }

    public long getTotalFiltered() {
        return totalFiltered;
    }

    public void setTotalFiltered(long totalFiltered) {
        this.totalFiltered = totalFiltered;
    }

    public long getTotalTransformed() {
        return totalTransformed;
    }

    public void setTotalTransformed(long totalTransformed) {
        this.totalTransformed = totalTransformed;
    }

    public long getTotalErrors() {
        return totalErrors;
    }

    public void setTotalErrors(long totalErrors) {
        this.totalErrors = totalErrors;
    }

    public int getActiveRules() {
        return activeRules;
    }

    public void setActiveRules(int activeRules) {
        this.activeRules = activeRules;
    }

    public int getTotalRules() {
        return totalRules;
    }

    public void setTotalRules(int totalRules) {
        this.totalRules = totalRules;
    }

    public double getAvgRoutingTime() {
        return avgRoutingTime;
    }

    public void setAvgRoutingTime(double avgRoutingTime) {
        this.avgRoutingTime = avgRoutingTime;
    }

    public long getMaxRoutingTime() {
        return maxRoutingTime;
    }

    public void setMaxRoutingTime(long maxRoutingTime) {
        this.maxRoutingTime = maxRoutingTime;
    }

    public long getMinRoutingTime() {
        return minRoutingTime;
    }

    public void setMinRoutingTime(long minRoutingTime) {
        this.minRoutingTime = minRoutingTime;
    }

    public Map<String, Long> getProtocolDistribution() {
        return protocolDistribution;
    }

    public void setProtocolDistribution(Map<String, Long> protocolDistribution) {
        this.protocolDistribution = protocolDistribution;
    }

    public Map<String, Long> getDeviceTypeDistribution() {
        return deviceTypeDistribution;
    }

    public void setDeviceTypeDistribution(Map<String, Long> deviceTypeDistribution) {
        this.deviceTypeDistribution = deviceTypeDistribution;
    }

    public Map<String, Long> getActionDistribution() {
        return actionDistribution;
    }

    public void setActionDistribution(Map<String, Long> actionDistribution) {
        this.actionDistribution = actionDistribution;
    }

    public Map<String, Long> getTopRulesByUsage() {
        return topRulesByUsage;
    }

    public void setTopRulesByUsage(Map<String, Long> topRulesByUsage) {
        this.topRulesByUsage = topRulesByUsage;
    }

    @Override
    public String toString() {
        return "RouterStats{" +
                "totalRouted=" + totalRouted +
                ", totalFiltered=" + totalFiltered +
                ", totalTransformed=" + totalTransformed +
                ", totalErrors=" + totalErrors +
                ", activeRules=" + activeRules +
                ", totalRules=" + totalRules +
                ", avgRoutingTime=" + avgRoutingTime +
                '}';
    }
}