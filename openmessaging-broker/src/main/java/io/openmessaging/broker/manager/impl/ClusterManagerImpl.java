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
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.openmessaging.broker.manager.impl;

import io.openmessaging.broker.manager.ClusterManager;
import io.openmessaging.broker.config.BrokerConfig;
import io.openmessaging.broker.model.ClusterNode;
import io.openmessaging.broker.model.RouteInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 集群管理实现类，负责管理集群节点和路由拓扑
 */
public class ClusterManagerImpl implements ClusterManager {

    private static final Logger logger = LoggerFactory.getLogger(ClusterManagerImpl.class);
    private final BrokerConfig config;

    // 集群节点信息
    private final ConcurrentMap<String, ClusterNode> clusterNodes = new ConcurrentHashMap<>();
    // 主题路由信息
    private final ConcurrentMap<String, RouteInfo> topicRoutes = new ConcurrentHashMap<>();
    // 节点心跳时间
    private final ConcurrentMap<String, Long> nodeHeartbeats = new ConcurrentHashMap<>();

    // 定期检查节点存活任务
    private ScheduledExecutorService scheduler;
    private static final long HEARTBEAT_TIMEOUT = 30000; // 30秒

    public ClusterManagerImpl(BrokerConfig config) {
        this.config = config;
    }

    @Override
    public void start() {
        // 注册自己到集群
        registerSelf();

        // 启动节点心跳检查
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::checkNodeHeartbeats, 10000, 10000, TimeUnit.MILLISECONDS);

        // 模拟其他节点加入（实际应该从配置或注册中心获取）
        for (String nodeAddress : config.getClusterNodes()) {
            if (!nodeAddress.equals(getSelfAddress())) {
                ClusterNode node = new ClusterNode();
                node.setNodeId(extractNodeId(nodeAddress));
                node.setAddress(nodeAddress);
                node.setStatus("ALIVE");
                node.setLastHeartbeat(System.currentTimeMillis());
                clusterNodes.put(node.getNodeId(), node);
                nodeHeartbeats.put(node.getNodeId(), node.getLastHeartbeat());
            }
        }

        logger.info("Cluster manager started with {} nodes", clusterNodes.size());
    }

    @Override
    public void stop() {
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        logger.info("Cluster manager stopped");
    }

    @Override
    public void registerSelf() {
        ClusterNode selfNode = new ClusterNode();
        selfNode.setNodeId(config.getBrokerId());
        selfNode.setAddress(getSelfAddress());
        selfNode.setStatus("ALIVE");
        selfNode.setLastHeartbeat(System.currentTimeMillis());
        selfNode.setTcpPort(config.getTcpPort());
        selfNode.setWebPort(config.getWebPort());

        clusterNodes.put(selfNode.getNodeId(), selfNode);
        nodeHeartbeats.put(selfNode.getNodeId(), selfNode.getLastHeartbeat());

        logger.info("Self node registered: {}", selfNode);
    }

    @Override
    public List<ClusterNode> getAllNodes() {
        return new ArrayList<>(clusterNodes.values());
    }

    @Override
    public ClusterNode getNodeInfo(String nodeId) {
        return clusterNodes.get(nodeId);
    }

    @Override
    public boolean isNodeAlive(String nodeId) {
        Long lastHeartbeat = nodeHeartbeats.get(nodeId);
        return lastHeartbeat != null && (System.currentTimeMillis() - lastHeartbeat) < HEARTBEAT_TIMEOUT;
    }

    @Override
    public void registerTopicRoute(String topic, RouteInfo routeInfo) {
        topicRoutes.put(topic, routeInfo);
        logger.info("Topic route registered: {} -> {}", topic, routeInfo);
    }

    @Override
    public RouteInfo getTopicRoute(String topic) {
        return topicRoutes.get(topic);
    }

    @Override
    public Map<String, RouteInfo> getAllTopicRoutes() {
        return new HashMap<>(topicRoutes);
    }

    @Override
    public void removeTopicRoute(String topic) {
        topicRoutes.remove(topic);
        logger.info("Topic route removed: {}", topic);
    }

    @Override
    public Map<String, Object> getClusterStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalNodes", clusterNodes.size());
        stats.put("aliveNodes", clusterNodes.values().stream().filter(node -> isNodeAlive(node.getNodeId())).count());
        stats.put("totalTopics", topicRoutes.size());

        // 计算总连接数和消息数（近似）
        AtomicLong totalConnections = new AtomicLong(0);
        AtomicLong totalMessages = new AtomicLong(0);
        clusterNodes.values().forEach(node -> {
            totalConnections.addAndGet(node.getConnections());
            totalMessages.addAndGet(node.getTotalMessages());
        });

        stats.put("totalConnections", totalConnections.get());
        stats.put("totalMessages", totalMessages.get());

        return stats;
    }

    @Override
    public void onNodeJoin(ClusterNode node) {
        clusterNodes.put(node.getNodeId(), node);
        nodeHeartbeats.put(node.getNodeId(), node.getLastHeartbeat());
        logger.info("Node joined cluster: {}", node);
    }

    @Override
    public void onNodeLeave(String nodeId) {
        clusterNodes.remove(nodeId);
        nodeHeartbeats.remove(nodeId);
        logger.info("Node left cluster: {}", nodeId);

        // 重新分配该节点上的主题路由
        redistributeRoutes(nodeId);
    }

    /**
     * 检查节点心跳
     */
    private void checkNodeHeartbeats() {
        long currentTime = System.currentTimeMillis();
        List<String> deadNodes = new ArrayList<>();

        for (Map.Entry<String, Long> entry : nodeHeartbeats.entrySet()) {
            String nodeId = entry.getKey();
            Long lastHeartbeat = entry.getValue();

            if (currentTime - lastHeartbeat > HEARTBEAT_TIMEOUT) {
                deadNodes.add(nodeId);
                ClusterNode node = clusterNodes.get(nodeId);
                if (node != null) {
                    node.setStatus("DEAD");
                    logger.warn("Node marked as dead: {}", node);
                }
            }
        }

        // 处理死亡节点
        for (String deadNodeId : deadNodes) {
            onNodeLeave(deadNodeId);
        }
    }

    /**
     * 重新分配路由
     */
    private void redistributeRoutes(String nodeId) {
        // 找出所有属于该节点的主题路由
        List<String> topicsToRedistribute = new ArrayList<>();
        topicRoutes.forEach((topic, routeInfo) -> {
            if (routeInfo.getNodeIds().contains(nodeId)) {
                topicsToRedistribute.add(topic);
            }
        });

        // 重新分配这些主题到其他存活节点
        List<String> aliveNodeIds = clusterNodes.values().stream()
                .filter(node -> isNodeAlive(node.getNodeId()) && !node.getNodeId().equals(nodeId))
                .map(ClusterNode::getNodeId)
                .collect(Collectors.toList());

        if (aliveNodeIds.isEmpty()) {
            logger.warn("No alive nodes to redistribute routes");
            return;
        }

        for (String topic : topicsToRedistribute) {
            RouteInfo oldRoute = topicRoutes.get(topic);
            if (oldRoute != null) {
                List<String> newNodeIds = new ArrayList<>(oldRoute.getNodeIds());
                newNodeIds.remove(nodeId);

                // 如果没有节点了，分配到第一个存活节点
                if (newNodeIds.isEmpty()) {
                    newNodeIds.add(aliveNodeIds.get(0));
                }

                RouteInfo newRoute = new RouteInfo();
                newRoute.setTopic(topic);
                newRoute.setNodeIds(newNodeIds);
                newRoute.setPartitions(oldRoute.getPartitions());

                topicRoutes.put(topic, newRoute);
                logger.info("Route redistributed for topic {}: {} -> {}", topic, oldRoute, newRoute);
            }
        }
    }

    /**
     * 获取自身地址
     */
    private String getSelfAddress() {
        try {
            // 这里简单返回localhost，实际应该获取真实的IP地址
            return "localhost:" + config.getTcpPort();
        } catch (Exception e) {
            logger.warn("Failed to get self address, using localhost", e);
            return "localhost:" + config.getTcpPort();
        }
    }

    /**
     * 从地址中提取节点ID
     */
    private String extractNodeId(String address) {
        // 简单将地址转换为节点ID，实际应该有更合理的生成方式
        return "broker-" + address.replace(":", "-");
    }

    /**
     * 更新节点心跳
     */
    public void updateNodeHeartbeat(String nodeId) {
        nodeHeartbeats.put(nodeId, System.currentTimeMillis());
        ClusterNode node = clusterNodes.get(nodeId);
        if (node != null) {
            node.setLastHeartbeat(System.currentTimeMillis());
            if (!node.getStatus().equals("ALIVE")) {
                node.setStatus("ALIVE");
                logger.info("Node recovered: {}", node);
            }
        }
    }
}
