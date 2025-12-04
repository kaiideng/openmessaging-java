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

package io.openmessaging.broker.service.impl;

import io.openmessaging.broker.service.MessageService;
import io.openmessaging.broker.config.BrokerConfig;
import io.openmessaging.broker.model.MessageStoreEntry;
import io.openmessaging.broker.model.ConsumerOffset;
import io.openmessaging.broker.model.MessageResendProgress;
import io.openmessaging.message.Message;
import io.openmessaging.consumer.MessageReceipt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 消息服务实现类，使用内存存储和定期持久化
 */
public class MessageServiceImpl implements MessageService {

    private static final Logger logger = LoggerFactory.getLogger(MessageServiceImpl.class);
    private final BrokerConfig config;

    // 主题到消息列表的映射
    private final ConcurrentMap<String, List<MessageStoreEntry>> topicMessages = new ConcurrentHashMap<>();
    // 主题到偏移量的映射
    private final ConcurrentMap<String, AtomicLong> topicOffsets = new ConcurrentHashMap<>();
    // 消费者订阅关系
    private final ConcurrentMap<String, Set<String>> consumerSubscriptions = new ConcurrentHashMap<>();
    // 消费者偏移量
    private final ConcurrentMap<String, ConcurrentMap<String, AtomicLong>> consumerOffsets = new ConcurrentHashMap<>();
    // Message resend tasks
    private final ConcurrentMap<String, MessageResendProgress> resendTasks = new ConcurrentHashMap<>();

    // 统计信息
    private final AtomicLong totalMessages = new AtomicLong(0);
    private final AtomicLong totalMessagesSent = new AtomicLong(0);
    private final AtomicLong totalMessagesReceived = new AtomicLong(0);

    // 定期持久化任务
    private ScheduledExecutorService scheduler;

    /**
     * 构造函数
     */
    public MessageServiceImpl(BrokerConfig config) {
        this.config = config;
    }

    @Override
    public void start() {
        // 初始化定期持久化任务
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::persistMessages, config.getMessageStoreFlushInterval(),
                config.getMessageStoreFlushInterval(), TimeUnit.MILLISECONDS);
        logger.info("Message service started");
    }

    @Override
    public void stop() {
        if (scheduler != null) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
        // 最后一次持久化
        persistMessages();
        logger.info("Message service stopped");
    }

    @Override
    public MessageStoreEntry storeMessage(Message message) {
        String topic = message.header().getDestination();
        if (topic == null || topic.isEmpty()) {
            throw new IllegalArgumentException("Message must have a topic");
        }

        // 获取或创建主题的消息列表和偏移量
        List<MessageStoreEntry> messages = topicMessages.computeIfAbsent(topic, k -> Collections.synchronizedList(new ArrayList<>()));
        AtomicLong offset = topicOffsets.computeIfAbsent(topic, k -> new AtomicLong(0));

        // 创建消息存储条目
        long currentOffset = offset.incrementAndGet();
        MessageStoreEntry entry = new MessageStoreEntry();
        entry.setTopic(topic);
        entry.setOffset(currentOffset);
        entry.setMessage(message);
        entry.setStoreTime(System.currentTimeMillis());

        // 存储消息
        messages.add(entry);
        totalMessages.incrementAndGet();
        totalMessagesReceived.incrementAndGet();

        // 检查消息存储大小，超过限制时删除旧消息
        trimOldMessages(topic);

        return entry;
    }

    @Override
    public List<MessageStoreEntry> getMessagesByTopic(String topic, long offset, int maxSize) {
        List<MessageStoreEntry> messages = topicMessages.get(topic);
        if (messages == null || messages.isEmpty()) {
            return Collections.emptyList();
        }

        // 查找起始索引
        int startIndex = findMessageIndex(messages, offset);
        if (startIndex == -1) {
            return Collections.emptyList();
        }

        // 获取消息列表
        int endIndex = Math.min(startIndex + maxSize, messages.size());
        List<MessageStoreEntry> result = messages.subList(startIndex, endIndex);
        totalMessagesSent.addAndGet(result.size());

        return result;
    }

    @Override
    public void acknowledgeMessage(String consumerId, String topic, MessageReceipt receipt) {
        // 更新消费者偏移量
        ConcurrentMap<String, AtomicLong> offsets = consumerOffsets.computeIfAbsent(consumerId, k -> new ConcurrentHashMap<>());
        AtomicLong currentOffset = offsets.computeIfAbsent(topic, k -> new AtomicLong(0));

        // 解析收据获取偏移量
        long messageOffset = parseOffsetFromReceipt(receipt);
        if (messageOffset > currentOffset.get()) {
            currentOffset.set(messageOffset);
        }
    }

    @Override
    public ConsumerOffset getConsumerOffset(String consumerId, String topic) {
        ConcurrentMap<String, AtomicLong> offsets = consumerOffsets.get(consumerId);
        if (offsets == null) {
            return new ConsumerOffset(consumerId, topic, 0);
        }

        AtomicLong offset = offsets.get(topic);
        if (offset == null) {
            return new ConsumerOffset(consumerId, topic, 0);
        }

        return new ConsumerOffset(consumerId, topic, offset.get());
    }

    @Override
    public void subscribeTopic(String consumerId, String topic) {
        Set<String> topics = consumerSubscriptions.computeIfAbsent(consumerId, k -> ConcurrentHashMap.newKeySet());
        topics.add(topic);
        logger.info("Consumer {} subscribed to topic {}", consumerId, topic);
    }

    @Override
    public void unsubscribeTopic(String consumerId, String topic) {
        Set<String> topics = consumerSubscriptions.get(consumerId);
        if (topics != null) {
            topics.remove(topic);
            logger.info("Consumer {} unsubscribed from topic {}", consumerId, topic);
        }
    }

    @Override
    public List<String> getAllTopics() {
        return new ArrayList<>(topicMessages.keySet());
    }

    @Override
    public List<MessageResendProgress> getMessageResendProgress(String topic) {
        List<MessageResendProgress> progressList = new ArrayList<>();

        // Get all consumers subscribed to this topic
        consumerSubscriptions.forEach((consumerId, topics) -> {
            if (topics.contains(topic)) {
                MessageResendProgress progress = resendTasks.get(consumerId + ":" + topic);
                if (progress == null) {
                    // Create default progress information
                    progress = new MessageResendProgress();
                    progress.setConsumerId(consumerId);
                    progress.setTopic(topic);
                    progress.setStatus("IDLE");
                    progress.setCurrentOffset(getConsumerOffset(consumerId, topic).getOffset());
                    progress.setTotalOffset(topicOffsets.getOrDefault(topic, new AtomicLong(0)).get());
                }
                progressList.add(progress);
            }
        });

        return progressList;
    }

    @Override
    public boolean resendMessagesManually(String consumerId, String topic, long startOffset, long endOffset) {
        // Check if consumer is subscribed to this topic
        Set<String> topics = consumerSubscriptions.get(consumerId);
        if (topics == null || !topics.contains(topic)) {
            logger.warn("Consumer {} not subscribed to topic {}", consumerId, topic);
            return false;
        }

        // Create resend task
        String taskId = consumerId + ":" + topic;
        MessageResendProgress progress = new MessageResendProgress();
        progress.setConsumerId(consumerId);
        progress.setTopic(topic);
        progress.setStatus("RUNNING");
        progress.setStartOffset(startOffset);
        progress.setEndOffset(endOffset);
        progress.setCurrentOffset(startOffset);
        progress.setTotalOffset(endOffset);

        resendTasks.put(taskId, progress);

        // Execute resend task asynchronously
        CompletableFuture.runAsync(() -> {
            try {
                performMessageResend(consumerId, topic, startOffset, endOffset, progress);
            } catch (Exception e) {
                logger.error("Failed to resend messages for consumer {} and topic {}", consumerId, topic, e);
                progress.setStatus("FAILED");
            }
        });

        return true;
    }

    @Override
    public List<MessageStoreEntry> getDisconnectedMessages(String consumerId, String topic, long startTime, long endTime) {
        List<MessageStoreEntry> messages = topicMessages.get(topic);
        if (messages == null || messages.isEmpty()) {
            return Collections.emptyList();
        }

        // 获取消费者的当前偏移量
        long consumerOffset = getConsumerOffset(consumerId, topic).getOffset();

        // 过滤出在时间范围内且偏移量大于消费者当前偏移量的消息
        return messages.stream()
                .filter(entry -> entry.getOffset() > consumerOffset)
                .filter(entry -> entry.getStoreTime() >= startTime && entry.getStoreTime() <= endTime)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getMessageStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMessages", totalMessages.get());
        stats.put("totalMessagesSent", totalMessagesSent.get());
        stats.put("totalMessagesReceived", totalMessagesReceived.get());
        stats.put("totalTopics", topicMessages.size());
        stats.put("totalConsumers", consumerSubscriptions.size());
        stats.put("activeResendTasks", resendTasks.size());
        return stats;
    }

    /**
     * Perform message resend
     */
    private void performMessageResend(String consumerId, String topic, long startOffset, long endOffset, MessageResendProgress progress) {
        List<MessageStoreEntry> messages = topicMessages.get(topic);
        if (messages == null || messages.isEmpty()) {
            progress.setStatus("COMPLETED");
            return;
        }

        // Find start index
        int startIndex = findMessageIndex(messages, startOffset);
        if (startIndex == -1) {
            progress.setStatus("COMPLETED");
            return;
        }

        // Resend messages
        for (int i = startIndex; i < messages.size(); i++) {
            MessageStoreEntry entry = messages.get(i);
            if (entry.getOffset() > endOffset) {
                break;
            }

            // Here should send message to consumer, currently just simulate
            try {
                Thread.sleep(1); // Simulate network delay
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            // Update progress
            progress.setCurrentOffset(entry.getOffset());
        }

        progress.setStatus("COMPLETED");
        logger.info("Message resend completed for consumer {} and topic {}", consumerId, topic);
    }

    /**
     * 查找消息在列表中的索引
     */
    private int findMessageIndex(List<MessageStoreEntry> messages, long offset) {
        // 使用二分查找提高性能
        int low = 0;
        int high = messages.size() - 1;

        while (low <= high) {
            int mid = (low + high) / 2;
            MessageStoreEntry entry = messages.get(mid);

            if (entry.getOffset() == offset) {
                return mid;
            } else if (entry.getOffset() < offset) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        // 如果找不到精确匹配，返回第一个大于offset的位置
        return low;
    }

    /**
     * 修剪旧消息，防止存储过大
     */
    private void trimOldMessages(String topic) {
        List<MessageStoreEntry> messages = topicMessages.get(topic);
        if (messages == null) {
            return;
        }

        // 计算消息大小（近似）
        long estimatedSize = messages.size() * 1024; // 假设每条消息平均1KB
        if (estimatedSize <= config.getMessageStoreMaxSize()) {
            return;
        }

        // 删除旧消息，保留最新的一半
        int removeCount = messages.size() / 2;
        synchronized (messages) {
            messages.subList(0, removeCount).clear();
        }
        logger.info("Trimmed {} old messages from topic {}", removeCount, topic);
    }

    /**
     * 从收据中解析偏移量
     */
    private long parseOffsetFromReceipt(MessageReceipt receipt) {
        // 假设收据格式为 "topic:offset"
        try {
            String[] parts = receipt.toString().split(":");
            if (parts.length == 2) {
                return Long.parseLong(parts[1]);
            }
        } catch (Exception e) {
            logger.warn("Failed to parse offset from receipt {}", receipt, e);
        }
        return 0;
    }

    /**
     * 持久化消息到文件
     */
    private void persistMessages() {
        // 这里只是模拟持久化，实际应该写入到文件或数据库
        logger.debug("Persisting messages to storage...");
        // TODO: 实现真正的持久化逻辑
    }
}
