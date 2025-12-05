package io.openmessaging.hub.core.service.impl;

import io.openmessaging.hub.core.model.MessageTrace;
import io.openmessaging.hub.core.security.SecurityLevel;
import io.openmessaging.hub.core.service.MessageTraceService;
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
 * 消息流转轨迹服务实现类
 * 实现消息轨迹记录和查询的方法
 */
@Service
public class MessageTraceServiceImpl implements MessageTraceService {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageTraceServiceImpl.class);
    
    // 消息轨迹存储（实际应用中应使用数据库）
    private final Map<String, MessageTrace> messageTraceMap = new ConcurrentHashMap<>();
    private final AtomicInteger idGenerator = new AtomicInteger(1);
    
    @Override
    public void recordTrace(MessageTrace messageTrace) {
        logger.debug("Recording message trace: {}", messageTrace);
        
        // 生成唯一ID
        String id = "trace_" + idGenerator.getAndIncrement();
        messageTrace.setId(id);
        
        // 设置时间戳
        if (messageTrace.getTimestamp() == null) {
            messageTrace.setTimestamp(new Date());
        }
        
        // 存储消息轨迹
        messageTraceMap.put(id, messageTrace);
        
        logger.debug("Message trace recorded successfully: {}", id);
    }
    
    @Override
    public void recordSendTrace(String messageId, String userId, String username, String departmentId, String departmentName, String destination, SecurityLevel securityLevel, String clientIp, String status, String errorMessage) {
        MessageTrace messageTrace = new MessageTrace();
        messageTrace.setMessageId(messageId);
        messageTrace.setSourceUserId(userId);
        messageTrace.setSourceUsername(username);
        messageTrace.setSourceDepartmentId(departmentId);
        messageTrace.setSourceDepartmentName(departmentName);
        messageTrace.setAction("SEND");
        messageTrace.setDestination(destination);
        messageTrace.setSecurityLevel(securityLevel);
        messageTrace.setClientIp(clientIp);
        messageTrace.setStatus(status);
        messageTrace.setErrorMessage(errorMessage);
        
        recordTrace(messageTrace);
    }
    
    @Override
    public void recordReceiveTrace(String messageId, String userId, String username, String departmentId, String departmentName, String destination, SecurityLevel securityLevel, String clientIp, String status, String errorMessage) {
        MessageTrace messageTrace = new MessageTrace();
        messageTrace.setMessageId(messageId);
        messageTrace.setTargetUserId(userId);
        messageTrace.setTargetUsername(username);
        messageTrace.setTargetDepartmentId(departmentId);
        messageTrace.setTargetDepartmentName(departmentName);
        messageTrace.setAction("RECEIVE");
        messageTrace.setDestination(destination);
        messageTrace.setSecurityLevel(securityLevel);
        messageTrace.setClientIp(clientIp);
        messageTrace.setStatus(status);
        messageTrace.setErrorMessage(errorMessage);
        
        recordTrace(messageTrace);
    }
    
    @Override
    public List<MessageTrace> queryMessageTraces(String messageId, String userId, String departmentId, SecurityLevel securityLevel, Date startDate, Date endDate, int page, int size) {
        logger.debug("Querying message traces - messageId: {}, userId: {}, departmentId: {}, securityLevel: {}, startDate: {}, endDate: {}, page: {}, size: {}", messageId, userId, departmentId, securityLevel, startDate, endDate, page, size);
        
        List<MessageTrace> traces = new ArrayList<>(messageTraceMap.values());
        
        // 过滤条件
        List<MessageTrace> filteredTraces = traces.stream()
            .filter(trace -> messageId == null || messageId.equals(trace.getMessageId()))
            .filter(trace -> userId == null || userId.equals(trace.getSourceUserId()) || userId.equals(trace.getTargetUserId()))
            .filter(trace -> departmentId == null || departmentId.equals(trace.getSourceDepartmentId()) || departmentId.equals(trace.getTargetDepartmentId()))
            .filter(trace -> securityLevel == null || securityLevel == trace.getSecurityLevel())
            .filter(trace -> startDate == null || !trace.getTimestamp().before(startDate))
            .filter(trace -> endDate == null || !trace.getTimestamp().after(endDate))
            .collect(Collectors.toList());
        
        // 分页
        int start = (page - 1) * size;
        int end = Math.min(start + size, filteredTraces.size());
        
        if (start >= filteredTraces.size()) {
            return new ArrayList<>();
        }
        
        List<MessageTrace> pagedTraces = filteredTraces.subList(start, end);
        
        logger.debug("Found {} message traces after filtering, returning {} traces", filteredTraces.size(), pagedTraces.size());
        return pagedTraces;
    }
    
    @Override
    public long countMessageTraces(String messageId, String userId, String departmentId, SecurityLevel securityLevel, Date startDate, Date endDate) {
        logger.debug("Counting message traces - messageId: {}, userId: {}, departmentId: {}, securityLevel: {}, startDate: {}, endDate: {}", messageId, userId, departmentId, securityLevel, startDate, endDate);
        
        List<MessageTrace> traces = new ArrayList<>(messageTraceMap.values());
        
        // 过滤条件
        long count = traces.stream()
            .filter(trace -> messageId == null || messageId.equals(trace.getMessageId()))
            .filter(trace -> userId == null || userId.equals(trace.getSourceUserId()) || userId.equals(trace.getTargetUserId()))
            .filter(trace -> departmentId == null || departmentId.equals(trace.getSourceDepartmentId()) || departmentId.equals(trace.getTargetDepartmentId()))
            .filter(trace -> securityLevel == null || securityLevel == trace.getSecurityLevel())
            .filter(trace -> startDate == null || !trace.getTimestamp().before(startDate))
            .filter(trace -> endDate == null || !trace.getTimestamp().after(endDate))
            .count();
        
        logger.debug("Found {} message traces", count);
        return count;
    }
    
    @Override
    public List<MessageTrace> getMessageTrace(String messageId) {
        logger.debug("Getting message trace for message: {}", messageId);
        
        List<MessageTrace> traces = new ArrayList<>(messageTraceMap.values());
        
        // 根据消息ID过滤
        List<MessageTrace> filteredTraces = traces.stream()
            .filter(trace -> messageId.equals(trace.getMessageId()))
            .collect(Collectors.toList());
        
        logger.debug("Found {} traces for message: {}", filteredTraces.size(), messageId);
        return filteredTraces;
    }
}