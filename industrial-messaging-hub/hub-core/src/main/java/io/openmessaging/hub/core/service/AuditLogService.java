package io.openmessaging.hub.core.service;

import io.openmessaging.hub.core.model.AuditLog;
import io.openmessaging.hub.core.security.SecurityLevel;

import java.util.Date;
import java.util.List;

/**
 * 审计日志服务接口
 * 定义审计日志记录和查询的方法
 */
public interface AuditLogService {
    
    /**
     * 记录审计日志
     * @param auditLog 审计日志信息
     */
    void log(AuditLog auditLog);
    
    /**
     * 记录消息发送日志
     * @param userId 用户ID
     * @param username 用户名
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @param targetId 目标资源ID
     * @param targetType 目标资源类型
     * @param securityLevel 消息密级
     * @param messageId 消息ID
     * @param success 是否成功
     * @param errorMessage 错误信息
     * @param clientIp 客户端IP
     */
    void logMessageSend(String userId, String username, String departmentId, String departmentName, String targetId, String targetType, SecurityLevel securityLevel, String messageId, boolean success, String errorMessage, String clientIp);
    
    /**
     * 记录消息接收日志
     * @param userId 用户ID
     * @param username 用户名
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @param targetId 目标资源ID
     * @param targetType 目标资源类型
     * @param securityLevel 消息密级
     * @param messageId 消息ID
     * @param success 是否成功
     * @param errorMessage 错误信息
     * @param clientIp 客户端IP
     */
    void logMessageReceive(String userId, String username, String departmentId, String departmentName, String targetId, String targetType, SecurityLevel securityLevel, String messageId, boolean success, String errorMessage, String clientIp);
    
    /**
     * 查询审计日志
     * @param userId 用户ID（可选）
     * @param departmentId 部门ID（可选）
     * @param action 操作类型（可选）
     * @param securityLevel 密级（可选）
     * @param startDate 开始时间（可选）
     * @param endDate 结束时间（可选）
     * @param page 页码
     * @param size 每页数量
     * @return 审计日志列表
     */
    List<AuditLog> queryAuditLogs(String userId, String departmentId, String action, SecurityLevel securityLevel, Date startDate, Date endDate, int page, int size);
    
    /**
     * 获取审计日志总数
     * @param userId 用户ID（可选）
     * @param departmentId 部门ID（可选）
     * @param action 操作类型（可选）
     * @param securityLevel 密级（可选）
     * @param startDate 开始时间（可选）
     * @param endDate 结束时间（可选）
     * @return 审计日志总数
     */
    long countAuditLogs(String userId, String departmentId, String action, SecurityLevel securityLevel, Date startDate, Date endDate);
}