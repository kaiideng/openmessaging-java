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

import io.openmessaging.industrial.hub.core.model.ProtocolMessage;
import io.openmessaging.industrial.hub.core.model.RouteRule;

import java.util.List;
import java.util.Map;

/**
 * Message router interface for custom message routing rules configuration
 */
public interface MessageRouter {
    
    /**
     * Initialize the router with configuration
     * @param config router configuration
     */
    void init(Map<String, String> config);
    
    /**
     * Start the router
     */
    void start();
    
    /**
     * Stop the router
     */
    void stop();
    
    /**
     * Add a routing rule
     * @param rule routing rule
     * @return true if added successfully
     */
    boolean addRouteRule(RouteRule rule);
    
    /**
     * Remove a routing rule
     * @param ruleId rule identifier
     * @return true if removed successfully
     */
    boolean removeRouteRule(String ruleId);
    
    /**
     * Update a routing rule
     * @param rule updated routing rule
     * @return true if updated successfully
     */
    boolean updateRouteRule(RouteRule rule);
    
    /**
     * Get all routing rules
     * @return list of routing rules
     */
    List<RouteRule> getAllRouteRules();
    
    /**
     * Get a routing rule by ID
     * @param ruleId rule identifier
     * @return routing rule
     */
    RouteRule getRouteRule(String ruleId);
    
    /**
     * Route a message to appropriate destinations
     * @param message protocol message to route
     * @return list of target device identifiers
     */
    List<String> routeMessage(ProtocolMessage message);
    
    /**
     * Clear all routing rules
     */
    void clearAllRules();
    
    /**
     * Get router statistics
     * @return router statistics
     */
    RouterStats getStats();
}