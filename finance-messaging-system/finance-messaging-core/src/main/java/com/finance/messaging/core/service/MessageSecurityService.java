package com.finance.messaging.core.service;

import com.finance.messaging.core.model.TradeMessage;

/**
 * 消息安全服务接口
 * 提供消息签名、验证等安全功能
 */
public interface MessageSecurityService {
    
    /**
     * 生成消息签名
     */
    String generateSignature(TradeMessage message);
    
    /**
     * 验证消息签名
     */
    boolean verifySignature(TradeMessage message);
    
    /**
     * 加密消息内容
     */
    String encryptMessage(String content);
    
    /**
     * 解密消息内容
     */
    String decryptMessage(String encryptedContent);
}