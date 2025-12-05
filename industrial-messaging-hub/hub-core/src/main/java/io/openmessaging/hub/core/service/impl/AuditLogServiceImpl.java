package io.openmessaging.hub.core.service.impl;

import io.openmessaging.hub.core.model.AuditLog;
import io.openmessaging.hub.core.security.SecurityLevel;
import io.openmessaging.hub.core.service.AuditLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 审计日志服务实现类
 * 实现审计日志记录和查询的方法
 */
@Service
public class AuditLogServiceImpl implements AuditLogService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuditLogServiceImpl.class);
    
    // 审计日志存储（实际应用中应使用数据库）
    private final Map<String, AuditLog> auditLogMap = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);
    
    @Override
    public void log(AuditLog auditLog) {
        logger.debug("Logging audit log: {}", auditLog);
        
        // 生成唯一ID
        String id = "audit_" + idGenerator.getAndIncrement();
        auditLog.setId(id);
        
        // 设置时间戳
        if (auditLog.getTimestamp() == null) {
            auditLog.setTimestamp(new Date());
        }
        
        // 存储审计日志
        auditLogMap.put(id, auditLog);
        
        logger.debug("Audit log logged successfully: {}", id);
    }
    
    @Override
    public void logMessageSend(String userId, String username, String departmentId, String departmentName, String targetId, String targetType, SecurityLevel securityLevel, String messageId, boolean success, String errorMessage, String clientIp) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(userId);
        auditLog.setUsername(username);
        auditLog.setDepartmentId(departmentId);
        auditLog.setDepartmentName(departmentName);
        auditLog.setAction("MESSAGE_SEND");
        auditLog.setTargetId(targetId);
        auditLog.setTargetType(targetType);
        auditLog.setSecurityLevel(securityLevel);
        auditLog.setMessageId(messageId);
        auditLog.setSuccess(success);
        auditLog.setErrorMessage(errorMessage);
        auditLog.setClientIp(clientIp);
        
        log(auditLog);
    }
    
    @Override
    public void logMessageReceive(String userId, String username, String departmentId, String departmentName, String targetId, String targetType, SecurityLevel securityLevel, String messageId, boolean success, String errorMessage, String clientIp) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(userId);
        auditLog.setUsername(username);
        auditLog.setDepartmentId(departmentId);
        auditLog.setDepartmentName(departmentName);
        auditLog.setAction("MESSAGE_RECEIVE");
        auditLog.setTargetId(targetId);
        auditLog.setTargetType(targetType);
        auditLog.setSecurityLevel(securityLevel);
        auditLog.setMessageId(messageId);
        auditLog.setSuccess(success);
        auditLog.setErrorMessage(errorMessage);
        auditLog.setClientIp(clientIp);
        
        log(auditLog);
    }
    
    @Override
    public List<AuditLog> queryAuditLogs(String userId, String departmentId, String action, SecurityLevel securityLevel, Date startDate, Date endDate, int page, int size) {
        logger.debug("Querying audit logs - userId: {}, departmentId: {}, action: {}, securityLevel: {}, startDate: {}, endDate: {}, page: {}, size: {}", userId, departmentId, action, securityLevel, startDate, endDate, page, size);
        
        List<AuditLog> logs = new ArrayList<>(auditLogMap.values());
        
        // 过滤条件
        List<AuditLog> filteredLogs = logs.stream()
            .filter(log -> userId == null || userId.equals(log.getUserId()))
            .filter(log -> departmentId == null || departmentId.equals(log.getDepartmentId()))
            .filter(log -> action == null || action.equals(log.getAction()))
            .filter(log -> securityLevel == null || securityLevel == log.getSecurityLevel())
            .filter(log -> startDate == null || !log.getTimestamp().before(startDate))
            .filter(log -> endDate == null || !log.getTimestamp().after(endDate))
            .collect(Collectors.toList());
        
        // 分页
        int start = (page - 1) * size;
        int end = Math.min(start + size, filteredLogs.size());
        
        if (start >= filteredLogs.size()) {
            return new ArrayList<>();
        }
        
        List<AuditLog> pagedLogs = filteredLogs.subList(start, end);
        
        logger.debug("Found {} audit logs after filtering, returning {} logs", filteredLogs.size(), pagedLogs.size());
        return pagedLogs;
    }
    
    @Override
    public long countAuditLogs(String userId, String departmentId, String action, SecurityLevel securityLevel, Date startDate, Date endDate) {
        logger.debug("Counting audit logs - userId: {}, departmentId: {}, action: {}, securityLevel: {}, startDate: {}, endDate: {}", userId, departmentId, action, securityLevel, startDate, endDate);
        
        List<AuditLog> logs = new ArrayList<>(auditLogMap.values());
        
        // 过滤条件
        long count = logs.stream()
            .filter(log -> userId == null || userId.equals(log.getUserId()))
            .filter(log -> departmentId == null || departmentId.equals(log.getDepartmentId()))
            .filter(log -> action == null || action.equals(log.getAction()))
            .filter(log -> securityLevel == null || securityLevel == log.getSecurityLevel())
            .filter(log -> startDate == null || !log.getTimestamp().before(startDate))
            .filter(log -> endDate == null || !log.getTimestamp().after(endDate))
            .count();
        
        logger.debug("Found {} audit logs", count);
        return count;
    }
}