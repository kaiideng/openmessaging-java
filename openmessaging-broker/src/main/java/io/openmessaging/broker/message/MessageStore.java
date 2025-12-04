package io.openmessaging.broker.message;

import io.openmessaging.message.Message;

import java.util.List;

/**
 * 消息存储接口
 * 提供消息的持久化和缓存功能
 */
public interface MessageStore {

    /**
     * 存储消息
     *
     * @param message 要存储的消息
     * @return 存储是否成功
     */
    boolean storeMessage(Message message);

    /**
     * 批量存储消息
     *
     * @param messages 要存储的消息列表
     * @return 存储是否成功
     */
    boolean storeMessages(List<Message> messages);

    /**
     * 根据消息ID获取消息
     *
     * @param messageId 消息ID
     * @return 消息对象，如果找不到则返回null
     */
    Message getMessage(String messageId);

    /**
     * 根据主题获取消息
     *
     * @param topic 主题
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 消息列表
     */
    List<Message> getMessagesByTopic(String topic, long offset, int limit);

    /**
     * 根据队列获取消息
     *
     * @param queue 队列
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 消息列表
     */
    List<Message> getMessagesByQueue(String queue, long offset, int limit);

    /**
     * 删除消息
     *
     * @param messageId 消息ID
     * @return 删除是否成功
     */
    boolean deleteMessage(String messageId);

    /**
     * 批量删除消息
     *
     * @param messageIds 消息ID列表
     * @return 删除是否成功
     */
    boolean deleteMessages(List<String> messageIds);

    /**
     * 获取消息存储的大小
     *
     * @return 消息存储的大小
     */
    long getMessageStoreSize();

    /**
     * 获取消息存储的消息数量
     *
     * @return 消息存储的消息数量
     */
    long getMessageCount();

    /**
     * 刷新消息到磁盘
     */
    void flush();

    /**
     * 关闭消息存储
     */
    void close();
}
