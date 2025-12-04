package com.finance.messaging.core.service;

import com.finance.messaging.core.model.TradeMessage;

import java.util.List;
import java.util.Optional;

/**
 * 消息服务接口
 * 定义消息处理的核心方法
 */
public interface MessageService {
    
    /**
     * 发送消息
     */
    String sendMessage(TradeMessage message);
    
    /**
     * 接收消息
     */
    void receiveMessage(TradeMessage message);
    
    /**
     * 根据消息ID查询消息
     */
    Optional<TradeMessage> getMessageById(String messageId);
    
    /**
     * 根据交易ID查询消息
     */
    Optional<TradeMessage> getMessageByTradeId(String tradeId);
    
    /**
     * 查询所有消息
     */
    List<TradeMessage> getAllMessages();
    
    /**
     * 根据状态查询消息
     */
    List<TradeMessage> getMessagesByStatus(String status);
    
    /**
     * 更新消息状态
     */
    void updateMessageStatus(String messageId, String status);
    
    /**
     * 回滚消息
     */
    boolean rollbackMessage(String messageId);
    
    /**
     * 验证消息的完整性和真实性
     */
    boolean validateMessage(TradeMessage message);
    
    /**
     * 检查消息是否为重放攻击
     */
    boolean isReplayAttack(TradeMessage message);
    
    /**
     * 处理消息事务
     */
    boolean processMessageTransaction(TradeMessage message);
}