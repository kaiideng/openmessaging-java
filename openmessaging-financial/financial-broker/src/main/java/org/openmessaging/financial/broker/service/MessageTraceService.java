package org.openmessaging.financial.broker.service;

import org.openmessaging.financial.common.model.MessageTraceLog;
import org.openmessaging.financial.common.model.TransactionMessage;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 消息跟踪服务类
 * 实现消息流转轨迹的记录和查询功能
 */
@Service
public class MessageTraceService {

    private static final String TRACE_LOG_KEY_PREFIX = "trace:";

    @Resource
    private RedisTemplate<String, MessageTraceLog> redisTemplate;

    /**
     * 记录消息跟踪日志
     * @param message 交易消息
     * @param nodeType 节点类型
     * @param stage 处理阶段
     * @param status 处理状态
     * @param duration 耗时（毫秒）
     */
    public void recordTraceLog(TransactionMessage message, 
                              MessageTraceLog.NodeType nodeType, 
                              MessageTraceLog.ProcessingStage stage, 
                              MessageTraceLog.ProcessingStatus status, 
                              long duration) {
        MessageTraceLog traceLog = new MessageTraceLog();
        traceLog.setMessageId(message.getMessageId());
        traceLog.setTransactionId(message.getTransactionId());
        traceLog.setNodeId("broker-node-001"); // 实际应该从配置获取
        traceLog.setNodeType(nodeType);
        traceLog.setStage(stage);
        traceLog.setStatus(status);
        traceLog.setDuration(duration);
        traceLog.setProcessTime(LocalDateTime.now());

        String redisKey = TRACE_LOG_KEY_PREFIX + message.getMessageId();
        redisTemplate.opsForList().leftPush(redisKey, traceLog);

        // 设置过期时间（24小时）
        redisTemplate.expire(redisKey, 24, java.util.concurrent.TimeUnit.HOURS);
    }

    /**
     * 记录带异常信息的跟踪日志
     * @param message 交易消息
     * @param nodeType 节点类型
     * @param stage 处理阶段
     * @param status 处理状态
     * @param duration 耗时（毫秒）
     * @param errorMessage 错误信息
     */
    public void recordTraceLogWithError(TransactionMessage message, 
                                       MessageTraceLog.NodeType nodeType, 
                                       MessageTraceLog.ProcessingStage stage, 
                                       MessageTraceLog.ProcessingStatus status, 
                                       long duration, 
                                       String errorMessage) {
        MessageTraceLog traceLog = new MessageTraceLog();
        traceLog.setMessageId(message.getMessageId());
        traceLog.setTransactionId(message.getTransactionId());
        traceLog.setNodeId("broker-node-001");
        traceLog.setNodeType(nodeType);
        traceLog.setStage(stage);
        traceLog.setStatus(status);
        traceLog.setDuration(duration);
        traceLog.setErrorMessage(errorMessage);
        traceLog.setProcessTime(LocalDateTime.now());

        String redisKey = TRACE_LOG_KEY_PREFIX + message.getMessageId();
        redisTemplate.opsForList().leftPush(redisKey, traceLog);
        redisTemplate.expire(redisKey, 24, java.util.concurrent.TimeUnit.HOURS);
    }

    /**
     * 根据消息ID查询跟踪日志
     * @param messageId 消息ID
     * @return 跟踪日志列表
     */
    public List<MessageTraceLog> getTraceLogsByMessageId(String messageId) {
        String redisKey = TRACE_LOG_KEY_PREFIX + messageId;
        List<MessageTraceLog> logs = redisTemplate.opsForList().range(redisKey, 0, -1);
        return logs != null ? logs.stream()
                .sorted((log1, log2) -> log2.getProcessTime().compareTo(log1.getProcessTime()))
                .collect(Collectors.toList()) : null;
    }

    /**
     * 根据交易ID查询跟踪日志
     * @param transactionId 交易ID
     * @return 跟踪日志列表
     */
    public List<MessageTraceLog> getTraceLogsByTransactionId(String transactionId) {
        // 这里需要根据交易ID查询所有相关的消息ID，然后查询对应的跟踪日志
        // 实际实现中可能需要建立交易ID到消息ID的映射关系
        return null;
    }
}