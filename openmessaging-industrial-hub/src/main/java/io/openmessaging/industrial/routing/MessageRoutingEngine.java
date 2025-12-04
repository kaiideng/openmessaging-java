package io.openmessaging.industrial.routing;

import io.openmessaging.message.Message;

import java.util.List;

/**
 * 消息路由引擎接口，用于根据自定义规则配置进行消息路由
 */
public interface MessageRoutingEngine {

    /**
     * 注册消息路由规则
     * 
     * @param rule 消息路由规则配置
     */
    void registerRouteRule(MessageRouteRule rule);

    /**
     * 注销消息路由规则
     * 
     * @param ruleId 消息路由规则配置ID
     */
    void unregisterRouteRule(String ruleId);

    /**
     * 获取所有注册的消息路由规则
     * 
     * @return 消息路由规则配置列表
     */
    List<MessageRouteRule> getAllRouteRules();

    /**
     * 获取指定ID的消息路由规则
     * 
     * @param ruleId 消息路由规则配置ID
     * @return 消息路由规则配置，如果不存在则返回null
     */
    MessageRouteRule getRouteRuleById(String ruleId);

    /**
     * 路由消息到目标设备或系统
     * 
     * @param message 要路由的消息
     * @return 路由结果，包含成功路由到的目标ID列表
     */
    RoutingResult routeMessage(Message message);

    /**
     * 检查消息是否满足指定的路由规则
     * 
     * @param message 要检查的消息
     * @param ruleId 消息路由规则配置ID
     * @return 如果满足则返回true，否则返回false
     */
    boolean checkMessageAgainstRule(Message message, String ruleId);

    /**
     * 重新加载所有消息路由规则
     */
    void reloadRouteRules();

    /**
     * 消息路由结果类
     */
    class RoutingResult {
        private String messageId;
        private List<String> successfullyRoutedTargets;
        private List<String> failedRoutedTargets;
        private long routingTimeMs;

        // Getters and Setters
        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(String messageId) {
            this.messageId = messageId;
        }

        public List<String> getSuccessfullyRoutedTargets() {
            return successfullyRoutedTargets;
        }

        public void setSuccessfullyRoutedTargets(List<String> successfullyRoutedTargets) {
            this.successfullyRoutedTargets = successfullyRoutedTargets;
        }

        public List<String> getFailedRoutedTargets() {
            return failedRoutedTargets;
        }

        public void setFailedRoutedTargets(List<String> failedRoutedTargets) {
            this.failedRoutedTargets = failedRoutedTargets;
        }

        public long getRoutingTimeMs() {
            return routingTimeMs;
        }

        public void setRoutingTimeMs(long routingTimeMs) {
            this.routingTimeMs = routingTimeMs;
        }
    }
}