package com.finance.messaging.core.service.impl;

import com.finance.messaging.core.constant.MessageStatus;
import com.finance.messaging.core.model.TradeMessage;
import com.finance.messaging.core.repository.MessageRepository;
import com.finance.messaging.core.service.MessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 消息服务实现类
 */
@Slf4j
@Service
public class MessageServiceImpl implements MessageService {
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private MessageSecurityService messageSecurityService;
    
    @Autowired
    private TransactionService transactionService;
    
    private static final long REPLAY_WINDOW = 5000; // 防重放窗口（5秒）
    
    @Override
    @Transactional
    public String sendMessage(TradeMessage message) {
        try {
            // 生成唯一消息ID
            String messageId = UUID.randomUUID().toString();
            message.setMessageId(messageId);
            
            // 设置时间戳
            message.setTimestamp(System.currentTimeMillis());
            
            // 生成消息签名
            String signature = messageSecurityService.generateSignature(message);
            message.setSignature(signature);
            
            // 设置初始状态
            message.setStatus(MessageStatus.PENDING.getValue());
            
            // 保存消息到数据库
            messageRepository.save(message);
            
            log.info("Message sent successfully: {}", messageId);
            return messageId;
        } catch (Exception e) {
            log.error("Failed to send message: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to send message", e);
        }
    }
    
    @Override
    @Transactional
    public void receiveMessage(TradeMessage message) {
        try {
            // 验证消息
            if (!validateMessage(message)) {
                log.error("Message validation failed: {}", message.getMessageId());
                message.setStatus(MessageStatus.FAILED.getValue());
                messageRepository.save(message);
                return;
            }
            
            // 检查重放攻击
            if (isReplayAttack(message)) {
                log.error("Replay attack detected: {}", message.getMessageId());
                message.setStatus(MessageStatus.FAILED.getValue());
                messageRepository.save(message);
                return;
            }
            
            // 处理消息事务
            boolean transactionSuccess = transactionService.processTransaction(message);
            
            if (transactionSuccess) {
                message.setStatus(MessageStatus.SUCCESS.getValue());
                log.info("Message processed successfully: {}", message.getMessageId());
            } else {
                message.setStatus(MessageStatus.FAILED.getValue());
                log.error("Message processing failed: {}", message.getMessageId());
            }
            
            messageRepository.save(message);
        } catch (Exception e) {
            log.error("Failed to receive message: {}", e.getMessage(), e);
            message.setStatus(MessageStatus.FAILED.getValue());
            messageRepository.save(message);
        }
    }
    
    @Override
    public Optional<TradeMessage> getMessageById(String messageId) {
        return messageRepository.findById(messageId);
    }
    
    @Override
    public Optional<TradeMessage> getMessageByTradeId(String tradeId) {
        return messageRepository.findByTradeId(tradeId);
    }
    
    @Override
    public List<TradeMessage> getAllMessages() {
        return messageRepository.findAll();
    }
    
    @Override
    public List<TradeMessage> getMessagesByStatus(String status) {
        return messageRepository.findByStatus(status);
    }
    
    @Override
    @Transactional
    public void updateMessageStatus(String messageId, String status) {
        Optional<TradeMessage> messageOpt = messageRepository.findById(messageId);
        if (messageOpt.isPresent()) {
            TradeMessage message = messageOpt.get();
            message.setStatus(status);
            messageRepository.save(message);
            log.info("Message status updated: {} -> {}", messageId, status);
        } else {
            log.error("Message not found: {}", messageId);
        }
    }
    
    @Override
    @Transactional
    public boolean rollbackMessage(String messageId) {
        try {
            Optional<TradeMessage> messageOpt = messageRepository.findById(messageId);
            if (messageOpt.isPresent()) {
                TradeMessage message = messageOpt.get();
                
                // 只有成功处理的消息才能回滚
                if (!MessageStatus.SUCCESS.getValue().equals(message.getStatus())) {
                    log.error("Message cannot be rolled back (status: {}): {}", message.getStatus(), messageId);
                    return false;
                }
                
                // 执行事务回滚
                boolean rollbackSuccess = transactionService.rollbackTransaction(message);
                
                if (rollbackSuccess) {
                    message.setStatus(MessageStatus.ROLLBACKED.getValue());
                    messageRepository.save(message);
                    log.info("Message rolled back successfully: {}", messageId);
                    return true;
                } else {
                    log.error("Message rollback failed: {}", messageId);
                    return false;
                }
            } else {
                log.error("Message not found: {}", messageId);
                return false;
            }
        } catch (Exception e) {
            log.error("Failed to rollback message: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean validateMessage(TradeMessage message) {
        try {
            // 验证消息签名
            return messageSecurityService.verifySignature(message);
        } catch (Exception e) {
            log.error("Message validation failed: {}", e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean isReplayAttack(TradeMessage message) {
        try {
            long currentTime = System.currentTimeMillis();
            long messageTime = message.getTimestamp();
            
            // 检查消息是否在时间窗口内
            if (currentTime - messageTime > REPLAY_WINDOW) {
                log.warn("Message expired ({}ms old): {}", currentTime - messageTime, message.getMessageId());
                return true;
            }
            
            // 检查是否存在相同时间戳和内容的消息
            List<TradeMessage> recentMessages = messageRepository.findMessagesAfterTimestamp(messageTime - REPLAY_WINDOW);
            for (TradeMessage recentMessage : recentMessages) {
                if (recentMessage.getTimestamp() == messageTime && 
                    recentMessage.getTradeId().equals(message.getTradeId()) &&
                    !recentMessage.getMessageId().equals(message.getMessageId())) {
                    return true;
                }
            }
            
            return false;
        } catch (Exception e) {
            log.error("Failed to check replay attack: {}", e.getMessage(), e);
            return true; // 出错时默认认为是重放攻击
        }
    }
    
    @Override
    public boolean processMessageTransaction(TradeMessage message) {
        return transactionService.processTransaction(message);
    }
}