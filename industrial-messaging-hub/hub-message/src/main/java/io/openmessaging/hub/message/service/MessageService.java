package io.openmessaging.hub.message.service;

import io.openmessaging.hub.core.model.SecureMessage;
import io.openmessaging.hub.core.security.SecurityLevel;

import java.util.List;

/**
 * 消息服务接口
 * 定义消息发送和接收方法
 */
public interface MessageService {
    
    /**
     * 发送消息
     * @param message 消息内容
     * @param destination 目标地址
     * @param securityLevel 密级
     * @param userId 用户ID
     * @param username 用户名
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @param clientIp 客户端IP
     * @return 消息ID
     */
    String sendMessage(String message, String destination, SecurityLevel securityLevel,
                      String userId, String username, String departmentId, String departmentName, String clientIp);
    
    /**
     * 接收消息
     * @param destination 目标地址
     * @param userId 用户ID
     * @param username 用户名
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @param clientIp 客户端IP
     * @return 消息列表
     */
    List<SecureMessage> receiveMessage(String destination, String userId, String username,
                                      String departmentId, String departmentName, String clientIp);
    
    /**
     * 根据消息ID查询消息
     * @param messageId 消息ID
     * @return 消息对象
     */
    SecureMessage getMessageById(String messageId);
    
    /**
     * 根据条件查询消息
     * @param destination 目标地址
     * @param securityLevel 密级
     * @param userId 用户ID
     * @param departmentId 部门ID
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param page 页码
     * @param pageSize 每页数量
     * @return 消息列表
     */
    List<SecureMessage> queryMessages(String destination, SecurityLevel securityLevel,
                                     String userId, String departmentId, long startDate, long endDate,
                                     int page, int pageSize);
}