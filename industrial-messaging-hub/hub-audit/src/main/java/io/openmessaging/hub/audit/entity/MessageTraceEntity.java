package io.openmessaging.hub.audit.entity;

import io.openmessaging.hub.core.security.SecurityLevel;
import javax.persistence.*;
import java.util.Date;

/**
 * 消息流转轨迹JPA实体类
 * 用于映射数据库表
 */
@Entity
@Table(name = "message_traces")
public class MessageTraceEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "message_id")
    private String messageId;
    
    @Column(name = "source_user_id")
    private String sourceUserId;
    
    @Column(name = "source_username")
    private String sourceUsername;
    
    @Column(name = "source_department_id")
    private String sourceDepartmentId;
    
    @Column(name = "source_department_name")
    private String sourceDepartmentName;
    
    @Column(name = "target_user_id")
    private String targetUserId;
    
    @Column(name = "target_username")
    private String targetUsername;
    
    @Column(name = "target_department_id")
    private String targetDepartmentId;
    
    @Column(name = "target_department_name")
    private String targetDepartmentName;
    
    @Column(name = "action")
    private String action;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "security_level")
    private SecurityLevel securityLevel;
    
    @Column(name = "destination")
    private String destination;
    
    @Column(name = "timestamp")
    private Date timestamp;
    
    @Column(name = "client_ip")
    private String clientIp;
    
    @Column(name = "status")
    private String status;
    
    @Column(name = "error_message")
    private String errorMessage;
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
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
}