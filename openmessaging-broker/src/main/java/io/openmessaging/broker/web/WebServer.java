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

package io.openmessaging.broker.web;

import io.openmessaging.broker.config.BrokerConfig;
import io.openmessaging.broker.service.MessageService;
import io.openmessaging.broker.manager.ClusterManager;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.websocket.WsContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Web server that provides REST API and WebSocket support
 */
public class WebServer {

    private static final Logger logger = LoggerFactory.getLogger(WebServer.class);
    private final BrokerConfig config;
    private final MessageService messageService;
    private final ClusterManager clusterManager;

    private Javalin app;
    private final Map<String, WsContext> webSocketClients = new ConcurrentHashMap<>();
    private ScheduledExecutorService metricsScheduler;

    public WebServer(BrokerConfig config, MessageService messageService, ClusterManager clusterManager) {
        this.config = config;
        this.messageService = messageService;
        this.clusterManager = clusterManager;
    }

    public void start() throws Exception {
        // 创建Javalin应用
        app = Javalin.create(config -> {
            config.enableCorsForAllOrigins();
            config.addStaticFiles("web"); // 静态文件目录
        });

        // Configure REST API routes
        configureRestApiRoutes();

        // Configure WebSocket routes
        configureWebSocketRoutes();

        // Start scheduled task to push real-time metrics
        startMetricsScheduler();

        // 启动服务器
        app.start(config.getWebPort());
        logger.info("Web server started on port {}", config.getWebPort());
    }

    public void stop() {
        if (metricsScheduler != null) {
            metricsScheduler.shutdown();
        }
        if (app != null) {
            app.stop();
        }
        logger.info("Web server stopped");
    }

    private void configureRestApiRoutes() {
        // Cluster information API
        app.get("/api/cluster/nodes", this::getClusterNodes);
        app.get("/api/cluster/routes", this::getClusterRoutes);
        app.get("/api/cluster/stats", this::getClusterStats);

        // Message service API
        app.get("/api/messages/topics", this::getAllTopics);
        app.get("/api/messages/topic/{topic}/stats", this::getTopicStats);
        app.get("/api/messages/topic/{topic}/messages", this::getTopicMessages);
        app.post("/api/messages/topic/{topic}/messages", this::publishMessage);

        // Consumer API
        app.get("/api/consumers", this::getAllConsumers);
        app.get("/api/consumers/{consumerId}/offsets", this::getConsumerOffsets);
        app.post("/api/consumers/{consumerId}/topics/{topic}/reset-offset", this::resetConsumerOffset);

        // Replay progress API
        app.get("/api/replay/progress", this::getAllReplayProgress);
        app.get("/api/replay/progress/{consumerId}/{topic}", this::getReplayProgress);
        app.post("/api/replay/start", this::startReplay);
        app.post("/api/replay/stop", this::stopReplay);

        // Health check
        app.get("/api/health", ctx -> ctx.json(Map.of("status", "healthy")));
    }

    private void configureWebSocketRoutes() {
        app.ws("/ws/metrics", ws -> {
            ws.onConnect(ctx -> {
                String clientId = ctx.sessionId();
                webSocketClients.put(clientId, ctx);
                logger.info("WebSocket client connected: {}", clientId);
            });

            ws.onClose(ctx -> {
                String clientId = ctx.sessionId();
                webSocketClients.remove(clientId);
                logger.info("WebSocket client disconnected: {}", clientId);
            });

            ws.onMessage(ctx -> {
                String message = ctx.message();
                logger.debug("Received WebSocket message from {}: {}", ctx.sessionId(), message);
                // Can handle client messages
            });
        });
    }

    private void startMetricsScheduler() {
        metricsScheduler = Executors.newSingleThreadScheduledExecutor();
        metricsScheduler.scheduleAtFixedRate(() -> {
            try {
                Map<String, Object> metrics = collectMetrics();
                broadcastMetrics(metrics);
            } catch (Exception e) {
                logger.error("Failed to collect or broadcast metrics", e);
            }
        }, 0, 1, TimeUnit.SECONDS); // 每秒推送一次指标
    }

    private Map<String, Object> collectMetrics() {
        Map<String, Object> metrics = new ConcurrentHashMap<>();

        // 集群指标
        metrics.put("cluster.nodes", clusterManager.getAllNodes());
        metrics.put("cluster.routes", clusterManager.getAllRoutes());
        metrics.put("cluster.stats", clusterManager.getClusterStats());

        // 消息指标
        metrics.put("message.topics", messageService.getAllTopics());
        metrics.put("message.totalCount", messageService.getMessageCount());

        // 消费者指标
        metrics.put("consumer.count", messageService.getConsumerCount());

        return metrics;
    }

    private void broadcastMetrics(Map<String, Object> metrics) {
        String jsonMetrics = com.fasterxml.jackson.databind.ObjectMapperUtil.writeValueAsString(metrics);
        webSocketClients.values().forEach(client -> {
            if (client.session().isOpen()) {
                client.send(jsonMetrics);
            }
        });
    }

    // REST API handler methods
    private void getClusterNodes(Context ctx) {
        ctx.json(clusterManager.getAllNodes());
    }

    private void getClusterRoutes(Context ctx) {
        ctx.json(clusterManager.getAllRoutes());
    }

    private void getClusterStats(Context ctx) {
        ctx.json(clusterManager.getClusterStats());
    }

    private void getAllTopics(Context ctx) {
        ctx.json(messageService.getAllTopics());
    }

    private void getTopicStats(Context ctx) {
        String topic = ctx.pathParam("topic");
        Map<String, Object> stats = Map.of(
                "topic", topic,
                "messageCount", messageService.getMessageCount(topic),
                "consumerCount", messageService.getConsumerCount(topic)
        );
        ctx.json(stats);
    }

    private void getTopicMessages(Context ctx) {
        String topic = ctx.pathParam("topic");
        long offset = ctx.queryParamAsClass("offset", Long.class).getOrDefault(0L);
        int limit = ctx.queryParamAsClass("limit", Integer.class).getOrDefault(100);
        ctx.json(messageService.getMessages(topic, offset, limit));
    }

    private void publishMessage(Context ctx) {
        String topic = ctx.pathParam("topic");
        io.openmessaging.Message message = ctx.bodyAsClass(io.openmessaging.Message.class);
        long offset = messageService.storeMessage(topic, message);
        ctx.json(Map.of("offset", offset));
    }

    private void getAllConsumers(Context ctx) {
        ctx.json(messageService.getAllConsumers());
    }

    private void getConsumerOffsets(Context ctx) {
        String consumerId = ctx.pathParam("consumerId");
        ctx.json(messageService.getConsumerOffsets(consumerId));
    }

    private void resetConsumerOffset(Context ctx) {
        String consumerId = ctx.pathParam("consumerId");
        String topic = ctx.pathParam("topic");
        long offset = ctx.bodyAsClass(Long.class);
        messageService.resetConsumerOffset(consumerId, topic, offset);
        ctx.status(204);
    }

    private void getAllReplayProgress(Context ctx) {
        ctx.json(messageService.getAllReplayProgress());
    }

    private void getReplayProgress(Context ctx) {
        String consumerId = ctx.pathParam("consumerId");
        String topic = ctx.pathParam("topic");
        ctx.json(messageService.getReplayProgress(consumerId, topic));
    }

    private void startReplay(Context ctx) {
        Map<String, Object> request = ctx.bodyAsClass(Map.class);
        String consumerId = (String) request.get("consumerId");
        String topic = (String) request.get("topic");
        long startTime = (Long) request.get("startTime");
        long endTime = (Long) request.get("endTime");
        messageService.startReplay(consumerId, topic, startTime, endTime);
        ctx.status(204);
    }

    private void stopReplay(Context ctx) {
        Map<String, Object> request = ctx.bodyAsClass(Map.class);
        String consumerId = (String) request.get("consumerId");
        String topic = (String) request.get("topic");
        messageService.stopReplay(consumerId, topic);
        ctx.status(204);
    }
}
