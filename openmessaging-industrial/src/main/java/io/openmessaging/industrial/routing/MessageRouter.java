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
package io.openmessaging.industrial.routing;

import io.openmessaging.message.Message;
import io.openmessaging.producer.Producer;
import io.openmessaging.producer.SendResult;
import io.openmessaging.KeyValue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import com.google.common.util.concurrent.ThreadFactoryBuilder;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 消息路由器类，用于根据路由规则将消息路由到相应的目的地
 */
public class MessageRouter {

    private final Producer producer;
    private final Map<String, List<RoutingRule>> workflowRules = new ConcurrentHashMap<>();
    private final List<RoutingRule> globalRules = new ArrayList<>();
    private final ExecutorService routingExecutor;
    private final AtomicLong routedMessageCount = new AtomicLong(0);
    private final AtomicLong routingErrorCount = new AtomicLong(0);

    public MessageRouter(Producer producer, int threadPoolSize) {
        this.producer = producer;
        this.routingExecutor = Executors.newFixedThreadPool(
            threadPoolSize,
            new ThreadFactoryBuilder().setNameFormat("message-router-%d").build()
        );
    }

    /**
     * 添加路由规则
     *
     * @param rule 要添加的路由规则
     */
    public void addRoutingRule(RoutingRule rule) {
        if (rule.getWorkflowId() != null) {
            workflowRules.computeIfAbsent(rule.getWorkflowId(), k -> new ArrayList<>()).add(rule);
        } else {
            globalRules.add(rule);
        }
    }

    /**
     * 移除路由规则
     *
     * @param ruleId 要移除的规则ID
     */
    public void removeRoutingRule(String ruleId) {
        // 从工作流规则中移除
        workflowRules.values().forEach(rules -> rules.removeIf(rule -> rule.getRuleId().equals(ruleId)));
        // 从全局规则中移除
        globalRules.removeIf(rule -> rule.getRuleId().equals(ruleId));
    }

    /**
     * 获取所有路由规则
     *
     * @return 所有路由规则列表
     */
    public List<RoutingRule> getAllRoutingRules() {
        List<RoutingRule> allRules = new ArrayList<>(globalRules);
        workflowRules.values().forEach(allRules::addAll);
        return allRules;
    }

    /**
     * 路由消息
     *
     * @param message 要路由的消息
     * @return 路由结果列表的CompletableFuture
     */
    public CompletableFuture<List<SendResult>> routeMessage(Message message) {
        return CompletableFuture.supplyAsync(() -> {
            routedMessageCount.incrementAndGet();
            List<CompletableFuture<SendResult>> sendFutures = new ArrayList<>();

            try {
                // 获取消息对应的工作流ID
                String workflowId = message.properties().getString("workflowId");

                // 应用工作流特定规则
                if (workflowId != null && workflowRules.containsKey(workflowId)) {
                    List<RoutingRule> rules = workflowRules.get(workflowId);
                    applyRules(message, rules, sendFutures);
                }

                // 应用全局规则
                applyRules(message, globalRules, sendFutures);

                // 等待所有发送操作完成
                return sendFutures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList());
            } catch (Exception e) {
                routingErrorCount.incrementAndGet();
                throw new RuntimeException("Failed to route message", e);
            }
        }, routingExecutor);
    }

    /**
     * 应用路由规则
     *
     * @param message       要路由的消息
     * @param rules         要应用的规则列表
     * @param sendFutures   发送结果的CompletableFuture列表
     */
    private void applyRules(Message message, List<RoutingRule> rules, List<CompletableFuture<SendResult>> sendFutures) {
        for (RoutingRule rule : rules) {
            if (rule.matches(message)) {
                for (String destination : rule.getTargetDestinations()) {
                    // 创建消息副本并设置目标目的地
                    Message routedMessage = producer.createMessage(destination, message.getData());
                    // 复制原始消息的属性信息
                    KeyValue originalProperties = message.properties();
                    KeyValue routedProperties = routedMessage.properties();
                    for (String key : originalProperties.keySet()) {
                        // 由于KeyValue接口没有get()方法，我们需要根据属性的类型使用相应的get方法
                        // 这里假设所有属性都是String类型，实际应用中需要根据属性的类型使用相应的get方法
                        routedProperties.put(key, originalProperties.getString(key));
                    }
                    // 设置路由规则ID
                    routedMessage.properties().put("routingRuleId", rule.getRuleId());

                    // 异步发送消息
                    CompletableFuture<SendResult> sendFuture = CompletableFuture.supplyAsync(() -> {
                        try {
                            return producer.send(routedMessage);
                        } catch (Exception e) {
                            routingErrorCount.incrementAndGet();
                            throw new RuntimeException("Failed to send routed message to destination: " + destination, e);
                        }
                    }, routingExecutor);

                    sendFutures.add(sendFuture);
                }
            }
        }
    }

    /**
     * 获取路由统计信息
     *
     * @return 路由统计信息
     */
    public RouterStats getStats() {
        return new RouterStats(
            routedMessageCount.get(),
            routingErrorCount.get(),
            getAllRoutingRules().size()
        );
    }

    /**
     * 关闭路由器
     */
    public void shutdown() {
        routingExecutor.shutdown();
        try {
            if (!routingExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                routingExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            routingExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 路由统计信息类
     */
    public static class RouterStats {
        private final long routedMessageCount;
        private final long routingErrorCount;
        private final int routingRuleCount;

        public RouterStats(long routedMessageCount, long routingErrorCount, int routingRuleCount) {
            this.routedMessageCount = routedMessageCount;
            this.routingErrorCount = routingErrorCount;
            this.routingRuleCount = routingRuleCount;
        }

        public long getRoutedMessageCount() {
            return routedMessageCount;
        }

        public long getRoutingErrorCount() {
            return routingErrorCount;
        }

        public int getRoutingRuleCount() {
            return routingRuleCount;
        }

        @Override
        public String toString() {
            return "RouterStats{" +
                "routedMessageCount=" + routedMessageCount +
                ", routingErrorCount=" + routingErrorCount +
                ", routingRuleCount=" + routingRuleCount +
                '}';
        }
    }
}