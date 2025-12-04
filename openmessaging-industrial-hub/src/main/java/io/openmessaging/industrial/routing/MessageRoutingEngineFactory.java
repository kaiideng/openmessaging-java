package io.openmessaging.industrial.routing;

import io.openmessaging.industrial.routing.impl.RuleBasedMessageRoutingEngine;

/**
 * 消息路由引擎工厂类，用于创建和管理消息路由引擎实例
 */
public class MessageRoutingEngineFactory {

    // 定义消息路由引擎类型
    public enum RoutingEngineType {
        RULE_BASED, // 基于规则匹配的路由引擎
        DYNAMIC,    // 动态路由引擎
        HYBRID       // 混合路由引擎
    }

    // 存储已创建的路由引擎实例
    private static final ThreadLocal<MessageRoutingEngine> routingEngineThreadLocal = new ThreadLocal<>();

    /**
     * 获取指定类型的消息路由引擎实例
     * 
     * @param type 路由引擎类型
     * @return 消息路由引擎实例
     */
    public static MessageRoutingEngine getRoutingEngine(RoutingEngineType type) {
        if (type == null) {
            throw new IllegalArgumentException("RoutingEngineType cannot be null");
        }

        MessageRoutingEngine engine = routingEngineThreadLocal.get();
        if (engine == null) {
            // 根据类型创建新的路由引擎实例
            switch (type) {
                case RULE_BASED:
                    engine = new RuleBasedMessageRoutingEngine();
                    break;
                case DYNAMIC:
                    // 动态路由引擎实现
                    // 目前暂时不实现，返回基于规则的路由引擎作为默认实现
                    engine = new RuleBasedMessageRoutingEngine();
                    break;
                case HYBRID:
                    // 混合路由引擎实现
                    // 目前暂时不实现，返回基于规则的路由引擎作为默认实现
                    engine = new RuleBasedMessageRoutingEngine();
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported RoutingEngineType: " + type);
            }

            routingEngineThreadLocal.set(engine);
        }

        return engine;
    }

    /**
     * 获取默认的消息路由引擎实例（基于规则匹配的路由引擎）
     * 
     * @return 消息路由引擎实例
     */
    public static MessageRoutingEngine getDefaultRoutingEngine() {
        return getRoutingEngine(RoutingEngineType.RULE_BASED);
    }

    /**
     * 清理当前线程的路由引擎实例
     */
    public static void clear() {
        routingEngineThreadLocal.remove();
    }
}