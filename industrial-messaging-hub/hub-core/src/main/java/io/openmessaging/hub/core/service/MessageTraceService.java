package io.openmessaging.hub.core.service;

import io.openmessaging.hub.core.model.MessageTrace;
import io.openmessaging.hub.core.security.SecurityLevel;

import java.util.Date;
import java.util.List;

/**
 * 消息流转轨迹服务接口
 * 定义消息轨迹记录和查询的方法
 */
public interface MessageTraceService {
    
    /**
     * 记录消息轨迹
     * @param messageTrace 消息轨迹信息
     */
    void recordTrace(MessageTrace messageTrace);
    
    /**
     * 记录消息发送轨迹
     * @param messageId 消息ID
     * @param userId 用户ID
     * @param username 用户名
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @param destination 目标地址
     * @param securityLevel 消息密级
     * @param clientIp 客户端IP
     * @param status 状态
     * @param errorMessage 错误信息
     */
    void recordSendTrace(String messageId, String userId, String username, String departmentId, String departmentName, String destination, SecurityLevel securityLevel, String clientIp, String status, String errorMessage);
    
    /**
     * 记录消息接收轨迹
     * @param messageId 消息ID
     * @param userId 用户ID
     * @param username 用户名
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @param destination 目标地址
     * @param securityLevel 消息密级
     * @param clientIp 客户端IP
     * @param status 状态
     * @param errorMessage 错误信息
     */
    void recordReceiveTrace(String messageId, String userId, String username, String departmentId, String departmentName, String destination, SecurityLevel securityLevel, String clientIp, String status, String errorMessage);
    
    /**
     * 查询消息轨迹
     * @param messageId 消息ID（可选）
     * @param userId 用户ID（可选）
     * @param departmentId 部门ID（可选）
     * @param securityLevel 密级（可选）
     * @param startDate 开始时间（可选）
     * @param endDate 结束时间（可选）
     * @param page 页码
     * @param size 每页数量
     * @return 消息轨迹列表
     */
    List<MessageTrace> queryMessageTraces(String messageId, String userId, String departmentId, SecurityLevel securityLevel, Date startDate, Date endDate, int page, int size);
    
    /**
     * 获取消息轨迹总数
     * @param messageId 消息ID（可选）
     * @param userId 用户ID（可选）
     * @param departmentId 部门ID（可选）
     * @param securityLevel 密级（可选）
     * @param startDate 开始时间（可选）
     * @param endDate 结束时间（可选）
     * @return 消息轨迹总数
     */
    long countMessageTraces(String messageId, String userId, String departmentId, SecurityLevel securityLevel, Date startDate, Date endDate);
    
    /**
     * 根据消息ID获取完整轨迹
     * @param messageId 消息ID
     * @return 消息轨迹列表
     */
    List<MessageTrace> getMessageTrace(String messageId);
}