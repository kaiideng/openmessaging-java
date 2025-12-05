package io.openmessaging.hub.core.model;

import io.openmessaging.hub.core.security.SecurityLevel;

import java.util.Date;

/**
 * 消息流转轨迹类
 * 用于记录消息的流转过程
 */
public class MessageTrace {
    
    private String id; // 轨迹ID
    private String messageId; // 消息ID
    private String sourceUserId; // 发送用户ID
    private String sourceUsername; // 发送用户名
    private String sourceDepartmentId; // 发送部门ID
    private String sourceDepartmentName; // 发送部门名称
    private String targetUserId; // 接收用户ID
    private String targetUsername; // 接收用户名
    private String targetDepartmentId; // 接收部门ID
    private String targetDepartmentName; // 接收部门名称
    private String action; // 操作类型（SEND/RECEIVE/FORWARD）
    private SecurityLevel securityLevel; // 消息密级
    private String destination; // 目标地址
    private Date timestamp; // 时间戳
    private String clientIp; // 客户端IP
    private String status; // 状态（SUCCESS/FAILED/PENDING）
    private String errorMessage; // 错误信息
    
    // 构造函数
    public MessageTrace() {
    }
    
    public MessageTrace(String messageId, String sourceUserId, String sourceUsername, String sourceDepartmentId, String sourceDepartmentName, String targetUserId, String targetUsername, String targetDepartmentId, String targetDepartmentName, String action, SecurityLevel securityLevel, String destination, Date timestamp, String clientIp, String status, String errorMessage) {
        this.messageId = messageId;
        this.sourceUserId = sourceUserId;
        this.sourceUsername = sourceUsername;
        this.sourceDepartmentId = sourceDepartmentId;
        this.sourceDepartmentName = sourceDepartmentName;
        this.targetUserId = targetUserId;
        this.targetUsername = targetUsername;
        this.targetDepartmentId = targetDepartmentId;
        this.targetDepartmentName = targetDepartmentName;
        this.action = action;
        this.securityLevel = securityLevel;
        this.destination = destination;
        this.timestamp = timestamp;
        this.clientIp = clientIp;
        this.status = status;
        this.errorMessage = errorMessage;
    }
    
    // Getter和Setter方法
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getMessageId() {
        return messageId;
    }
    
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
    
    public String getSourceUserId() {
        return sourceUserId;
    }
    
    public void setSourceUserId(String sourceUserId) {
        this.sourceUserId = sourceUserId;
    }
    
    public String getSourceUsername() {
        return sourceUsername;
    }
    
    public void setSourceUsername(String sourceUsername) {
        this.sourceUsername = sourceUsername;
    }
    
    public String getSourceDepartmentId() {
        return sourceDepartmentId;
    }
    
    public void setSourceDepartmentId(String sourceDepartmentId) {
        this.sourceDepartmentId = sourceDepartmentId;
    }
    
    public String getSourceDepartmentName() {
        return sourceDepartmentName;
    }
    
    public void setSourceDepartmentName(String sourceDepartmentName) {
        this.sourceDepartmentName = sourceDepartmentName;
    }
    
    public String getTargetUserId() {
        return targetUserId;
    }
    
    public void setTargetUserId(String targetUserId) {
        this.targetUserId = targetUserId;
    }
    
    public String getTargetUsername() {
        return targetUsername;
    }
    
    public void setTargetUsername(String targetUsername) {
        this.targetUsername = targetUsername;
    }
    
    public String getTargetDepartmentId() {
        return targetDepartmentId;
    }
    
    public void setTargetDepartmentId(String targetDepartmentId) {
        this.targetDepartmentId = targetDepartmentId;
    }
    
    public String getTargetDepartmentName() {
        return targetDepartmentName;
    }
    
    public void setTargetDepartmentName(String targetDepartmentName) {
        this.targetDepartmentName = targetDepartmentName;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public SecurityLevel getSecurityLevel() {
        return securityLevel;
    }
    
    public void setSecurityLevel(SecurityLevel securityLevel) {
        this.securityLevel = securityLevel;
    }
    
    public String getDestination() {
        return destination;
    }
    
    public void setDestination(String destination) {
        this.destination = destination;
    }
    
    public Date getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getClientIp() {
        return clientIp;
    }
    
    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    @Override
    public String toString() {
        return "MessageTrace{" +
                "id='" + id + '\'' +
                ", messageId='" + messageId + '\'' +
                ", sourceUserId='" + sourceUserId + '\'' +
                ", sourceUsername='" + sourceUsername + '\'' +
                ", sourceDepartmentId='" + sourceDepartmentId + '\'' +
                ", sourceDepartmentName='" + sourceDepartmentName + '\'' +
                ", targetUserId='" + targetUserId + '\'' +
                ", targetUsername='" + targetUsername + '\'' +
                ", targetDepartmentId='" + targetDepartmentId + '\'' +
                ", targetDepartmentName='" + targetDepartmentName + '\'' +
                ", action='" + action + '\'' +
                ", securityLevel=" + securityLevel +
                ", destination='" + destination + '\'' +
                ", timestamp=" + timestamp +
                ", clientIp='" + clientIp + '\'' +
                ", status='" + status + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}