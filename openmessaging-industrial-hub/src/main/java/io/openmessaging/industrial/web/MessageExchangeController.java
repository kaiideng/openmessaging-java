package io.openmessaging.industrial.web;

import io.openmessaging.industrial.audit.AuditLog;
import io.openmessaging.industrial.audit.AuditLogService;
import io.openmessaging.industrial.encryption.MessageEncryptionService;
import io.openmessaging.industrial.message.HighPerformanceMessageService;
import io.openmessaging.industrial.message.SecureMessage;
import io.openmessaging.industrial.message.SecurityLevel;
import io.openmessaging.industrial.permission.PermissionValidationService;
import io.openmessaging.industrial.permission.PermissionValidationService.PermissionValidationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 安全消息交换平台的RESTful API控制器类
 */
@RestController
@RequestMapping("/api/message-exchange")
public class MessageExchangeController {

    @Autowired
    private MessageEncryptionService encryptionService;

    @Autowired
    private PermissionValidationService permissionValidationService;

    @Autowired
    private HighPerformanceMessageService highPerformanceMessageService;

    @Autowired
    private AuditLogService auditLogService;

    /**
     * 发送消息
     * @param message 要发送的原始消息
     * @param securityLevel 消息安全级别
     * @param operationDepartmentId 操作部门ID
     * @param targetDepartmentId 目标部门ID
     * @return 发送的加密消息
     */
    @PostMapping("/send-message")
    public ResponseEntity<SecureMessage> sendMessage(
            @RequestParam String message,
            @RequestParam String securityLevel,
            @RequestParam String operationDepartmentId,
            @RequestParam String targetDepartmentId) {

        try {
            // 转换安全级别
            SecurityLevel level = SecurityLevel.fromCode(securityLevel);
            if (level == null) {
                return ResponseEntity.badRequest().body(null);
            }

            // 权限校验
            PermissionValidationResult permissionResult = permissionValidationService.validatePermission(
                    operationDepartmentId, targetDepartmentId, level);

            if (!permissionResult.isSuccess()) {
                // 记录权限校验失败的审计日志
                recordPermissionAuditLog(operationDepartmentId, targetDepartmentId, level, 
                                           "发送消息", AuditLog.OperationResult.FAILED, permissionResult.getErrorMessage());

                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            }

            // 记录权限校验成功的审计日志
            recordPermissionAuditLog(operationDepartmentId, targetDepartmentId, level, 
                                       "发送消息", AuditLog.OperationResult.SUCCESS, "");

            // 高性能发送消息
            SecureMessage secureMessage = highPerformanceMessageService.sendMessageHighPerformance(
                    message, level, operationDepartmentId, targetDepartmentId);

            // 记录发送消息的审计日志
            recordMessageAuditLog(secureMessage, "发送消息", AuditLog.OperationResult.SUCCESS, "");

            return ResponseEntity.ok(secureMessage);
        } catch (Exception e) {
            // 记录发送消息失败的审计日志
            SecurityLevel errorLevel = SecurityLevel.fromCode(securityLevel);
            recordMessageAuditLog(null, "发送消息", AuditLog.OperationResult.FAILED, e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * 批量发送消息
     * @param messages 要发送的原始消息列表
     * @param securityLevel 消息安全级别
     * @param operationDepartmentId 操作部门ID
     * @param targetDepartmentId 目标部门ID
     * @return 发送的加密消息列表
     */
    @PostMapping("/batch-send-messages")
    public ResponseEntity<List<SecureMessage>> batchSendMessages(
            @RequestBody List<String> messages,
            @RequestParam String securityLevel,
            @RequestParam String operationDepartmentId,
            @RequestParam String targetDepartmentId) {

        try {
            // 转换安全级别
            SecurityLevel level = SecurityLevel.fromCode(securityLevel);
            if (level == null) {
                return ResponseEntity.badRequest().body(null);
            }

            // 权限校验
            PermissionValidationResult permissionResult = permissionValidationService.validatePermission(
                    operationDepartmentId, targetDepartmentId, level);

            if (!permissionResult.isSuccess()) {
                // 记录权限校验失败的审计日志
                recordPermissionAuditLog(operationDepartmentId, targetDepartmentId, level, 
                                           "批量发送消息", AuditLog.OperationResult.FAILED, permissionResult.getErrorMessage());

                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            }

            // 记录权限校验成功的审计日志
            recordPermissionAuditLog(operationDepartmentId, targetDepartmentId, level, 
                                       "批量发送消息", AuditLog.OperationResult.SUCCESS, "");

            // 高性能批量发送消息
            List<SecureMessage> secureMessages = highPerformanceMessageService.batchSendMessagesHighPerformance(
                    messages, level, operationDepartmentId, targetDepartmentId);

            // 记录批量发送消息的审计日志
            for (SecureMessage secureMessage : secureMessages) {
                recordMessageAuditLog(secureMessage, "批量发送消息", AuditLog.OperationResult.SUCCESS, "");
            }

            return ResponseEntity.ok(secureMessages);
        } catch (Exception e) {
            // 记录批量发送消息失败的审计日志
            SecurityLevel errorLevel = SecurityLevel.fromCode(securityLevel);
            recordMessageAuditLog(null, "批量发送消息", AuditLog.OperationResult.FAILED, e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * 查询审计日志
     * @param operationType 操作类型
     * @param operationDepartmentId 操作部门ID
     * @param targetDepartmentId 目标部门ID
     * @param securityLevel 安全级别
     * @param result 操作结果
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 符合条件的审计日志列表
     */
    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLog>> queryAuditLogs(
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) String operationDepartmentId,
            @RequestParam(required = false) String targetDepartmentId,
            @RequestParam(required = false) String securityLevel,
            @RequestParam(required = false) String result,
            @RequestParam(required = false) Long startTime,
            @RequestParam(required = false) Long endTime) {

        try {
            // 创建查询条件
            AuditLogService.AuditLogQueryConditions conditions = new AuditLogService.AuditLogQueryConditions();

            // 设置操作类型
            if (operationType != null && !operationType.isEmpty()) {
                conditions.setOperationType(AuditLog.OperationType.fromCode(operationType));
            }

            // 设置操作部门ID
            if (operationDepartmentId != null && !operationDepartmentId.isEmpty()) {
                conditions.setOperationDepartmentId(operationDepartmentId);
            }

            // 设置目标部门ID
            if (targetDepartmentId != null && !targetDepartmentId.isEmpty()) {
                conditions.setTargetDepartmentId(targetDepartmentId);
            }

            // 设置安全级别
            if (securityLevel != null && !securityLevel.isEmpty()) {
                conditions.setSecurityLevel(SecurityLevel.fromCode(securityLevel));
            }

            // 设置操作结果
            if (result != null && !result.isEmpty()) {
                conditions.setOperationResult(AuditLog.OperationResult.fromCode(result));
            }

            // 设置开始时间
            if (startTime != null) {
                conditions.setStartTime(startTime);
            }

            // 设置结束时间
            if (endTime != null) {
                conditions.setEndTime(endTime);
            }

            // 查询审计日志
            List<AuditLog> auditLogs = auditLogService.queryAuditLogs(conditions);

            return ResponseEntity.ok(auditLogs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * 记录权限校验的审计日志
     * @param operationDepartmentId 操作部门ID
     * @param targetDepartmentId 目标部门ID
     * @param securityLevel 安全级别
     * @param operationType 操作类型
     * @param result 操作结果
     * @param errorMessage 错误信息
     */
    private void recordPermissionAuditLog(String operationDepartmentId, String targetDepartmentId, 
                                            SecurityLevel securityLevel, String operationType, 
                                            AuditLog.OperationResult result, String errorMessage) {

        AuditLog auditLog = new AuditLog();
        auditLog.setOperationType(AuditLog.OperationType.PERMISSION_VALIDATION);
        auditLog.setOperationDepartmentId(operationDepartmentId);
        auditLog.setTargetDepartmentId(targetDepartmentId);
        auditLog.setSecurityLevel(securityLevel);
        auditLog.setOperationResult(result);
        auditLog.setErrorMessage(errorMessage);

        auditLogService.recordAuditLog(auditLog);
    }

    /**
     * 记录消息操作的审计日志
     * @param secureMessage 加密消息
     * @param operationType 操作类型
     * @param result 操作结果
     * @param errorMessage 错误信息
     */
    private void recordMessageAuditLog(SecureMessage secureMessage, String operationType, 
                                         AuditLog.OperationResult result, String errorMessage) {

        AuditLog auditLog = new AuditLog();

        if (operationType.equals("发送消息")) {
            auditLog.setOperationType(AuditLog.OperationType.SEND_MESSAGE);
        } else if (operationType.equals("批量发送消息")) {
            auditLog.setOperationType(AuditLog.OperationType.SEND_MESSAGE);
        } else if (operationType.equals("接收消息")) {
            auditLog.setOperationType(AuditLog.OperationType.RECEIVE_MESSAGE);
        }

        if (secureMessage != null) {
            auditLog.setOperationDepartmentId(secureMessage.getSenderDepartmentId());
            auditLog.setTargetDepartmentId(secureMessage.getReceiverDepartmentId());
            auditLog.setMessageId(secureMessage.getOriginalMessageId());
            auditLog.setSecurityLevel(io.openmessaging.industrial.message.SecurityLevel.valueOf(secureMessage.getSecurityLevel()));
        }

        auditLog.setOperationResult(result);
        auditLog.setErrorMessage(errorMessage);

        auditLogService.recordAuditLog(auditLog);
    }
}
