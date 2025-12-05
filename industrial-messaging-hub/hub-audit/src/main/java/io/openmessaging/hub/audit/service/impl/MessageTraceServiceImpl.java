package io.openmessaging.hub.audit.service.impl;

import io.openmessaging.hub.audit.entity.MessageTraceEntity;
import io.openmessaging.hub.audit.repository.MessageTraceRepository;
import io.openmessaging.hub.core.model.MessageTrace;
import io.openmessaging.hub.core.service.MessageTraceService;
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
 * 消息流转轨迹服务实现类
 * 实现MessageTraceService接口，使用JPA操作数据库
 */
@Service
public class MessageTraceServiceImpl implements MessageTraceService {
    
    @Autowired
    private MessageTraceRepository messageTraceRepository;
    
    @Override
    public void recordTrace(MessageTrace trace) {
        MessageTraceEntity entity = convertToEntity(trace);
        messageTraceRepository.save(entity);
    }
    
    @Override
    public void recordSendTrace(String messageId, String userId, String username, String departmentId, String departmentName,
                               SecurityLevel securityLevel, String destination, String clientIp) {
        MessageTrace trace = new MessageTrace();
        trace.setMessageId(messageId);
        trace.setSourceUserId(userId);
        trace.setSourceUsername(username);
        trace.setSourceDepartmentId(departmentId);
        trace.setSourceDepartmentName(departmentName);
        trace.setAction("SEND");
        trace.setSecurityLevel(securityLevel);
        trace.setDestination(destination);
        trace.setTimestamp(new Date());
        trace.setClientIp(clientIp);
        trace.setStatus("SUCCESS");
        recordTrace(trace);
    }
    
    @Override
    public void recordReceiveTrace(String messageId, String userId, String username, String departmentId, String departmentName,
                                  SecurityLevel securityLevel, String destination, String clientIp) {
        MessageTrace trace = new MessageTrace();
        trace.setMessageId(messageId);
        trace.setTargetUserId(userId);
        trace.setTargetUsername(username);
        trace.setTargetDepartmentId(departmentId);
        trace.setTargetDepartmentName(departmentName);
        trace.setAction("RECEIVE");
        trace.setSecurityLevel(securityLevel);
        trace.setDestination(destination);
        trace.setTimestamp(new Date());
        trace.setClientIp(clientIp);
        trace.setStatus("SUCCESS");
        recordTrace(trace);
    }
    
    @Override
    public List<MessageTrace> queryMessageTraces(String messageId, String userId, String departmentId, String action,
                                                SecurityLevel securityLevel, Date startDate, Date endDate, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.ASC, "timestamp"));
        Page<MessageTraceEntity> entityPage = messageTraceRepository.findByConditions(messageId, userId, departmentId, action, securityLevel, startDate, endDate, pageable);
        List<MessageTraceEntity> entities = entityPage.getContent();
        return convertToModels(entities);
    }
    
    @Override
    public long countMessageTraces(String messageId, String userId, String departmentId, String action,
                                  SecurityLevel securityLevel, Date startDate, Date endDate) {
        return messageTraceRepository.countByConditions(messageId, userId, departmentId, action, securityLevel, startDate, endDate);
    }
    
    @Override
    public List<MessageTrace> getMessageTrace(String messageId) {
        List<MessageTraceEntity> entities = messageTraceRepository.findByMessageId(messageId);
        return convertToModels(entities);
    }
    
    /**
     * 将MessageTrace对象转换为MessageTraceEntity对象
     * @param trace MessageTrace对象
     * @return MessageTraceEntity对象
     */
    private MessageTraceEntity convertToEntity(MessageTrace trace) {
        MessageTraceEntity entity = new MessageTraceEntity();
        BeanUtils.copyProperties(trace, entity);
        return entity;
    }
    
    /**
     * 将MessageTraceEntity对象列表转换为MessageTrace对象列表
     * @param entities MessageTraceEntity对象列表
     * @return MessageTrace对象列表
     */
    private List<MessageTrace> convertToModels(List<MessageTraceEntity> entities) {
        List<MessageTrace> traces = new ArrayList<>();
        for (MessageTraceEntity entity : entities) {
            MessageTrace trace = new MessageTrace();
            BeanUtils.copyProperties(entity, trace);
            traces.add(trace);
        }
        return traces;
    }
}