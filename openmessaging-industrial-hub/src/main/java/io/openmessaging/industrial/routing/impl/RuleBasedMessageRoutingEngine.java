package io.openmessaging.industrial.routing.impl;

import io.openmessaging.message.Message;
import io.openmessaging.industrial.routing.MessageRouteRule;
import io.openmessaging.industrial.routing.MessageRoutingEngine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 基于规则匹配的消息路由引擎实现
 */
public class RuleBasedMessageRoutingEngine implements MessageRoutingEngine {

    private final Map<String, MessageRouteRule> routeRules = new HashMap<>();

    @Override
    public void registerRouteRule(MessageRouteRule rule) {
        if (rule == null || rule.getRuleId() == null) {
            throw new IllegalArgumentException("RouteRule or ruleId cannot be null");
        }

        routeRules.put(rule.getRuleId(), rule);
    }

    @Override
    public void unregisterRouteRule(String ruleId) {
        if (ruleId == null) {
            throw new IllegalArgumentException("RuleId cannot be null");
        }

        routeRules.remove(ruleId);
    }

    @Override
    public List<MessageRouteRule> getAllRouteRules() {
        return new ArrayList<>(routeRules.values());
    }

    @Override
    public MessageRouteRule getRouteRuleById(String ruleId) {
        if (ruleId == null) {
            throw new IllegalArgumentException("RuleId cannot be null");
        }
        return routeRules.get(ruleId);
    }

    @Override
    public RoutingResult routeMessage(Message message) {
        if (message == null) {
            throw new IllegalArgumentException("Message cannot be null");
        }

        long startTime = System.currentTimeMillis();
        RoutingResult result = new RoutingResult();
        result.setMessageId(message.header().getMessageId());
        result.setSuccessfullyRoutedTargets(new ArrayList<>());
        result.setFailedRoutedTargets(new ArrayList<>());

        // 遍历所有路由规则，找到匹配的规则
        for (MessageRouteRule rule : routeRules.values()) {
            // 检查消息是否满足路由规则的条件
            if (checkMessageAgainstRule(message, rule.getRuleId())) {
                // 满足条件，执行路由动作
                for (MessageRouteRule.RouteAction action : rule.getActions()) {
                    switch (action.getActionType()) {
                        case "ROUTE_TO_DEVICE":
                            // 路由到指定设备
                            String deviceId = (String) action.getParameters().get("DEVICE_ID");
                            if (routeToDevice(message, deviceId)) {
                                result.getSuccessfullyRoutedTargets().add(deviceId);
                            } else {
                                result.getFailedRoutedTargets().add(deviceId);
                            }
                            break;
                        case "ROUTE_TO_SYSTEM":
                            // 路由到指定系统
                            String systemId = (String) action.getParameters().get("SYSTEM_ID");
                            if (routeToSystem(message, systemId)) {
                                result.getSuccessfullyRoutedTargets().add(systemId);
                            } else {
                                result.getFailedRoutedTargets().add(systemId);
                            }
                            break;
                        case "TRANSFORM_AND_ROUTE":
                            // 转换消息格式并路由
                            String targetProtocol = (String) action.getParameters().get("TARGET_PROTOCOL");
                            String targetId = (String) action.getParameters().get("TARGET_ID");
                            if (transformAndRoute(message, targetProtocol, targetId)) {
                                result.getSuccessfullyRoutedTargets().add(targetId);
                            } else {
                                result.getFailedRoutedTargets().add(targetId);
                            }
                            break;
                        default:
                            // 不支持的路由动作类型
                            break;
                    }
                }
            }
        }

        // 计算路由时间
        result.setRoutingTimeMs(System.currentTimeMillis() - startTime);

        return result;
    }

    @Override
    public boolean checkMessageAgainstRule(Message message, String ruleId) {
        if (message == null || ruleId == null) {
            throw new IllegalArgumentException("Message or ruleId cannot be null");
        }

        MessageRouteRule rule = routeRules.get(ruleId);
        if (rule == null) {
            throw new IllegalArgumentException("RouteRule not found: " + ruleId);
        }

        // 如果没有条件，默认匹配
        if (rule.getConditions() == null || rule.getConditions().isEmpty()) {
            return true;
        }

        // 检查所有条件是否满足
        for (MessageRouteRule.RouteCondition condition : rule.getConditions()) {
            if (!checkCondition(message, condition)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public void reloadRouteRules() {
        // 这里可以实现从配置文件或数据库重新加载路由规则的逻辑
        // 目前暂时不实现
    }

    /**
     * 检查消息是否满足指定的路由条件
     * 
     * @param message 要检查的消息
     * @param condition 路由条件
     * @return 如果满足则返回true，否则返回false
     */
    private boolean checkCondition(Message message, MessageRouteRule.RouteCondition condition) {
        // 获取消息中的字段值
        Object fieldValue = getMessageFieldValue(message, condition.getFieldName());

        // 根据操作符进行比较
        switch (condition.getOperator()) {
            case "EQUALS":
                return fieldValue != null && fieldValue.equals(condition.getValue());
            case "NOT_EQUALS":
                return fieldValue == null || !fieldValue.equals(condition.getValue());
            case "GREATER_THAN":
                if (fieldValue instanceof Number && condition.getValue() instanceof Number) {
                    return ((Number) fieldValue).doubleValue() > ((Number) condition.getValue()).doubleValue();
                }
                return false;
            case "LESS_THAN":
                if (fieldValue instanceof Number && condition.getValue() instanceof Number) {
                    return ((Number) fieldValue).doubleValue() < ((Number) condition.getValue()).doubleValue();
                }
                return false;
            case "GREATER_THAN_OR_EQUAL":
                if (fieldValue instanceof Number && condition.getValue() instanceof Number) {
                    return ((Number) fieldValue).doubleValue() >= ((Number) condition.getValue()).doubleValue();
                }
                return false;
            case "LESS_THAN_OR_EQUAL":
                if (fieldValue instanceof Number && condition.getValue() instanceof Number) {
                    return ((Number) fieldValue).doubleValue() <= ((Number) condition.getValue()).doubleValue();
                }
                return false;
            case "CONTAINS":
                if (fieldValue instanceof String && condition.getValue() instanceof String) {
                    return ((String) fieldValue).contains((String) condition.getValue());
                }
                return false;
            case "STARTS_WITH":
                if (fieldValue instanceof String && condition.getValue() instanceof String) {
                    return ((String) fieldValue).startsWith((String) condition.getValue());
                }
                return false;
            case "ENDS_WITH":
                if (fieldValue instanceof String && condition.getValue() instanceof String) {
                    return ((String) fieldValue).endsWith((String) condition.getValue());
                }
                return false;
            default:
                // 不支持的操作符
                return false;
        }
    }

    /**
     * 从消息中获取指定字段的值
     * 
     * @param message 消息
     * @param fieldName 字段名
     * @return 字段值，如果字段不存在则返回null
     */
    private Object getMessageFieldValue(Message message, String fieldName) {
        if (message == null || fieldName == null) {
            return null;
        }

        // 首先从消息属性中获取字段值
        if (message.properties().containsKey(fieldName)) {
            // 由于KeyValue接口没有get()方法，我们使用getString()方法来获取字段值
            return message.properties().getString(fieldName);
        }

        // 如果消息头中没有，从消息体中获取
        // 这里需要根据消息体的类型进行解析
        // 目前暂时不实现

        return null;
    }

    /**
     * 路由消息到指定设备
     * 
     * @param message 要路由的消息
     * @param deviceId 目标设备ID
     * @return 如果路由成功则返回true，否则返回false
     */
    private boolean routeToDevice(Message message, String deviceId) {
        // 这里需要实现将消息路由到指定设备的逻辑
        // 可以结合协议转换器将OpenMessaging消息转换为设备支持的工业协议消息
        // 目前暂时不实现，返回true表示路由成功
        return true;
    }

    /**
     * 路由消息到指定系统
     * 
     * @param message 要路由的消息
     * @param systemId 目标系统ID
     * @return 如果路由成功则返回true，否则返回false
     */
    private boolean routeToSystem(Message message, String systemId) {
        // 这里需要实现将消息路由到指定系统的逻辑
        // 目前暂时不实现，返回true表示路由成功
        return true;
    }

    /**
     * 转换消息格式并路由
     * 
     * @param message 要路由的消息
     * @param targetProtocol 目标协议
     * @param targetId 目标ID
     * @return 如果路由成功则返回true，否则返回false
     */
    private boolean transformAndRoute(Message message, String targetProtocol, String targetId) {
        // 这里需要实现将消息转换为目标协议格式并路由的逻辑
        // 可以结合协议转换器进行协议转换
        // 目前暂时不实现，返回true表示路由成功
        return true;
    }
}