package io.openmessaging.broker.message;

import io.openmessaging.message.Message;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存消息存储实现
 * 提供高效的消息存储和检索功能
 */
public class InMemoryMessageStore implements MessageStore {

    private final ConcurrentHashMap<String, Message> messageMap; // 消息ID到消息的映射
    private final ConcurrentHashMap<String, List<String>> topicMessageIdsMap; // 主题到消息ID列表的映射
    private final ConcurrentHashMap<String, List<String>> queueMessageIdsMap; // 队列到消息ID列表的映射
    private final AtomicLong messageCount; // 消息数量
    private final AtomicLong messageStoreSize; // 消息存储大小

    /**
     * 构造函数
     */
    public InMemoryMessageStore() {
        this.messageMap = new ConcurrentHashMap<>();
        this.topicMessageIdsMap = new ConcurrentHashMap<>();
        this.queueMessageIdsMap = new ConcurrentHashMap<>();
        this.messageCount = new AtomicLong(0);
        this.messageStoreSize = new AtomicLong(0);
    }

    @Override
    public boolean storeMessage(Message message) {
        if (message == null || message.messageId() == null) {
            return false;
        }

        // 存储消息到消息映射
        messageMap.put(message.messageId(), message);

        // 添加消息ID到主题消息ID列表
        if (message.headers() != null && message.headers().containsKey("TOPIC")) {
            String topic = message.headers().getString("TOPIC");
            topicMessageIdsMap.computeIfAbsent(topic, k -> new ArrayList<>()).add(message.messageId());
        }

        // 添加消息ID到队列消息ID列表
        if (message.headers() != null && message.headers().containsKey("QUEUE")) {
            String queue = message.headers().getString("QUEUE");
            queueMessageIdsMap.computeIfAbsent(queue, k -> new ArrayList<>()).add(message.messageId());
        }

        // 更新消息数量和存储大小
        messageCount.incrementAndGet();
        // 暂时使用消息ID的长度作为消息大小的估计值
        messageStoreSize.addAndGet(message.messageId().length());

        return true;
    }

    @Override
    public boolean storeMessages(List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            return false;
        }

        for (Message message : messages) {
            storeMessage(message);
        }

        return true;
    }

    @Override
    public Message getMessage(String messageId) {
        if (messageId == null) {
            return null;
        }

        return messageMap.get(messageId);
    }

    @Override
    public List<Message> getMessagesByTopic(String topic, long offset, int limit) {
        if (topic == null || offset < 0 || limit <= 0) {
            return Collections.emptyList();
        }

        List<String> messageIds = topicMessageIdsMap.get(topic);
        if (messageIds == null || messageIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 计算起始索引和结束索引
        int startIndex = (int) Math.min(offset, messageIds.size() - 1);
        int endIndex = (int) Math.min(startIndex + limit, messageIds.size());

        // 获取消息ID列表的子集
        List<String> subsetMessageIds = messageIds.subList(startIndex, endIndex);

        // 转换为消息列表
        List<Message> messages = new ArrayList<>(subsetMessageIds.size());
        for (String messageId : subsetMessageIds) {
            Message message = messageMap.get(messageId);
            if (message != null) {
                messages.add(message);
            }
        }

        return messages;
    }

    @Override
    public List<Message> getMessagesByQueue(String queue, long offset, int limit) {
        if (queue == null || offset < 0 || limit <= 0) {
            return Collections.emptyList();
        }

        List<String> messageIds = queueMessageIdsMap.get(queue);
        if (messageIds == null || messageIds.isEmpty()) {
            return Collections.emptyList();
        }

        // 计算起始索引和结束索引
        int startIndex = (int) Math.min(offset, messageIds.size() - 1);
        int endIndex = (int) Math.min(startIndex + limit, messageIds.size());

        // 获取消息ID列表的子集
        List<String> subsetMessageIds = messageIds.subList(startIndex, endIndex);

        // 转换为消息列表
        List<Message> messages = new ArrayList<>(subsetMessageIds.size());
        for (String messageId : subsetMessageIds) {
            Message message = messageMap.get(messageId);
            if (message != null) {
                messages.add(message);
            }
        }

        return messages;
    }

    @Override
    public boolean deleteMessage(String messageId) {
        if (messageId == null) {
            return false;
        }

        // 从消息映射中删除消息
        Message message = messageMap.remove(messageId);
        if (message == null) {
            return false;
        }

        // 从主题消息ID列表中删除消息ID
        if (message.headers() != null && message.headers().containsKey("TOPIC")) {
            String topic = message.headers().getString("TOPIC");
            List<String> messageIds = topicMessageIdsMap.get(topic);
            if (messageIds != null) {
                messageIds.remove(messageId);
                // 如果主题消息ID列表为空，则删除该主题
                if (messageIds.isEmpty()) {
                    topicMessageIdsMap.remove(topic);
                }
            }
        }

        // 从队列消息ID列表中删除消息ID
        if (message.headers() != null && message.headers().containsKey("QUEUE")) {
            String queue = message.headers().getString("QUEUE");
            List<String> messageIds = queueMessageIdsMap.get(queue);
            if (messageIds != null) {
                messageIds.remove(messageId);
                // 如果队列消息ID列表为空，则删除该队列
                if (messageIds.isEmpty()) {
                    queueMessageIdsMap.remove(queue);
                }
            }
        }

        // 更新消息数量和存储大小
        messageCount.decrementAndGet();
        // 暂时使用消息ID的长度作为消息大小的估计值
        messageStoreSize.addAndGet(-message.messageId().length());

        return true;
    }

    @Override
    public boolean deleteMessages(List<String> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return false;
        }

        for (String messageId : messageIds) {
            deleteMessage(messageId);
        }

        return true;
    }

    @Override
    public long getMessageStoreSize() {
        return messageStoreSize.get();
    }

    @Override
    public long getMessageCount() {
        return messageCount.get();
    }

    @Override
    public void flush() {
        // 内存存储不需要刷新到磁盘
    }

    @Override
    public void close() {
        // 清空所有数据
        messageMap.clear();
        topicMessageIdsMap.clear();
        queueMessageIdsMap.clear();
        messageCount.set(0);
        messageStoreSize.set(0);
    }
}
