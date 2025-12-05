package io.openmessaging.hub.core.model;

import io.openmessaging.hub.core.security.SecurityLevel;

import java.util.Date;

/**
 * 审计日志类
 * 用于记录系统操作日志
 */
public class AuditLog {
    
    private String id;
    private String userId; // 操作用户ID
    private String username; // 操作用户名
    private String departmentId; // 操作部门ID
    private String departmentName; // 操作部门名称
    private String action; // 操作类型（如SEND_MESSAGE、RECEIVE_MESSAGE等）
    private String targetId; // 目标资源ID（如队列、主题等）
    private String targetType; // 目标资源类型（如QUEUE、TOPIC等）
    private SecurityLevel securityLevel; // 消息密级
    private String messageId; // 消息ID
    private boolean success; // 操作是否成功
    private String errorMessage; // 错误信息（如果操作失败）
    private Date timestamp; // 操作时间
    private String clientIp; // 客户端IP地址
    
    public AuditLog() {
        this.timestamp = new Date();
    }
    
    public AuditLog(String userId, String username, String departmentId, String departmentName, String action, String targetId, String targetType, SecurityLevel securityLevel, String messageId, boolean success, String errorMessage, String clientIp) {
        this.userId = userId;
        this.username = username;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.action = action;
        this.targetId = targetId;
        this.targetType = targetType;
        this.securityLevel = securityLevel;
        this.messageId = messageId;
        this.success = success;
        this.errorMessage = errorMessage;
        this.clientIp = clientIp;
        this.timestamp = new Date();
    }
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getDepartmentId() {
        return departmentId;
    }
    
    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }
    
    public String getDepartmentName() {
        return departmentName;
    }
    
    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public String getTargetId() {
        return targetId;
    }
    
    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }
    
    public String getTargetType() {
        return targetType;
    }
    
    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }
    
    public SecurityLevel getSecurityLevel() {
        return securityLevel;
    }
    
    public void setSecurityLevel(SecurityLevel securityLevel) {
        this.securityLevel = securityLevel;
    }
    
    public String getMessageId() {
        return messageId;
    }
    
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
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
    
    @Override
    public String toString() {
        return "AuditLog{" +
                "id='" + id + '\'' +
                ", userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", departmentId='" + departmentId + '\'' +
                ", departmentName='" + departmentName + '\'' +
                ", action='" + action + '\'' +
                ", targetId='" + targetId + '\'' +
                ", targetType='" + targetType + '\'' +
                ", securityLevel=" + securityLevel +
                ", messageId='" + messageId + '\'' +
                ", success=" + success +
                ", errorMessage='" + errorMessage + '\'' +
                ", timestamp=" + timestamp +
                ", clientIp='" + clientIp + '\'' +
                '}';
    }
}