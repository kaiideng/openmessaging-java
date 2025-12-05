package io.openmessaging.hub.audit.controller;

import io.openmessaging.hub.core.model.AuditLog;
import io.openmessaging.hub.core.service.AuditLogService;
import io.openmessaging.hub.core.security.SecurityLevel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 审计日志Controller
 * 提供REST API接口
 */
@RestController
@RequestMapping("/api/audit")
public class AuditLogController {
    
    @Autowired
    private AuditLogService auditLogService;
    
    /**
     * 查询审计日志
     * @param userId 用户ID
     * @param departmentId 部门ID
     * @param action 操作类型
     * @param securityLevel 密级
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param page 页码
     * @param pageSize 每页数量
     * @return 审计日志列表
     */
    @GetMapping("/logs")
    public List<AuditLog> queryAuditLogs(@RequestParam(required = false) String userId,
                                         @RequestParam(required = false) String departmentId,
                                         @RequestParam(required = false) String action,
                                         @RequestParam(required = false) SecurityLevel securityLevel,
                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startDate,
                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endDate,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int pageSize) {
        return auditLogService.queryAuditLogs(userId, departmentId, action, securityLevel, startDate, endDate, page, pageSize);
    }
    
    /**
     * 统计审计日志数量
     * @param userId 用户ID
     * @param departmentId 部门ID
     * @param action 操作类型
     * @param securityLevel 密级
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return 审计日志数量
     */
    @GetMapping("/logs/count")
    public long countAuditLogs(@RequestParam(required = false) String userId,
                               @RequestParam(required = false) String departmentId,
                               @RequestParam(required = false) String action,
                               @RequestParam(required = false) SecurityLevel securityLevel,
                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startDate,
                               @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endDate) {
        return auditLogService.countAuditLogs(userId, departmentId, action, securityLevel, startDate, endDate);
    }
}