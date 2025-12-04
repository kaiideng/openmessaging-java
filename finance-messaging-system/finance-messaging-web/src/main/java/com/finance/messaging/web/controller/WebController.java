package com.finance.messaging.web.controller;

import com.finance.messaging.core.model.TradeMessage;
import com.finance.messaging.core.service.MessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Web控制器
 * 提供Web前端可视化界面的路由和数据接口
 */
@Slf4j
@Controller
@RequestMapping("/")
public class WebController {
    
    @Autowired
    private MessageService messageService;
    
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    @GetMapping("/messages")
    public String messages(Model model) {
        try {
            List<TradeMessage> messages = messageService.getAllMessages();
            model.addAttribute("messages", messages);
        } catch (Exception e) {
            log.error("Failed to get messages: {}", e.getMessage(), e);
            model.addAttribute("error", "获取消息列表失败: " + e.getMessage());
        }
        return "messages";
    }
    
    @GetMapping("/message/{messageId}")
    public String messageDetail(@PathVariable String messageId, Model model) {
        try {
            Optional<TradeMessage> messageOpt = messageService.getMessageById(messageId);
            if (messageOpt.isPresent()) {
                model.addAttribute("message", messageOpt.get());
            } else {
                model.addAttribute("error", "消息不存在");
            }
        } catch (Exception e) {
            log.error("Failed to get message detail: {}", e.getMessage(), e);
            model.addAttribute("error", "获取消息详情失败: " + e.getMessage());
        }
        return "message-detail";
    }
    
    @PostMapping("/message/{messageId}/rollback")
    @ResponseBody
    public String rollbackMessage(@PathVariable String messageId) {
        try {
            boolean success = messageService.rollbackMessage(messageId);
            if (success) {
                return "{\"status\": \"success\", \"message\": \"消息回滚成功\"}";
            } else {
                return "{\"status\": \"error\", \"message\": \"消息回滚失败\"}";
            }
        } catch (Exception e) {
            log.error("Failed to rollback message: {}", e.getMessage(), e);
            return "{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}";
        }
    }
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        try {
            List<TradeMessage> allMessages = messageService.getAllMessages();
            List<TradeMessage> pendingMessages = messageService.getMessagesByStatus("PENDING");
            List<TradeMessage> successMessages = messageService.getMessagesByStatus("SUCCESS");
            List<TradeMessage> failedMessages = messageService.getMessagesByStatus("FAILED");
            
            model.addAttribute("totalMessages", allMessages.size());
            model.addAttribute("pendingMessages", pendingMessages.size());
            model.addAttribute("successMessages", successMessages.size());
            model.addAttribute("failedMessages", failedMessages.size());
            model.addAttribute("recentMessages", allMessages.stream().limit(10).toList());
        } catch (Exception e) {
            log.error("Failed to get dashboard data: {}", e.getMessage(), e);
            model.addAttribute("error", "获取仪表板数据失败: " + e.getMessage());
        }
        return "dashboard";
    }
}