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
package io.openmessaging.industrial.hub.core.scheduler;

import java.io.Serializable;

/**
 * Scheduler statistics model
 */
public class SchedulerStats implements Serializable {
    private static final long serialVersionUID = 1L;

    // Total messages scheduled
    private long totalScheduled;
    
    // Total messages processed successfully
    private long totalProcessed;
    
    // Total messages failed
    private long totalFailed;
    
    // Total messages timed out
    private long totalTimedOut;
    
    // Current pending messages
    private long pendingMessages;
    
    // Average processing time in milliseconds
    private double avgProcessingTime;
    
    // Maximum processing time in milliseconds
    private long maxProcessingTime;
    
    // Minimum processing time in milliseconds
    private long minProcessingTime;
    
    // Current active processes
    private int activeProcesses;
    
    // Total processes completed
    private long totalProcessesCompleted;
    
    // Total processes failed
    private long totalProcessesFailed;
    
    // Average delay in milliseconds
    private double avgDelay;

    // Constructor
    public SchedulerStats() {}

    // Getters and Setters
    public long getTotalScheduled() {
        return totalScheduled;
    }

    public void setTotalScheduled(long totalScheduled) {
        this.totalScheduled = totalScheduled;
    }

    public long getTotalProcessed() {
        return totalProcessed;
    }

    public void setTotalProcessed(long totalProcessed) {
        this.totalProcessed = totalProcessed;
    }

    public long getTotalFailed() {
        return totalFailed;
    }

    public void setTotalFailed(long totalFailed) {
        this.totalFailed = totalFailed;
    }

    public long getTotalTimedOut() {
        return totalTimedOut;
    }

    public void setTotalTimedOut(long totalTimedOut) {
        this.totalTimedOut = totalTimedOut;
    }

    public long getPendingMessages() {
        return pendingMessages;
    }

    public void setPendingMessages(long pendingMessages) {
        this.pendingMessages = pendingMessages;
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

    public int getActiveProcesses() {
        return activeProcesses;
    }

    public void setActiveProcesses(int activeProcesses) {
        this.activeProcesses = activeProcesses;
    }

    public long getTotalProcessesCompleted() {
        return totalProcessesCompleted;
    }

    public void setTotalProcessesCompleted(long totalProcessesCompleted) {
        this.totalProcessesCompleted = totalProcessesCompleted;
    }

    public long getTotalProcessesFailed() {
        return totalProcessesFailed;
    }

    public void setTotalProcessesFailed(long totalProcessesFailed) {
        this.totalProcessesFailed = totalProcessesFailed;
    }

    public double getAvgDelay() {
        return avgDelay;
    }

    public void setAvgDelay(double avgDelay) {
        this.avgDelay = avgDelay;
    }

    @Override
    public String toString() {
        return "SchedulerStats{" +
                "totalScheduled=" + totalScheduled +
                ", totalProcessed=" + totalProcessed +
                ", totalFailed=" + totalFailed +
                ", totalTimedOut=" + totalTimedOut +
                ", pendingMessages=" + pendingMessages +
                ", avgProcessingTime=" + avgProcessingTime +
                ", maxProcessingTime=" + maxProcessingTime +
                ", minProcessingTime=" + minProcessingTime +
                ", activeProcesses=" + activeProcesses +
                ", totalProcessesCompleted=" + totalProcessesCompleted +
                ", totalProcessesFailed=" + totalProcessesFailed +
                ", avgDelay=" + avgDelay +
                '}';
    }
}