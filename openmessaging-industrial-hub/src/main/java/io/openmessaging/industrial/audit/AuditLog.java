package io.openmessaging.industrial.audit;

import io.openmessaging.industrial.message.SecurityLevel;

import java.util.Map;

/**
 * 审计日志实体类，用于存储系统中的各种操作日志
 */
public class AuditLog {

    /**
     * 日志ID
     */
    private String logId;

    /**
     * 操作类型
     */
    private OperationType operationType;

    /**
     * 操作时间戳
     */
    private long operationTimestamp;

    /**
     * 操作部门ID
     */
    private String operationDepartmentId;

    /**
     * 操作部门名称
     */
    private String operationDepartmentName;

    /**
     * 操作用户ID
     */
    private String operationUserId;

    /**
     * 操作用户名称
     */
    private String operationUserName;

    /**
     * 目标部门ID
     */
    private String targetDepartmentId;

    /**
     * 目标部门名称
     */
    private String targetDepartmentName;

    /**
     * 消息ID
     */
    private String messageId;

    /**
     * 消息安全级别
     */
    private SecurityLevel securityLevel;

    /**
     * 操作结果
     */
    private OperationResult operationResult;

    /**
     * 错误信息（如果操作失败）
     */
    private String errorMessage;

    /**
     * 错误代码（如果操作失败）
     */
    private String errorCode;

    /**
     * 操作详细信息（JSON格式）
     */
    private String operationDetails;

    /**
     * 客户端IP地址
     */
    private String clientIpAddress;

    /**
     * 客户端设备信息
     */
    private String clientDeviceInfo;

    /**
     * 审计详细级别
     */
    private AuditDetailLevel auditDetailLevel;

    // getter和setter方法
    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public void setOperationType(OperationType operationType) {
        this.operationType = operationType;
    }

    public long getOperationTimestamp() {
        return operationTimestamp;
    }

    public void setOperationTimestamp(long operationTimestamp) {
        this.operationTimestamp = operationTimestamp;
    }

    public String getOperationDepartmentId() {
        return operationDepartmentId;
    }

    public void setOperationDepartmentId(String operationDepartmentId) {
        this.operationDepartmentId = operationDepartmentId;
    }

    public String getOperationDepartmentName() {
        return operationDepartmentName;
    }

    public void setOperationDepartmentName(String operationDepartmentName) {
        this.operationDepartmentName = operationDepartmentName;
    }

    public String getOperationUserId() {
        return operationUserId;
    }

    public void setOperationUserId(String operationUserId) {
        this.operationUserId = operationUserId;
    }

    public String getOperationUserName() {
        return operationUserName;
    }

    public void setOperationUserName(String operationUserName) {
        this.operationUserName = operationUserName;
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

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public SecurityLevel getSecurityLevel() {
        return securityLevel;
    }

    public void setSecurityLevel(SecurityLevel securityLevel) {
        this.securityLevel = securityLevel;
    }

    public OperationResult getOperationResult() {
        return operationResult;
    }

    public void setOperationResult(OperationResult operationResult) {
        this.operationResult = operationResult;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getOperationDetails() {
        return operationDetails;
    }

    public void setOperationDetails(String operationDetails) {
        this.operationDetails = operationDetails;
    }

    public String getClientIpAddress() {
        return clientIpAddress;
    }

    public void setClientIpAddress(String clientIpAddress) {
        this.clientIpAddress = clientIpAddress;
    }

    public String getClientDeviceInfo() {
        return clientDeviceInfo;
    }

    public void setClientDeviceInfo(String clientDeviceInfo) {
        this.clientDeviceInfo = clientDeviceInfo;
    }

    public AuditDetailLevel getAuditDetailLevel() {
        return auditDetailLevel;
    }

    public void setAuditDetailLevel(AuditDetailLevel auditDetailLevel) {
        this.auditDetailLevel = auditDetailLevel;
    }

    @Override
    public String toString() {
        return "AuditLog{" +
                "logId='" + logId + '\'' +
                ", operationType='" + (operationType != null ? operationType.getDescription() : "null") + '\'' +
                ", operationTimestamp=" + operationTimestamp +
                ", operationDepartmentId='" + operationDepartmentId + '\'' +
                ", operationDepartmentName='" + operationDepartmentName + '\'' +
                ", operationUserId='" + operationUserId + '\'' +
                ", operationUserName='" + operationUserName + '\'' +
                ", targetDepartmentId='" + targetDepartmentId + '\'' +
                ", targetDepartmentName='" + targetDepartmentName + '\'' +
                ", messageId='" + messageId + '\'' +
                ", securityLevel='" + (securityLevel != null ? securityLevel.getDescription() : "null") + '\'' +
                ", operationResult='" + (operationResult != null ? operationResult.getDescription() : "null") + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", operationDetails='" + operationDetails + '\'' +
                ", clientIpAddress='" + clientIpAddress + '\'' +
                ", clientDeviceInfo='" + clientDeviceInfo + '\'' +
                ", auditDetailLevel='" + (auditDetailLevel != null ? auditDetailLevel.getDescription() : "null") + '\'' +
                '}';
    }

    /**
     * 操作类型枚举
     */
    public enum OperationType {
        SEND_MESSAGE("SEND", "发送消息"),
        RECEIVE_MESSAGE("RECEIVE", "接收消息"),
        PERMISSION_VALIDATION("PERM_VALID", "权限校验"),
        USER_LOGIN("LOGIN", "用户登录"),
        USER_LOGOUT("LOGOUT", "用户登出"),
        SYSTEM_CONFIG("SYS_CONFIG", "系统配置"),
        KEY_ROTATION("KEY_ROT", "密钥轮换");

        private final String code;
        private final String description;

        OperationType(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public static OperationType fromCode(String code) {
            if (code == null || code.isEmpty()) {
                return null;
            }

            for (OperationType type : values()) {
                if (type.code.equalsIgnoreCase(code)) {
                    return type;
                }
            }

            return null;
        }
    }

    /**
     * 操作结果枚举
     */
    public enum OperationResult {
        SUCCESS("SUCCESS", "成功"),
        FAILED("FAILED", "失败"),
        PARTIAL_SUCCESS("PARTIAL_SUCCESS", "部分成功");

        private final String code;
        private final String description;

        OperationResult(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public static OperationResult fromCode(String code) {
            if (code == null || code.isEmpty()) {
                return null;
            }

            for (OperationResult result : values()) {
                if (result.code.equalsIgnoreCase(code)) {
                    return result;
                }
            }

            return null;
        }
    }

    /**
     * 审计详细级别枚举
     */
    public enum AuditDetailLevel {
        BASIC("BASIC", "基本审计"),
        MEDIUM("MEDIUM", "中等审计"),
        FULL("FULL", "完整审计");

        private final String code;
        private final String description;

        AuditDetailLevel(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public static AuditDetailLevel fromCode(String code) {
            if (code == null || code.isEmpty()) {
                return null;
            }

            for (AuditDetailLevel level : values()) {
                if (level.code.equalsIgnoreCase(code)) {
                    return level;
                }
            }

            return null;
        }
    }
}
