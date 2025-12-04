package io.openmessaging.broker.message;

import io.openmessaging.message.Message;

/**
 * 消息路由接口
 * 提供消息的路由功能，支持跨节点主题消息不重复投递
 */
public interface MessageRouter {

    /**
     * 路由消息
     *
     * @param message 要路由的消息
     * @return 路由是否成功
     */
    boolean routeMessage(Message message);

    /**
     * 注册主题路由
     *
     * @param topic 主题
     * @param brokerAddress  broker地址
     * @return 注册是否成功
     */
    boolean registerTopicRoute(String topic, String brokerAddress);

    /**
     * 注销主题路由
     *
     * @param topic 主题
     * @param brokerAddress  broker地址
     * @return 注销是否成功
     */
    boolean unregisterTopicRoute(String topic, String brokerAddress);

    /**
     * 获取主题的路由列表
     *
     * @param topic 主题
     * @return  broker地址列表
     */
    String[] getTopicRoutes(String topic);

    /**
     * 注册队列路由
     *
     * @param queue 队列
     * @param brokerAddress  broker地址
     * @return 注册是否成功
     */
    boolean registerQueueRoute(String queue, String brokerAddress);

    /**
     * 注销队列路由
     *
     * @param queue 队列
     * @param brokerAddress  broker地址
     * @return 注销是否成功
     */
    boolean unregisterQueueRoute(String queue, String brokerAddress);

    /**
     * 获取队列的路由
     *
     * @param queue 队列
     * @return  broker地址
     */
    String getQueueRoute(String queue);

    /**
     * 检查消息是否已经投递过
     *
     * @param messageId 消息ID
     * @param consumerId 消费者ID
     * @return 是否已经投递过
     */
    boolean isMessageDelivered(String messageId, String consumerId);

    /**
     * 标记消息为已投递
     *
     * @param messageId 消息ID
     * @param consumerId 消费者ID
     * @return 标记是否成功
     */
    boolean markMessageAsDelivered(String messageId, String consumerId);

    /**
     * 关闭消息路由
     */
    void close();
}
