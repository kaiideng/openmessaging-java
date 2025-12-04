package org.openmessaging.financial.common.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 消息跟踪日志模型
 * 记录交易消息的流转轨迹
 */
public class MessageTraceLog {
    private static final long serialVersionUID = 1L;

    /**
     * 日志唯一标识
     */
    private String logId;

    /**
     * 关联的消息ID
     */
    private String messageId;

    /**
     * 关联的交易ID
     */
    private String transactionId;

    /**
     * 当前节点ID
     */
    private String nodeId;

    /**
     * 节点类型
     */
    private NodeType nodeType;

    /**
     * 处理阶段
     */
    private ProcessingStage stage;

    /**
     * 处理状态
     */
    private ProcessingStatus status;

    /**
     * 处理时间
     */
    private LocalDateTime processTime;

    /**
     * 耗时（毫秒）
     */
    private long duration;

    /**
     * 异常信息（如果有）
     */
    private String errorMessage;

    /**
     * 扩展信息
     */
    private String extraInfo;

    public MessageTraceLog() {
        this.logId = UUID.randomUUID().toString();
        this.processTime = LocalDateTime.now();
    }

    // Getters and Setters
    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public NodeType getNodeType() {
        return nodeType;
    }

    public void setNodeType(NodeType nodeType) {
        this.nodeType = nodeType;
    }

    public ProcessingStage getStage() {
        return stage;
    }

    public void setStage(ProcessingStage stage) {
        this.stage = stage;
    }

    public ProcessingStatus getStatus() {
        return status;
    }

    public void setStatus(ProcessingStatus status) {
        this.status = status;
    }

    public LocalDateTime getProcessTime() {
        return processTime;
    }

    public void setProcessTime(LocalDateTime processTime) {
        this.processTime = processTime;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getExtraInfo() {
        return extraInfo;
    }

    public void setExtraInfo(String extraInfo) {
        this.extraInfo = extraInfo;
    }

    /**
     * 节点类型枚举
     */
    public enum NodeType {
        CLIENT,     // 客户端
        BROKER,     // 消息 broker
        SERVER      // 业务服务器
    }

    /**
     * 处理阶段枚举
     */
    public enum ProcessingStage {
        SEND,       // 发送阶段
        RECEIVE,    // 接收阶段
        VALIDATE,   // 验证阶段
        PROCESS,    // 处理阶段
        STORE,      // 存储阶段
        FORWARD,    // 转发阶段
        RESPONSE    // 响应阶段
    }

    /**
     * 处理状态枚举
     */
    public enum ProcessingStatus {
        SUCCESS,    // 成功
        FAILURE,    // 失败
        PENDING     // 进行中
    }

    @Override
    public String toString() {
        return "MessageTraceLog{" +
                "logId='" + logId + '\'' +
                ", messageId='" + messageId + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", nodeId='" + nodeId + '\'' +
                ", nodeType=" + nodeType +
                ", stage=" + stage +
                ", status=" + status +
                ", processTime=" + processTime +
                ", duration=" + duration +
                '}';
    }
}