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

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * 消息路由规则类，用于定义消息的路由条件和目标
 */
public class RoutingRule {

    private final String ruleId;
    private final String workflowId;
    private final Predicate<Message> condition;
    private final List<String> targetDestinations;
    private final Map<String, String> properties;

    public RoutingRule(String ruleId, String workflowId, Predicate<Message> condition, List<String> targetDestinations, Map<String, String> properties) {
        this.ruleId = ruleId;
        this.workflowId = workflowId;
        this.condition = condition;
        this.targetDestinations = targetDestinations;
        this.properties = properties;
    }

    /**
     * 判断消息是否符合当前路由规则
     *
     * @param message 要判断的消息
     * @return 如果符合规则返回true，否则返回false
     */
    public boolean matches(Message message) {
        return condition.test(message);
    }

    /**
     * 获取规则ID
     *
     * @return 规则ID
     */
    public String getRuleId() {
        return ruleId;
    }

    /**
     * 获取工作流ID
     *
     * @return 工作流ID
     */
    public String getWorkflowId() {
        return workflowId;
    }

    /**
     * 获取目标目的地列表
     *
     * @return 目标目的地列表
     */
    public List<String> getTargetDestinations() {
        return targetDestinations;
    }

    /**
     * 获取规则属性
     *
     * @return 规则属性
     */
    public Map<String, String> getProperties() {
        return properties;
    }

    /**
     * 路由规则构建器类
     */
    public static class Builder {
        private String ruleId;
        private String workflowId;
        private Predicate<Message> condition = message -> true; // 默认匹配所有消息
        private List<String> targetDestinations;
        private Map<String, String> properties;

        public Builder ruleId(String ruleId) {
            this.ruleId = ruleId;
            return this;
        }

        public Builder workflowId(String workflowId) {
            this.workflowId = workflowId;
            return this;
        }

        public Builder condition(Predicate<Message> condition) {
            this.condition = condition;
            return this;
        }

        public Builder targetDestinations(List<String> targetDestinations) {
            this.targetDestinations = targetDestinations;
            return this;
        }

        public Builder properties(Map<String, String> properties) {
            this.properties = properties;
            return this;
        }

        public RoutingRule build() {
            if (ruleId == null || targetDestinations == null || targetDestinations.isEmpty()) {
                throw new IllegalArgumentException("RuleId and targetDestinations are required");
            }
            return new RoutingRule(ruleId, workflowId, condition, targetDestinations, properties);
        }
    }
}