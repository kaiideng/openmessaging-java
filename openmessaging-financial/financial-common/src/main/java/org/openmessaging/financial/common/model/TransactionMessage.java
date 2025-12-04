package org.openmessaging.financial.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 金融交易消息模型
 * 定义交易消息的基本结构和属性
 */
public class TransactionMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 消息唯一标识
     */
    private String messageId;

    /**
     * 交易ID
     */
    private String transactionId;

    /**
     * 交易类型
     */
    private String transactionType;

    /**
     * 发送方ID
     */
    private String senderId;

    /**
     * 接收方ID
     */
    private String receiverId;

    /**
     * 交易金额
     */
    private double amount;

    /**
     * 货币类型
     */
    private String currency;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 消息状态
     */
    private MessageStatus status;

    /**
     * 发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 接收时间
     */
    private LocalDateTime receiveTime;

    /**
     * 消息签名
     */
    private String signature;

    /**
     * 时间戳
     */
    private long timestamp;

    /**
     * 防重放随机数
     */
    private String nonce;

    public TransactionMessage() {
        this.messageId = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
        this.nonce = UUID.randomUUID().toString().replace("-", "");
        this.status = MessageStatus.PENDING;
    }

    // Getters and Setters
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

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    public LocalDateTime getSendTime() {
        return sendTime;
    }

    public void setSendTime(LocalDateTime sendTime) {
        this.sendTime = sendTime;
    }

    public LocalDateTime getReceiveTime() {
        return receiveTime;
    }

    public void setReceiveTime(LocalDateTime receiveTime) {
        this.receiveTime = receiveTime;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    /**
     * 消息状态枚举
     */
    public enum MessageStatus {
        PENDING,    // 待处理
        SENT,       // 已发送
        RECEIVED,   // 已接收
        PROCESSED,  // 已处理
        FAILED,     // 处理失败
        ROLLBACKED  // 已回滚
    }

    @Override
    public String toString() {
        return "TransactionMessage{" +
                "messageId='" + messageId + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", transactionType='" + transactionType + '\'' +
                ", senderId='" + senderId + '\'' +
                ", receiverId='" + receiverId + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", status=" + status +
                ", timestamp=" + timestamp +
                '}';
    }
}