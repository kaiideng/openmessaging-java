package io.openmessaging.hub.audit.service.impl;

import io.openmessaging.hub.audit.entity.AuditLogEntity;
import io.openmessaging.hub.audit.repository.AuditLogRepository;
import io.openmessaging.hub.core.model.AuditLog;
import io.openmessaging.hub.core.service.AuditLogService;
import io.openmessaging.hub.core.security.SecurityLevel;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 审计日志服务实现类
 * 实现AuditLogService接口，使用JPA操作数据库
 */
@Service
public class AuditLogServiceImpl implements AuditLogService {
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    @Override
    public void log(AuditLog auditLog) {
        AuditLogEntity entity = convertToEntity(auditLog);
        auditLogRepository.save(entity);
    }
    
    @Override
    public void logMessageSend(String userId, String username, String departmentId, String departmentName,
                              String messageId, SecurityLevel securityLevel, String clientIp) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(userId);
        auditLog.setUsername(username);
        auditLog.setDepartmentId(departmentId);
        auditLog.setDepartmentName(departmentName);
        auditLog.setAction("MESSAGE_SEND");
        auditLog.setTargetId(messageId);
        auditLog.setTargetType("MESSAGE");
        auditLog.setSecurityLevel(securityLevel);
        auditLog.setMessageId(messageId);
        auditLog.setSuccess(true);
        auditLog.setClientIp(clientIp);
        auditLog.setTimestamp(new Date());
        log(auditLog);
    }
    
    @Override
    public void logMessageReceive(String userId, String username, String departmentId, String departmentName,
                                 String messageId, SecurityLevel securityLevel, String clientIp) {
        AuditLog auditLog = new AuditLog();
        auditLog.setUserId(userId);
        auditLog.setUsername(username);
        auditLog.setDepartmentId(departmentId);
        auditLog.setDepartmentName(departmentName);
        auditLog.setAction("MESSAGE_RECEIVE");
        auditLog.setTargetId(messageId);
        auditLog.setTargetType("MESSAGE");
        auditLog.setSecurityLevel(securityLevel);
        auditLog.setMessageId(messageId);
        auditLog.setSuccess(true);
        auditLog.setClientIp(clientIp);
        auditLog.setTimestamp(new Date());
        log(auditLog);
    }
    
    @Override
    public List<AuditLog> queryAuditLogs(String userId, String departmentId, String action, SecurityLevel securityLevel,
                                        Date startDate, Date endDate, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "timestamp"));
        Page<AuditLogEntity> entityPage = auditLogRepository.findByConditions(userId, departmentId, action, securityLevel, startDate, endDate, pageable);
        List<AuditLogEntity> entities = entityPage.getContent();
        return convertToModels(entities);
    }
    
    @Override
    public long countAuditLogs(String userId, String departmentId, String action, SecurityLevel securityLevel,
                              Date startDate, Date endDate) {
        return auditLogRepository.countByConditions(userId, departmentId, action, securityLevel, startDate, endDate);
    }
    
    /**
     * 将AuditLog对象转换为AuditLogEntity对象
     * @param auditLog AuditLog对象
     * @return AuditLogEntity对象
     */
    private AuditLogEntity convertToEntity(AuditLog auditLog) {
        AuditLogEntity entity = new AuditLogEntity();
        BeanUtils.copyProperties(auditLog, entity);
        return entity;
    }
    
    /**
     * 将AuditLogEntity对象列表转换为AuditLog对象列表
     * @param entities AuditLogEntity对象列表
     * @return AuditLog对象列表
     */
    private List<AuditLog> convertToModels(List<AuditLogEntity> entities) {
        List<AuditLog> auditLogs = new ArrayList<>();
        for (AuditLogEntity entity : entities) {
            AuditLog auditLog = new AuditLog();
            BeanUtils.copyProperties(entity, auditLog);
            auditLogs.add(auditLog);
        }
        return auditLogs;
    }
}