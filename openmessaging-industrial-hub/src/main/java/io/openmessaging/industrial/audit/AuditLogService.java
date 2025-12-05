package io.openmessaging.industrial.audit;

import io.openmessaging.industrial.message.SecurityLevel;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 审计日志服务类，用于记录、查询和管理各种操作日志
 */
public class AuditLogService {

    /**
     * 审计日志存储，使用线程安全的ConcurrentHashMap
     */
    private final Map<String, AuditLog> auditLogStorage = new ConcurrentHashMap<>();

    /**
     * 记录审计日志
     * @param log 审计日志对象
     * @return 记录成功的日志ID
     */
    public String recordAuditLog(AuditLog log) {
        if (log == null) {
            throw new IllegalArgumentException("AuditLog cannot be null");
        }

        // 如果日志ID为空，则生成一个唯一的ID
        if (log.getLogId() == null || log.getLogId().isEmpty()) {
            log.setLogId(generateLogId());
        }

        // 如果操作时间戳未设置，则设置为当前时间
        if (log.getOperationTimestamp() == 0) {
            log.setOperationTimestamp(System.currentTimeMillis());
        }

        // 存储审计日志
        auditLogStorage.put(log.getLogId(), log);

        // 记录日志到控制台（实际应用中应该记录到持久化存储）
        System.out.println("Audit log recorded: " + log);

        return log.getLogId();
    }

    /**
     * 根据日志ID查询审计日志
     * @param logId 日志ID
     * @return 审计日志对象，如果不存在则返回null
     */
    public AuditLog getAuditLogById(String logId) {
        if (logId == null || logId.isEmpty()) {
            throw new IllegalArgumentException("LogId cannot be null or empty");
        }

        return auditLogStorage.get(logId);
    }

    /**
     * 查询所有审计日志
     * @return 所有审计日志的列表
     */
    public List<AuditLog> getAllAuditLogs() {
        return auditLogStorage.values().stream()
                .collect(Collectors.toList());
    }

    /**
     * 根据条件查询审计日志
     * @param conditions 查询条件
     * @return 符合条件的审计日志列表
     */
    public List<AuditLog> queryAuditLogs(AuditLogQueryConditions conditions) {
        if (conditions == null) {
            return getAllAuditLogs();
        }

        return auditLogStorage.values().stream()
                .filter(log -> matchesCondition(log, conditions))
                .collect(Collectors.toList());
    }

    /**
     * 清理指定时间之前的审计日志
     * @param beforeTimestamp 清理时间点（时间戳）
     * @return 清理的日志数量
     */
    public int cleanAuditLogsBefore(long beforeTimestamp) {
        int count = 0;
        
        for (Map.Entry<String, AuditLog> entry : auditLogStorage.entrySet()) {
            if (entry.getValue().getOperationTimestamp() < beforeTimestamp) {
                auditLogStorage.remove(entry.getKey());
                count++;
            }
        }

        System.out.println("Cleaned " + count + " audit logs before " + beforeTimestamp);
        return count;
    }

    /**
     * 验证审计日志是否符合查询条件
     * @param log 审计日志
     * @param conditions 查询条件
     * @return 如果符合条件则返回true，否则返回false
     */
    private boolean matchesCondition(AuditLog log, AuditLogQueryConditions conditions) {
        if (log == null || conditions == null) {
            return false;
        }

        // 检查操作类型
        if (conditions.getOperationType() != null && 
            !conditions.getOperationType().equals(log.getOperationType())) {
            return false;
        }

        // 检查操作部门ID
        if (conditions.getOperationDepartmentId() != null && 
            !conditions.getOperationDepartmentId().equals(log.getOperationDepartmentId())) {
            return false;
        }

        // 检查操作部门名称
        if (conditions.getOperationDepartmentName() != null && 
            !conditions.getOperationDepartmentName().equals(log.getOperationDepartmentName())) {
            return false;
        }

        // 检查操作用户ID
        if (conditions.getOperationUserId() != null && 
            !conditions.getOperationUserId().equals(log.getOperationUserId())) {
            return false;
        }

        // 检查操作用户名称
        if (conditions.getOperationUserName() != null && 
            !conditions.getOperationUserName().equals(log.getOperationUserName())) {
            return false;
        }

        // 检查目标部门ID
        if (conditions.getTargetDepartmentId() != null && 
            !conditions.getTargetDepartmentId().equals(log.getTargetDepartmentId())) {
            return false;
        }

        // 检查目标部门名称
        if (conditions.getTargetDepartmentName() != null && 
            !conditions.getTargetDepartmentName().equals(log.getTargetDepartmentName())) {
            return false;
        }

        // 检查消息ID
        if (conditions.getMessageId() != null && 
            !conditions.getMessageId().equals(log.getMessageId())) {
            return false;
        }

        // 检查安全级别
        if (conditions.getSecurityLevel() != null && 
            !conditions.getSecurityLevel().equals(log.getSecurityLevel())) {
            return false;
        }

        // 检查操作结果
        if (conditions.getOperationResult() != null && 
            !conditions.getOperationResult().equals(log.getOperationResult())) {
            return false;
        }

        // 检查时间范围
        if (conditions.getStartTime() != 0 && 
            log.getOperationTimestamp() < conditions.getStartTime()) {
            return false;
        }

        if (conditions.getEndTime() != 0 && 
            log.getOperationTimestamp() > conditions.getEndTime()) {
            return false;
        }

        // 检查审计详细级别
        if (conditions.getAuditDetailLevel() != null && 
            !conditions.getAuditDetailLevel().equals(log.getAuditDetailLevel())) {
            return false;
        }

        return true;
    }

    /**
     * 生成唯一的日志ID
     * @return 唯一的日志ID
     */
    private String generateLogId() {
        // 这里可以使用更复杂的ID生成算法，比如UUID
        return "AUDIT_" + System.currentTimeMillis() + "_" + Thread.currentThread().getId();
    }

    /**
     * 审计日志查询条件类
     */
    public static class AuditLogQueryConditions {

        private AuditLog.OperationType operationType;
        private String operationDepartmentId;
        private String operationDepartmentName;
        private String operationUserId;
        private String operationUserName;
        private String targetDepartmentId;
        private String targetDepartmentName;
        private String messageId;
        private SecurityLevel securityLevel;
        private AuditLog.OperationResult operationResult;
        private long startTime;
        private long endTime;
        private AuditLog.AuditDetailLevel auditDetailLevel;

        // getter和setter方法
        public AuditLog.OperationType getOperationType() {
            return operationType;
        }

        public void setOperationType(AuditLog.OperationType operationType) {
            this.operationType = operationType;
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

        public AuditLog.OperationResult getOperationResult() {
            return operationResult;
        }

        public void setOperationResult(AuditLog.OperationResult operationResult) {
            this.operationResult = operationResult;
        }

        public long getStartTime() {
            return startTime;
        }

        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }

        public long getEndTime() {
            return endTime;
        }

        public void setEndTime(long endTime) {
            this.endTime = endTime;
        }

        public AuditLog.AuditDetailLevel getAuditDetailLevel() {
            return auditDetailLevel;
        }

        public void setAuditDetailLevel(AuditLog.AuditDetailLevel auditDetailLevel) {
            this.auditDetailLevel = auditDetailLevel;
        }
    }
}
