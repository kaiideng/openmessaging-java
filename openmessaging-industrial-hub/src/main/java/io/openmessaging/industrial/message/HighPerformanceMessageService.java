package io.openmessaging.industrial.message;

import io.openmessaging.industrial.config.PerformanceConfig;
import io.openmessaging.industrial.encryption.MessageEncryptionService;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 高性能消息传输服务类，用于优化消息的传输性能
 */
public class HighPerformanceMessageService {

    /**
     * 消息加密服务
     */
    private final MessageEncryptionService encryptionService;

    /**
     * 高性能线程池
     */
    private final ExecutorService executorService;

    /**
     * 消息队列缓存
     */
    private final List<SecureMessage> messageQueue = new CopyOnWriteArrayList<>();

    /**
     * 消息处理计数器
     */
    private final AtomicLong messageCounter = new AtomicLong(0);

    /**
     * 消息延迟统计（单位：毫秒）
     */
    private final Map<String, Long> messageDelayStats = new ConcurrentHashMap<>();

    /**
     * 批量处理标志
     */
    private volatile boolean batchProcessing = false;

    /**
     * 构造函数
     * @param encryptionService 消息加密服务
     */
    public HighPerformanceMessageService(MessageEncryptionService encryptionService) {
        this.encryptionService = encryptionService;
        this.executorService = PerformanceConfig.getOptimizedThreadPool();
    }

    /**
     * 高性能发送消息
     * @param message 要发送的原始消息
     * @param securityLevel 消息安全级别
     * @param senderDepartmentId 发送方部门ID
     * @param receiverDepartmentId 接收方部门ID
     * @return 发送的加密消息
     */
    public SecureMessage sendMessageHighPerformance(String message, String securityLevel, 
                                                       String senderDepartmentId, String receiverDepartmentId) {
        // 记录消息发送开始时间
        long startTime = System.currentTimeMillis();

        try {
            // 加密消息（使用优化后的加密服务）
            SecureMessage secureMessage = encryptionService.encryptMessage(message, securityLevel);

            // 设置消息的其他属性
            secureMessage.setSenderDepartmentId(senderDepartmentId);
            secureMessage.setReceiverDepartmentId(receiverDepartmentId);

            // 将消息添加到队列中
            addMessageToQueue(secureMessage);

            // 记录消息发送结束时间和延迟
            long endTime = System.currentTimeMillis();
            long delay = endTime - startTime;
            messageDelayStats.put(secureMessage.getOriginalMessageId(), delay);

            // 打印消息延迟统计信息（实际应用中可以记录到监控系统）
            if (messageCounter.incrementAndGet() % 1000 == 0) {
                printDelayStats();
            }

            return secureMessage;
        } catch (Exception e) {
            // 处理异常
            System.err.println("Failed to send message high performance: " + e.getMessage());
            throw new RuntimeException("Failed to send message high performance", e);
        }
    }

    /**
     * 批量发送消息
     * @param messages 要发送的原始消息列表
     * @param securityLevel 消息安全级别
     * @param senderDepartmentId 发送方部门ID
     * @param receiverDepartmentId 接收方部门ID
     * @return 发送的加密消息列表
     */
    public List<SecureMessage> batchSendMessagesHighPerformance(List<String> messages, 
                                                                    String securityLevel, 
                                                                    String senderDepartmentId, 
                                                                    String receiverDepartmentId) {
        // 记录批量发送开始时间
        long startTime = System.currentTimeMillis();

        try {
            List<SecureMessage> secureMessages = new CopyOnWriteArrayList<>();

            // 批量加密消息
            for (String message : messages) {
                SecureMessage secureMessage = encryptionService.encryptMessage(message, securityLevel);
                secureMessage.setSenderDepartmentId(senderDepartmentId);
                secureMessage.setReceiverDepartmentId(receiverDepartmentId);
                secureMessages.add(secureMessage);
            }

            // 将所有加密消息添加到队列中
            messageQueue.addAll(secureMessages);

            // 触发批量处理
            triggerBatchProcessing();

            // 记录批量发送结束时间和延迟
            long endTime = System.currentTimeMillis();
            long delay = endTime - startTime;
            System.out.println("Batch sent " + messages.size() + " messages in " + delay + " ms");

            return secureMessages;
        } catch (Exception e) {
            // 处理异常
            System.err.println("Failed to batch send messages high performance: " + e.getMessage());
            throw new RuntimeException("Failed to batch send messages high performance", e);
        }
    }

    /**
     * 将消息添加到队列中
     * @param message 要添加的消息
     */
    private void addMessageToQueue(SecureMessage message) {
        // 将消息添加到队列中
        messageQueue.add(message);

        // 如果队列中的消息数量达到批量处理的阈值，则触发批量处理
        if (messageQueue.size() >= PerformanceConfig.getMessageQueueBatchSize()) {
            triggerBatchProcessing();
        }
    }

    /**
     * 触发批量处理
     */
    private void triggerBatchProcessing() {
        // 如果已经在进行批量处理，则直接返回
        if (batchProcessing) {
            return;
        }

        // 设置批量处理标志为true
        batchProcessing = true;

        // 提交批量处理任务到线程池
        executorService.submit(() -> {
            try {
                // 批量处理消息
                processMessagesBatch();
            } catch (Exception e) {
                // 处理异常
                System.err.println("Failed to process messages batch: " + e.getMessage());
            } finally {
                // 设置批量处理标志为false
                batchProcessing = false;
            }
        });
    }

    /**
     * 批量处理消息
     */
    private void processMessagesBatch() {
        // 记录批量处理开始时间
        long startTime = System.currentTimeMillis();

        try {
            // 获取要处理的消息数量
            int batchSize = Math.min(messageQueue.size(), PerformanceConfig.getMessageQueueBatchSize());

            // 获取要处理的消息列表
            List<SecureMessage> messagesToProcess = messageQueue.subList(0, batchSize);

            // 处理消息（实际应用中应该将消息发送到消息队列或其他系统）
            for (SecureMessage message : messagesToProcess) {
                // 这里只是模拟消息处理
                System.out.println("Processing message: " + message.getOriginalMessageId());
            }

            // 移除已经处理的消息
            messageQueue.removeAll(messagesToProcess);

            // 记录批量处理结束时间和延迟
            long endTime = System.currentTimeMillis();
            long delay = endTime - startTime;
            System.out.println("Processed " + batchSize + " messages in " + delay + " ms");
        } catch (Exception e) {
            // 处理异常
            System.err.println("Failed to process messages batch: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 打印消息延迟统计信息
     */
    private void printDelayStats() {
        if (messageDelayStats.isEmpty()) {
            return;
        }

        // 计算平均延迟、最大延迟和最小延迟
        long totalDelay = 0;
        long maxDelay = 0;
        long minDelay = Long.MAX_VALUE;

        for (long delay : messageDelayStats.values()) {
            totalDelay += delay;
            if (delay > maxDelay) {
                maxDelay = delay;
            }
            if (delay < minDelay) {
                minDelay = delay;
            }
        }

        double averageDelay = (double) totalDelay / messageDelayStats.size();

        // 打印统计信息
        System.out.println("Message delay stats (ms):");
        System.out.println("  Average delay: " + String.format("%.2f", averageDelay));
        System.out.println("  Max delay: " + maxDelay);
        System.out.println("  Min delay: " + minDelay);
        System.out.println("  Total messages: " + messageDelayStats.size());

        // 清空统计信息（实际应用中可以保留更长时间的统计信息）
        messageDelayStats.clear();
    }

    /**
     * 获取消息计数器的值
     * @return 消息计数器的值
     */
    public long getMessageCounter() {
        return messageCounter.get();
    }

    /**
     * 关闭服务
     */
    public void shutdown() {
        // 关闭线程池
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60L, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
