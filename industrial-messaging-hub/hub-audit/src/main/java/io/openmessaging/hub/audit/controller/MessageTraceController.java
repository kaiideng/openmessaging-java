package io.openmessaging.hub.audit.controller;

import io.openmessaging.hub.core.model.MessageTrace;
import io.openmessaging.hub.core.service.MessageTraceService;
import io.openmessaging.hub.core.security.SecurityLevel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 消息流转轨迹Controller
 * 提供REST API接口
 */
@RestController
@RequestMapping("/api/trace")
public class MessageTraceController {
    
    @Autowired
    private MessageTraceService messageTraceService;
    
    /**
     * 查询消息轨迹
     * @param messageId 消息ID
     * @param userId 用户ID
     * @param departmentId 部门ID
     * @param action 操作类型
     * @param securityLevel 密级
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param page 页码
     * @param pageSize 每页数量
     * @return 消息轨迹列表
     */
    @GetMapping("/messages")
    public List<MessageTrace> queryMessageTraces(@RequestParam(required = false) String messageId,
                                                 @RequestParam(required = false) String userId,
                                                 @RequestParam(required = false) String departmentId,
                                                 @RequestParam(required = false) String action,
                                                 @RequestParam(required = false) SecurityLevel securityLevel,
                                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startDate,
                                                 @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endDate,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int pageSize) {
        return messageTraceService.queryMessageTraces(messageId, userId, departmentId, action, securityLevel, startDate, endDate, page, pageSize);
    }
    
    /**
     * 统计消息轨迹数量
     * @param messageId 消息ID
     * @param userId 用户ID
     * @param departmentId 部门ID
     * @param action 操作类型
     * @param securityLevel 密级
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return 消息轨迹数量
     */
    @GetMapping("/messages/count")
    public long countMessageTraces(@RequestParam(required = false) String messageId,
                                   @RequestParam(required = false) String userId,
                                   @RequestParam(required = false) String departmentId,
                                   @RequestParam(required = false) String action,
                                   @RequestParam(required = false) SecurityLevel securityLevel,
                                   @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startDate,
                                   @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endDate) {
        return messageTraceService.countMessageTraces(messageId, userId, departmentId, action, securityLevel, startDate, endDate);
    }
    
    /**
     * 根据消息ID获取轨迹
     * @param messageId 消息ID
     * @return 消息轨迹列表
     */
    @GetMapping("/messages/{messageId}")
    public List<MessageTrace> getMessageTrace(@PathVariable String messageId) {
        return messageTraceService.getMessageTrace(messageId);
    }
}