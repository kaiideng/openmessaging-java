package com.finance.messaging.web.controller;

import com.finance.messaging.core.model.TradeMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import javax.annotation.Resource;

/**
 * WebSocket消息控制器
 * 提供实时消息推送功能
 */
@Controller
public class WebSocketController {
    
    @Resource
    private SimpMessagingTemplate messagingTemplate;
    
    @MessageMapping("/sendMessage")
    @SendTo("/topic/messages")
    public TradeMessage sendMessage(TradeMessage message) {
        return message;
    }
    
    public void broadcastMessage(TradeMessage message) {
        messagingTemplate.convertAndSend("/topic/messages", message);
    }
    
    public void broadcastStatusUpdate(String messageId, String status) {
        messagingTemplate.convertAndSend("/topic/statusUpdates", 
            String.format("{\"messageId\": \"%s\", \"status\": \"%s\"}", messageId, status));
    }
}