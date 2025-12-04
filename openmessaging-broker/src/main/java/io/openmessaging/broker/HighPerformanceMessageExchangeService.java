package io.openmessaging.broker;

import io.openmessaging.*;
import io.openmessaging.consumer.PushConsumer;
import io.openmessaging.producer.Producer;
import io.openmessaging.producer.TransactionStateCheckListener;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 金融高频交易场景下的高性能消息交换服务
 * 负责管理生产者和消费者的连接、消息路由和事务处理
 */
public class HighPerformanceMessageExchangeService implements ServiceLifecycle {

    private static final int DEFAULT_THREAD_POOL_SIZE = 100;
    private static final long DEFAULT_HEARTBEAT_INTERVAL = 30 * 1000; // 30秒
    private static final long DEFAULT_TRANSACTION_TIMEOUT = 60 * 1000; // 60秒

    private final MessagingAccessPoint messagingAccessPoint;
    private final KeyValue attributes;
    private final ScheduledExecutorService executorService;

    // 生产者注册表
    private final Map<String, Producer> producerRegistry = new ConcurrentHashMap<>();

    // 消费者注册表
    private final Map<String, PushConsumer> consumerRegistry = new ConcurrentHashMap<>();

    // 事务状态注册表
    private final Map<String, TransactionStatus> transactionRegistry = new ConcurrentHashMap<>();

    // 队列-消费者映射表
    private final Map<String, List<PushConsumer>> queueConsumerMap = new ConcurrentHashMap<>();

    public HighPerformanceMessageExchangeService(MessagingAccessPoint messagingAccessPoint) {
        this.messagingAccessPoint = messagingAccessPoint;
        this.attributes = OMS.newKeyValue();
        this.executorService = Executors.newScheduledThreadPool(DEFAULT_THREAD_POOL_SIZE);

        // 启动事务超时检查任务
        startTransactionTimeoutCheck();
    }

    public HighPerformanceMessageExchangeService(MessagingAccessPoint messagingAccessPoint, KeyValue attributes) {
        this.messagingAccessPoint = messagingAccessPoint;
        this.attributes = attributes;
        this.executorService = Executors.newScheduledThreadPool(getThreadPoolSize());

        // 启动事务超时检查任务
        startTransactionTimeoutCheck();
    }

    /**
     * 获取线程池大小
     */
    private int getThreadPoolSize() {
        return attributes.containsKey("THREAD_POOL_SIZE") ? 
                attributes.getInt("THREAD_POOL_SIZE") : DEFAULT_THREAD_POOL_SIZE;
    }

    /**
     * 创建高性能生产者
     */
    public Producer createHighPerformanceProducer() {
        Producer producer = new HighPerformanceProducer(messagingAccessPoint);
        String producerId = generateUniqueId();
        producerRegistry.put(producerId, producer);
        return producer;
    }

    /**
     * 创建支持事务的高性能生产者
     */
    public Producer createHighPerformanceTransactionalProducer(TransactionStateCheckListener listener) {
        Producer producer = new HighPerformanceProducer(messagingAccessPoint, listener);
        String producerId = generateUniqueId();
        producerRegistry.put(producerId, producer);
        return producer;
    }

    /**
     * 创建高性能消费者
     */
    public PushConsumer createHighPerformanceConsumer() {
        PushConsumer consumer = new HighPerformanceConsumer(messagingAccessPoint);
        String consumerId = generateUniqueId();
        consumerRegistry.put(consumerId, consumer);
        return consumer;
    }

    /**
     * 创建带有属性的高性能消费者
     */
    public PushConsumer createHighPerformanceConsumer(KeyValue attributes) {
        PushConsumer consumer = new HighPerformanceConsumer(messagingAccessPoint, attributes);
        String consumerId = generateUniqueId();
        consumerRegistry.put(consumerId, consumer);
        return consumer;
    }

    /**
     * 注册队列-消费者映射关系
     */
    public void registerQueueConsumer(String queueName, PushConsumer consumer) {
        queueConsumerMap.computeIfAbsent(queueName, k -> new ArrayList<>()).add(consumer);
    }

    /**
     * 取消注册队列-消费者映射关系
     */
    public void unregisterQueueConsumer(String queueName, PushConsumer consumer) {
        List<PushConsumer> consumers = queueConsumerMap.get(queueName);
        if (consumers != null) {
            consumers.remove(consumer);
            if (consumers.isEmpty()) {
                queueConsumerMap.remove(queueName);
            }
        }
    }

    /**
     * 开始事务
     */
    public String beginTransaction() {
        String transactionId = generateUniqueId();
        TransactionStatus status = new TransactionStatus(transactionId, TransactionState.PENDING);
        transactionRegistry.put(transactionId, status);
        return transactionId;
    }

    /**
     * 提交事务
     */
    public void commitTransaction(String transactionId) {
        TransactionStatus status = transactionRegistry.get(transactionId);
        if (status != null) {
            status.setState(TransactionState.COMMITTED);
        }
    }

    /**
     * 回滚事务
     */
    public void rollbackTransaction(String transactionId) {
        TransactionStatus status = transactionRegistry.get(transactionId);
        if (status != null) {
            status.setState(TransactionState.ROLLED_BACK);
        }
    }

    /**
     * 获取事务状态
     */
    public TransactionState getTransactionState(String transactionId) {
        TransactionStatus status = transactionRegistry.get(transactionId);
        return status != null ? status.getState() : TransactionState.UNKNOWN;
    }

    /**
     * 启动事务超时检查任务
     */
    private void startTransactionTimeoutCheck() {
        executorService.scheduleWithFixedDelay(() -> {
            long currentTime = System.currentTimeMillis();
            List<String> timeoutTransactions = new ArrayList<>();

            for (Map.Entry<String, TransactionStatus> entry : transactionRegistry.entrySet()) {
                TransactionStatus status = entry.getValue();
                if (status.getState() == TransactionState.PENDING && 
                        currentTime - status.getCreateTime() > DEFAULT_TRANSACTION_TIMEOUT) {
                    // 事务超时，添加到回滚列表
                    timeoutTransactions.add(entry.getKey());
                }
            }

            // 回滚超时的事务
            for (String transactionId : timeoutTransactions) {
                rollbackTransaction(transactionId);
                System.out.println("Transaction timed out and rolled back: " + transactionId);
            }
        }, 0, DEFAULT_HEARTBEAT_INTERVAL, TimeUnit.MILLISECONDS);
    }

    /**
     * 生成唯一ID
     */
    private String generateUniqueId() {
        return UUID.randomUUID().toString();
    }

    @Override
    public ServiceLifeState currentState() {
        // 这里应该实现服务状态的检查逻辑
        return ServiceLifeState.STARTED;
    }

    @Override
    public void startup() {
        // 启动所有注册的生产者和消费者
        for (Producer producer : producerRegistry.values()) {
            producer.startup();
        }

        for (PushConsumer consumer : consumerRegistry.values()) {
            consumer.startup();
        }

        System.out.println("HighPerformanceMessageExchangeService started successfully.");
    }

    @Override
    public void shutdown() {
        // 关闭所有注册的生产者和消费者
        for (Producer producer : producerRegistry.values()) {
            producer.shutdown();
        }

        for (PushConsumer consumer : consumerRegistry.values()) {
            consumer.shutdown();
        }

        // 关闭线程池
        executorService.shutdown();

        System.out.println("HighPerformanceMessageExchangeService stopped successfully.");
    }

    /**
     * 事务状态枚举
     */
    public enum TransactionState {
        PENDING,
        COMMITTED,
        ROLLED_BACK,
        UNKNOWN
    }

    /**
     * 事务状态类
     */
    private static class TransactionStatus {
        private final String transactionId;
        private TransactionState state;
        private final long createTime;

        public TransactionStatus(String transactionId, TransactionState state) {
            this.transactionId = transactionId;
            this.state = state;
            this.createTime = System.currentTimeMillis();
        }

        public String getTransactionId() {
            return transactionId;
        }

        public TransactionState getState() {
            return state;
        }

        public void setState(TransactionState state) {
            this.state = state;
        }

        public long getCreateTime() {
            return createTime;
        }
    }
}
