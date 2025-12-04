package com.finance.messaging.api.controller;

import com.finance.messaging.core.model.TradeMessage;
import com.finance.messaging.core.service.MessageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 消息API控制器
 * 提供消息相关的REST接口
 */
@Slf4j
@RestController
@RequestMapping("/api/messages")
@Api(tags = "消息管理", description = "消息发送、查询、回滚等操作")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    @PostMapping("/send")
    @ApiOperation(value = "发送消息", notes = "发送交易消息到消息系统")
    public ResponseEntity<String> sendMessage(
            @ApiParam(value = "交易消息", required = true) @RequestBody TradeMessage message) {
        try {
            String messageId = messageService.sendMessage(message);
            return ResponseEntity.ok("{\"status\": \"success\", \"messageId\": \"" + messageId + "\"}");
        } catch (Exception e) {
            log.error("Failed to send message: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @GetMapping("/{messageId}")
    @ApiOperation(value = "根据消息ID查询消息", notes = "根据消息ID查询消息详情")
    public ResponseEntity<TradeMessage> getMessageById(
            @ApiParam(value = "消息ID", required = true) @PathVariable String messageId) {
        try {
            Optional<TradeMessage> message = messageService.getMessageById(messageId);
            return message.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("Failed to get message: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/trade/{tradeId}")
    @ApiOperation(value = "根据交易ID查询消息", notes = "根据交易ID查询消息详情")
    public ResponseEntity<TradeMessage> getMessageByTradeId(
            @ApiParam(value = "交易ID", required = true) @PathVariable String tradeId) {
        try {
            Optional<TradeMessage> message = messageService.getMessageByTradeId(tradeId);
            return message.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("Failed to get message by trade ID: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/all")
    @ApiOperation(value = "查询所有消息", notes = "查询所有消息列表")
    public ResponseEntity<List<TradeMessage>> getAllMessages() {
        try {
            List<TradeMessage> messages = messageService.getAllMessages();
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            log.error("Failed to get all messages: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/status/{status}")
    @ApiOperation(value = "根据状态查询消息", notes = "根据消息状态查询消息列表")
    public ResponseEntity<List<TradeMessage>> getMessagesByStatus(
            @ApiParam(value = "消息状态", required = true) @PathVariable String status) {
        try {
            List<TradeMessage> messages = messageService.getMessagesByStatus(status);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            log.error("Failed to get messages by status: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PutMapping("/{messageId}/status")
    @ApiOperation(value = "更新消息状态", notes = "更新消息的状态")
    public ResponseEntity<String> updateMessageStatus(
            @ApiParam(value = "消息ID", required = true) @PathVariable String messageId,
            @ApiParam(value = "新状态", required = true) @RequestParam String status) {
        try {
            messageService.updateMessageStatus(messageId, status);
            return ResponseEntity.ok("{\"status\": \"success\", \"message\": \"Message status updated successfully\"}");
        } catch (Exception e) {
            log.error("Failed to update message status: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @PostMapping("/{messageId}/rollback")
    @ApiOperation(value = "回滚消息", notes = "回滚已处理成功的消息")
    public ResponseEntity<String> rollbackMessage(
            @ApiParam(value = "消息ID", required = true) @PathVariable String messageId) {
        try {
            boolean success = messageService.rollbackMessage(messageId);
            if (success) {
                return ResponseEntity.ok("{\"status\": \"success\", \"message\": \"Message rolled back successfully\"}");
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("{\"status\": \"error\", \"message\": \"Failed to rollback message\"}");
            }
        } catch (Exception e) {
            log.error("Failed to rollback message: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }
    
    @PostMapping("/{messageId}/validate")
    @ApiOperation(value = "验证消息", notes = "验证消息的完整性和真实性")
    public ResponseEntity<String> validateMessage(
            @ApiParam(value = "消息ID", required = true) @PathVariable String messageId) {
        try {
            Optional<TradeMessage> messageOpt = messageService.getMessageById(messageId);
            if (messageOpt.isPresent()) {
                boolean valid = messageService.validateMessage(messageOpt.get());
                if (valid) {
                    return ResponseEntity.ok("{\"status\": \"success\", \"message\": \"Message is valid\"}");
                } else {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("{\"status\": \"error\", \"message\": \"Message is invalid\"}");
                }
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("Failed to validate message: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }
}