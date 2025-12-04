package io.openmessaging.broker.message;

import io.openmessaging.message.Message;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存消息路由实现
 * 提供高效的消息路由功能，支持跨节点主题消息不重复投递
 */
public class InMemoryMessageRouter implements MessageRouter {

    private final ConcurrentHashMap<String, Set<String>> topicRoutesMap; // 主题到Broker地址集合的映射
    private final ConcurrentHashMap<String, String> queueRoutesMap; // 队列到Broker地址的映射
    private final ConcurrentHashMap<String, Set<String>> messageDeliveryMap; // 消息ID到消费者ID集合的映射

    /**
     * 构造函数
     */
    public InMemoryMessageRouter() {
        this.topicRoutesMap = new ConcurrentHashMap<>();
        this.queueRoutesMap = new ConcurrentHashMap<>();
        this.messageDeliveryMap = new ConcurrentHashMap<>();
    }

    @Override
    public boolean routeMessage(Message message) {
        if (message == null) {
            return false;
        }

        // 检查消息是否有主题或队列
        if (message.headers() == null || (!message.headers().containsKey("TOPIC") && !message.headers().containsKey("QUEUE"))) {
            return false;
        }

        // 根据主题或队列路由消息
        if (message.headers().containsKey("TOPIC")) {
            String topic = message.headers().getString("TOPIC");
            return routeMessageByTopic(message, topic);
        } else {
            String queue = message.headers().getString("QUEUE");
            return routeMessageByQueue(message, queue);
        }
    }

    /**
     * 根据主题路由消息
     *
     * @param message 要路由的消息
     * @param topic 主题
     * @return 路由是否成功
     */
    private boolean routeMessageByTopic(Message message, String topic) {
        if (topic == null) {
            return false;
        }

        // 获取主题的路由列表
        Set<String> brokerAddresses = topicRoutesMap.get(topic);
        if (brokerAddresses == null || brokerAddresses.isEmpty()) {
            return false;
        }

        // 路由消息到所有相关的Broker
        for (String brokerAddress : brokerAddresses) {
            // TODO: 实现消息路由到Broker的逻辑
            System.out.println("Routing message to broker: " + brokerAddress + ", messageId: " + message.messageId());
        }

        return true;
    }

    /**
     * 根据队列路由消息
     *
     * @param message 要路由的消息
     * @param queue 队列
     * @return 路由是否成功
     */
    private boolean routeMessageByQueue(Message message, String queue) {
        if (queue == null) {
            return false;
        }

        // 获取队列的路由
        String brokerAddress = queueRoutesMap.get(queue);
        if (brokerAddress == null) {
            return false;
        }

        // 路由消息到指定的Broker
        // TODO: 实现消息路由到Broker的逻辑
        System.out.println("Routing message to broker: " + brokerAddress + ", messageId: " + message.messageId());

        return true;
    }

    @Override
    public boolean registerTopicRoute(String topic, String brokerAddress) {
        if (topic == null || brokerAddress == null) {
            return false;
        }

        // 添加主题路由
        topicRoutesMap.computeIfAbsent(topic, k -> ConcurrentHashMap.newKeySet()).add(brokerAddress);

        return true;
    }

    @Override
    public boolean unregisterTopicRoute(String topic, String brokerAddress) {
        if (topic == null || brokerAddress == null) {
            return false;
        }

        // 移除主题路由
        Set<String> brokerAddresses = topicRoutesMap.get(topic);
        if (brokerAddresses != null) {
            brokerAddresses.remove(brokerAddress);
            // 如果主题的路由列表为空，则删除该主题
            if (brokerAddresses.isEmpty()) {
                topicRoutesMap.remove(topic);
            }
        }

        return true;
    }

    @Override
    public String[] getTopicRoutes(String topic) {
        if (topic == null) {
            return new String[0];
        }

        // 获取主题的路由列表
        Set<String> brokerAddresses = topicRoutesMap.get(topic);
        if (brokerAddresses == null || brokerAddresses.isEmpty()) {
            return new String[0];
        }

        // 转换为数组并返回
        return brokerAddresses.toArray(new String[0]);
    }

    @Override
    public boolean registerQueueRoute(String queue, String brokerAddress) {
        if (queue == null || brokerAddress == null) {
            return false;
        }

        // 添加队列路由
        queueRoutesMap.put(queue, brokerAddress);

        return true;
    }

    @Override
    public boolean unregisterQueueRoute(String queue, String brokerAddress) {
        if (queue == null || brokerAddress == null) {
            return false;
        }

        // 移除队列路由
        String registeredBrokerAddress = queueRoutesMap.get(queue);
        if (registeredBrokerAddress != null && registeredBrokerAddress.equals(brokerAddress)) {
            queueRoutesMap.remove(queue);
        }

        return true;
    }

    @Override
    public String getQueueRoute(String queue) {
        if (queue == null) {
            return null;
        }

        // 获取队列的路由
        return queueRoutesMap.get(queue);
    }

    @Override
    public boolean isMessageDelivered(String messageId, String consumerId) {
        if (messageId == null || consumerId == null) {
            return false;
        }

        // 检查消息是否已经投递过给该消费者
        Set<String> consumerIds = messageDeliveryMap.get(messageId);
        if (consumerIds != null && consumerIds.contains(consumerId)) {
            return true;
        }

        return false;
    }

    @Override
    public boolean markMessageAsDelivered(String messageId, String consumerId) {
        if (messageId == null || consumerId == null) {
            return false;
        }

        // 标记消息为已投递过给该消费者
        messageDeliveryMap.computeIfAbsent(messageId, k -> ConcurrentHashMap.newKeySet()).add(consumerId);

        return true;
    }

    @Override
    public void close() {
        // 清空所有数据
        topicRoutesMap.clear();
        queueRoutesMap.clear();
        messageDeliveryMap.clear();
    }
}
