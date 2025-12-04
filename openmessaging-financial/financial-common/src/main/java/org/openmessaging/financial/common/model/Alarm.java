package org.openmessaging.financial.common.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 异常告警模型
 * 定义系统异常和告警信息
 */
public class Alarm {
    private static final long serialVersionUID = 1L;

    /**
     * 告警唯一标识
     */
    private String alarmId;

    /**
     * 关联的消息ID
     */
    private String messageId;

    /**
     * 关联的交易ID
     */
    private String transactionId;

    /**
     * 告警级别
     */
    private AlarmLevel level;

    /**
     * 告警类型
     */
    private AlarmType type;

    /**
     * 告警标题
     */
    private String title;

    /**
     * 告警内容
     */
    private String content;

    /**
     * 发生时间
     */
    private LocalDateTime occurTime;

    /**
     * 处理状态
     */
    private AlarmStatus status;

    /**
     * 处理人
     */
    private String handler;

    /**
     * 处理时间
     */
    private LocalDateTime handleTime;

    /**
     * 处理备注
     */
    private String handleRemark;

    public Alarm() {
        this.alarmId = UUID.randomUUID().toString();
        this.occurTime = LocalDateTime.now();
        this.status = AlarmStatus.UNHANDLED;
    }

    // Getters and Setters
    public String getAlarmId() {
        return alarmId;
    }

    public void setAlarmId(String alarmId) {
        this.alarmId = alarmId;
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

    public AlarmLevel getLevel() {
        return level;
    }

    public void setLevel(AlarmLevel level) {
        this.level = level;
    }

    public AlarmType getType() {
        return type;
    }

    public void setType(AlarmType type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getOccurTime() {
        return occurTime;
    }

    public void setOccurTime(LocalDateTime occurTime) {
        this.occurTime = occurTime;
    }

    public AlarmStatus getStatus() {
        return status;
    }

    public void setStatus(AlarmStatus status) {
        this.status = status;
    }

    public String getHandler() {
        return handler;
    }

    public void setHandler(String handler) {
        this.handler = handler;
    }

    public LocalDateTime getHandleTime() {
        return handleTime;
    }

    public void setHandleTime(LocalDateTime handleTime) {
        this.handleTime = handleTime;
    }

    public String getHandleRemark() {
        return handleRemark;
    }

    public void setHandleRemark(String handleRemark) {
        this.handleRemark = handleRemark;
    }

    /**
     * 告警级别枚举
     */
    public enum AlarmLevel {
        INFO,       // 信息
        WARNING,    // 警告
        ERROR,      // 错误
        CRITICAL    // 严重
    }

    /**
     * 告警类型枚举
     */
    public enum AlarmType {
        MESSAGE_DUPLICATE,      // 消息重复
        MESSAGE_TAMPERED,       // 消息篡改
        MESSAGE_TIMEOUT,        // 消息超时
        TRANSACTION_FAILED,     // 交易失败
        CONNECTION_EXCEPTION,   // 连接异常
        SYSTEM_EXCEPTION        // 系统异常
    }

    /**
     * 告警状态枚举
     */
    public enum AlarmStatus {
        UNHANDLED,      // 未处理
        PROCESSING,     // 处理中
        RESOLVED,       // 已解决
        DISMISSED       // 已忽略
    }

    @Override
    public String toString() {
        return "Alarm{" +
                "alarmId='" + alarmId + '\'' +
                ", messageId='" + messageId + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", level=" + level +
                ", type=" + type +
                ", title='" + title + '\'' +
                ", occurTime=" + occurTime +
                ", status=" + status +
                '}';
    }
}