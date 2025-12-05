package io.openmessaging.hub.message.controller;

import io.openmessaging.hub.core.model.SecureMessage;
import io.openmessaging.hub.core.security.SecurityLevel;
import io.openmessaging.hub.message.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息Controller
 * 提供REST API接口
 */
@RestController
@RequestMapping("/api/message")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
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
    @PostMapping("/send")
    public String sendMessage(@RequestParam String message,
                              @RequestParam String destination,
                              @RequestParam SecurityLevel securityLevel,
                              @RequestParam String userId,
                              @RequestParam String username,
                              @RequestParam String departmentId,
                              @RequestParam String departmentName,
                              @RequestParam String clientIp) {
        return messageService.sendMessage(message, destination, securityLevel, userId, username, departmentId, departmentName, clientIp);
    }
    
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
    @GetMapping("/receive")
    public List<SecureMessage> receiveMessage(@RequestParam String destination,
                                              @RequestParam String userId,
                                              @RequestParam String username,
                                              @RequestParam String departmentId,
                                              @RequestParam String departmentName,
                                              @RequestParam String clientIp) {
        return messageService.receiveMessage(destination, userId, username, departmentId, departmentName, clientIp);
    }
    
    /**
     * 根据消息ID查询消息
     * @param messageId 消息ID
     * @return 消息对象
     */
    @GetMapping("/{messageId}")
    public SecureMessage getMessageById(@PathVariable String messageId) {
        return messageService.getMessageById(messageId);
    }
    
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
    @GetMapping("/query")
    public List<SecureMessage> queryMessages(@RequestParam(required = false) String destination,
                                             @RequestParam(required = false) SecurityLevel securityLevel,
                                             @RequestParam(required = false) String userId,
                                             @RequestParam(required = false) String departmentId,
                                             @RequestParam(required = false) long startDate,
                                             @RequestParam(required = false) long endDate,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int pageSize) {
        return messageService.queryMessages(destination, securityLevel, userId, departmentId, startDate, endDate, page, pageSize);
    }
}