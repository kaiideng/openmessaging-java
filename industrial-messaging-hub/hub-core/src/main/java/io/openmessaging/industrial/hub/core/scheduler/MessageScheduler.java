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

import io.openmessaging.industrial.hub.core.model.ProtocolMessage;
import io.openmessaging.industrial.hub.core.model.ScheduleConfig;

import java.util.List;

/**
 * Message scheduler interface for timing scheduling of device messages according to production processes
 */
public interface MessageScheduler {
    
    /**
     * Initialize the scheduler with configuration
     * @param config schedule configuration
     */
    void init(ScheduleConfig config);
    
    /**
     * Start the scheduler
     */
    void start();
    
    /**
     * Stop the scheduler
     */
    void stop();
    
    /**
     * Schedule a message for processing
     * @param message protocol message to schedule
     * @return true if scheduled successfully
     */
    boolean scheduleMessage(ProtocolMessage message);
    
    /**
     * Schedule multiple messages for processing
     * @param messages list of protocol messages to schedule
     * @return number of messages scheduled successfully
     */
    int scheduleMessages(List<ProtocolMessage> messages);
    
    /**
     * Set schedule configuration
     * @param config schedule configuration
     */
    void setScheduleConfig(ScheduleConfig config);
    
    /**
     * Get current schedule configuration
     * @return schedule configuration
     */
    ScheduleConfig getScheduleConfig();
    
    /**
     * Get scheduler statistics
     * @return scheduler statistics
     */
    SchedulerStats getStats();
}