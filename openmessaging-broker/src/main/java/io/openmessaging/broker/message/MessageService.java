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

package io.openmessaging.broker.message;

import io.netty.channel.Channel;
import io.openmessaging.Message;

/**
 * Core message service interface for message handling
 */
public interface MessageService {

    /**
     * Send a message to the broker
     * @param message the message to send
     * @return message ID
     */
    String sendMessage(Message message);

    /**
     * Subscribe to a topic
     * @param topic the topic to subscribe
     * @param channel the client channel
     */
    void subscribe(String topic, Channel channel);

    /**
     * Unsubscribe from a topic
     * @param topic the topic to unsubscribe
     * @param channel the client channel
     */
    void unsubscribe(String topic, Channel channel);

    /**
     * Pull a message from a topic
     * @param topic the topic to pull from
     * @return the message, or null if no message available
     */
    Message pullMessage(String topic);

    /**
     * Acknowledge a message
     * @param messageId the message ID to acknowledge
     */
    void ackMessage(String messageId);

    /**
     * Query a message by ID
     * @param messageId the message ID
     * @return the message, or null if not found
     */
    Message queryMessage(String messageId);

    /**
     * Broadcast a message to all subscribers
     * @param message the message to broadcast
     */
    void broadcastMessage(Message message);

    /**
     * Recover cached messages for a topic
     * @param topic the topic
     */
    void recoverMessages(String topic);

    /**
     * Get broker statistics
     * @return statistics data
     */
    BrokerStats getStats();

    /**
     * Get cluster topology
     * @return topology data
     */
    ClusterTopology getTopology();

    /**
     * Get cached messages for a topic
     * @param topic the topic
     * @param limit maximum number of messages to return
     * @return list of cached messages
     */
    java.util.List<Message> getCachedMessages(String topic, int limit);

    /**
     * Replay a specific message
     * @param messageId the message ID to replay
     */
    void replayMessage(String messageId);

    /**
     * Broadcast a message to all subscribers
     * @param message the message to broadcast
     */
    void broadcastMessage(Message message);

    /**
     * Recover cached messages for a topic
     * @param topic the topic
     */
    void recoverMessages(String topic);

    /**
     * Get broker statistics
     * @return statistics data
     */
    BrokerStats getStats();

    /**
     * Get cluster topology
     * @return topology data
     */
    ClusterTopology getTopology();

    /**
     * Get cached messages for a topic
     * @param topic the topic
     * @param limit maximum number of messages to return
     * @return list of cached messages
     */
    java.util.List<Message> getCachedMessages(String topic, int limit);

    /**
     * Replay a specific message
     * @param messageId the message ID to replay
     */
    void replayMessage(String messageId);

    /**
     * Broker statistics model
     */
    class BrokerStats {
        private long totalMessages;
        private long cachedMessages;
        private long deliveredMessages;
        private long pendingMessages;
        private int activeConnections;
        private int topicsCount;
        private double avgLatency;
        private long throughput;
        private long totalReplays;
        private long totalRecoveries;
        private double memoryUsage;
        private double cpuUsage;

        // Getters and Setters
        public long getTotalMessages() { return totalMessages; }
        public void setTotalMessages(long totalMessages) { this.totalMessages = totalMessages; }
        public long getCachedMessages() { return cachedMessages; }
        public void setCachedMessages(long cachedMessages) { this.cachedMessages = cachedMessages; }
        public long getDeliveredMessages() { return deliveredMessages; }
        public void setDeliveredMessages(long deliveredMessages) { this.deliveredMessages = deliveredMessages; }
        public long getPendingMessages() { return pendingMessages; }
        public void setPendingMessages(long pendingMessages) { this.pendingMessages = pendingMessages; }
        public int getActiveConnections() { return activeConnections; }
        public void setActiveConnections(int activeConnections) { this.activeConnections = activeConnections; }
        public int getTopicsCount() { return topicsCount; }
        public void setTopicsCount(int topicsCount) { this.topicsCount = topicsCount; }
        public double getAvgLatency() { return avgLatency; }
        public void setAvgLatency(double avgLatency) { this.avgLatency = avgLatency; }
        public long getThroughput() { return throughput; }
        public void setThroughput(long throughput) { this.throughput = throughput; }
        public long getTotalReplays() { return totalReplays; }
        public void setTotalReplays(long totalReplays) { this.totalReplays = totalReplays; }
        public long getTotalRecoveries() { return totalRecoveries; }
        public void setTotalRecoveries(long totalRecoveries) { this.totalRecoveries = totalRecoveries; }
        public double getMemoryUsage() { return memoryUsage; }
        public void setMemoryUsage(double memoryUsage) { this.memoryUsage = memoryUsage; }
        public double getCpuUsage() { return cpuUsage; }
        public void setCpuUsage(double cpuUsage) { this.cpuUsage = cpuUsage; }
    }

    /**
     * Cluster topology model
     */
    class ClusterTopology {
        private String currentNodeId;
        private java.util.List<NodeInfo> nodes;
        private java.util.Map<String, java.util.List<String>> topicRoutes;

        // Getters and Setters
        public String getCurrentNodeId() { return currentNodeId; }
        public void setCurrentNodeId(String currentNodeId) { this.currentNodeId = currentNodeId; }
        public java.util.List<NodeInfo> getNodes() { return nodes; }
        public void setNodes(java.util.List<NodeInfo> nodes) { this.nodes = nodes; }
        public java.util.Map<String, java.util.List<String>> getTopicRoutes() { return topicRoutes; }
        public void setTopicRoutes(java.util.Map<String, java.util.List<String>> topicRoutes) { this.topicRoutes = topicRoutes; }
    }

    /**
     * Node information model
     */
    class NodeInfo {
        private String nodeId;
        private String host;
        private int port;
        private String status;
        private long lastHeartbeat;
        private int activeConnections;
        private long messageCount;

        // Getters and Setters
        public String getNodeId() { return nodeId; }
        public void setNodeId(String nodeId) { this.nodeId = nodeId; }
        public String getHost() { return host; }
        public void setHost(String host) { this.host = host; }
        public int getPort() { return port; }
        public void setPort(int port) { this.port = port; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public long getLastHeartbeat() { return lastHeartbeat; }
        public void setLastHeartbeat(long lastHeartbeat) { this.lastHeartbeat = lastHeartbeat; }
        public int getActiveConnections() { return activeConnections; }
        public void setActiveConnections(int activeConnections) { this.activeConnections = activeConnections; }
        public long getMessageCount() { return messageCount; }
        public void setMessageCount(long messageCount) { this.messageCount = messageCount; }
    }
}