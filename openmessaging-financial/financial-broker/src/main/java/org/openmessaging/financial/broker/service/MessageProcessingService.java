package org.openmessaging.financial.broker.service;

import org.openmessaging.financial.common.model.MessageTraceLog;
import org.openmessaging.financial.common.model.TransactionMessage;
import org.openmessaging.financial.common.util.MessageSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 消息处理服务类
 * 实现消息的原子性投递和事务一致性校验
 */
@Service
public class MessageProcessingService {

    // 消息状态存储
    private final ConcurrentHashMap<String, TransactionMessage> messageStore = new ConcurrentHashMap<>();
    
    // 统计信息
    private final AtomicLong totalMessages = new AtomicLong(0);
    private final AtomicLong successfulMessages = new AtomicLong(0);
    private final AtomicLong failedMessages = new AtomicLong(0);
    private final AtomicLong averageLatency = new AtomicLong(0);

    @Resource
    private MessageValidationService messageValidationService;

    @Resource
    private MessageTraceService messageTraceService;

    @Resource
    private AlarmService alarmService;

    /**
     * 处理接收到的交易消息
     * @param messageBytes 消息字节数组
     * @return 处理结果
     */
    public boolean processMessage(byte[] messageBytes) {
        long startTime = System.currentTimeMillis();
        TransactionMessage message = null;
        boolean success = false;

        try {
            // 反序列化消息
            message = MessageSerializer.deserialize(messageBytes);
            message.setReceiveTime(LocalDateTime.now());
            totalMessages.incrementAndGet();

            // 记录接收跟踪日志
            messageTraceService.recordTraceLog(message, 
                MessageTraceLog.NodeType.BROKER, 
                MessageTraceLog.ProcessingStage.RECEIVE, 
                MessageTraceLog.ProcessingStatus.SUCCESS, 
                System.currentTimeMillis() - startTime);

            // 验证消息
            if (!messageValidationService.validateMessage(message)) {
                message.setStatus(TransactionMessage.MessageStatus.FAILED);
                messageTraceService.recordTraceLogWithError(message, 
                    MessageTraceLog.NodeType.BROKER, 
                    MessageTraceLog.ProcessingStage.VALIDATE, 
                    MessageTraceLog.ProcessingStatus.FAILURE, 
                    System.currentTimeMillis() - startTime, 
                    "消息验证失败");
                failedMessages.incrementAndGet();
                return false;
            }

            // 记录验证跟踪日志
            messageTraceService.recordTraceLog(message, 
                MessageTraceLog.NodeType.BROKER, 
                MessageTraceLog.ProcessingStage.VALIDATE, 
                MessageTraceLog.ProcessingStatus.SUCCESS, 
                System.currentTimeMillis() - startTime);

            // 执行原子性投递和事务处理
            success = executeAtomicDelivery(message);

            if (success) {
                message.setStatus(TransactionMessage.MessageStatus.PROCESSED);
                successfulMessages.incrementAndGet();
                messageTraceService.recordTraceLog(message, 
                    MessageTraceLog.NodeType.BROKER, 
                    MessageTraceLog.ProcessingStage.PROCESS, 
                    MessageTraceLog.ProcessingStatus.SUCCESS, 
                    System.currentTimeMillis() - startTime);
            } else {
                message.setStatus(TransactionMessage.MessageStatus.FAILED);
                failedMessages.incrementAndGet();
                messageTraceService.recordTraceLogWithError(message, 
                    MessageTraceLog.NodeType.BROKER, 
                    MessageTraceLog.ProcessingStage.PROCESS, 
                    MessageTraceLog.ProcessingStatus.FAILURE, 
                    System.currentTimeMillis() - startTime, 
                    "消息处理失败");
            }

            // 更新平均延迟
            long latency = System.currentTimeMillis() - startTime;
            updateAverageLatency(latency);

            return success;

        } catch (IOException e) {
            failedMessages.incrementAndGet();
            if (message != null) {
                message.setStatus(TransactionMessage.MessageStatus.FAILED);
                messageTraceService.recordTraceLogWithError(message, 
                    MessageTraceLog.NodeType.BROKER, 
                    MessageTraceLog.ProcessingStage.RECEIVE, 
                    MessageTraceLog.ProcessingStatus.FAILURE, 
                    System.currentTimeMillis() - startTime, 
                    "消息反序列化失败: " + e.getMessage());
            }
            return false;
        } catch (Exception e) {
            failedMessages.incrementAndGet();
            if (message != null) {
                message.setStatus(TransactionMessage.MessageStatus.FAILED);
                messageTraceService.recordTraceLogWithError(message, 
                    MessageTraceLog.NodeType.BROKER, 
                    MessageTraceLog.ProcessingStage.PROCESS, 
                    MessageTraceLog.ProcessingStatus.FAILURE, 
                    System.currentTimeMillis() - startTime, 
                    "消息处理异常: " + e.getMessage());
            }
            return false;
        } finally {
            if (message != null) {
                // 存储消息状态
                messageStore.put(message.getMessageId(), message);
            }
        }
    }

    /**
     * 执行原子性投递
     * @param message 交易消息
     * @return true if delivery successful, false otherwise
     */
    private boolean executeAtomicDelivery(TransactionMessage message) {
        // 这里实现原子性投递逻辑
        // 包括：消息存储、事务协调、状态同步等
        try {
            // 1. 存储消息到本地存储
            storeMessageLocally(message);

            // 2. 执行事务协调（与业务系统交互）
            boolean transactionSuccess = coordinateTransaction(message);

            if (transactionSuccess) {
                // 3. 标记消息为已处理
                markMessageAsProcessed(message);
                return true;
            } else {
                // 4. 事务失败，回滚
                rollbackMessage(message);
                return false;
            }
        } catch (Exception e) {
            // 发生异常，回滚
            rollbackMessage(message);
            return false;
        }
    }

    /**
     * 本地存储消息
     * @param message 交易消息
     */
    private void storeMessageLocally(TransactionMessage message) {
        // 实际实现中可以存储到数据库或分布式存储
        messageStore.put(message.getMessageId(), message);
    }

    /**
     * 协调事务
     * @param message 交易消息
     * @return true if transaction successful, false otherwise
     */
    private boolean coordinateTransaction(TransactionMessage message) {
        // 与业务系统进行事务协调
        // 这里简化处理，返回成功
        return true;
    }

    /**
     * 标记消息为已处理
     * @param message 交易消息
     */
    private void markMessageAsProcessed(TransactionMessage message) {
        message.setStatus(TransactionMessage.MessageStatus.PROCESSED);
    }

    /**
     * 回滚消息
     * @param message 交易消息
     */
    public void rollbackMessage(TransactionMessage message) {
        message.setStatus(TransactionMessage.MessageStatus.ROLLBACKED);
        messageStore.put(message.getMessageId(), message);
        
        // 记录回滚跟踪日志
        messageTraceService.recordTraceLog(message, 
            MessageTraceLog.NodeType.BROKER, 
            MessageTraceLog.ProcessingStage.PROCESS, 
            MessageTraceLog.ProcessingStatus.FAILURE, 
            0, 
            "消息已回滚");
    }

    /**
     * 手动触发消息回滚
     * @param messageId 消息ID
     * @return true if rollback successful, false otherwise
     */
    public boolean manualRollbackMessage(String messageId) {
        TransactionMessage message = messageStore.get(messageId);
        if (message == null) {
            return false;
        }

        // 只有已处理的消息可以回滚
        if (message.getStatus() == TransactionMessage.MessageStatus.PROCESSED) {
            rollbackMessage(message);
            return true;
        }

        return false;
    }

    /**
     * 根据消息ID查询消息
     * @param messageId 消息ID
     * @return 交易消息
     */
    public TransactionMessage getMessageById(String messageId) {
        return messageStore.get(messageId);
    }

    /**
     * 更新平均延迟
     * @param newLatency 新的延迟值
     */
    private void updateAverageLatency(long newLatency) {
        long currentAvg = averageLatency.get();
        long total = totalMessages.get();
        if (total == 0) {
            averageLatency.set(newLatency);
        } else {
            long newAvg = (currentAvg * (total - 1) + newLatency) / total;
            averageLatency.set(newAvg);
        }
    }

    // 获取统计信息的方法
    public long getTotalMessages() {
        return totalMessages.get();
    }

    public long getSuccessfulMessages() {
        return successfulMessages.get();
    }

    public long getFailedMessages() {
        return failedMessages.get();
    }

    public long getAverageLatency() {
        return averageLatency.get();
    }
}