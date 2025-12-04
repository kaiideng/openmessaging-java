package com.finance.messaging.core.service.impl;

import com.finance.messaging.core.model.TradeMessage;
import com.finance.messaging.core.service.MessageSecurityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * 消息安全服务实现类
 * 使用SHA-256算法进行消息签名和验证
 */
@Slf4j
@Service
public class MessageSecurityServiceImpl implements MessageSecurityService {
    
    // 签名密钥（实际应用中应从配置文件读取）
    private static final String SIGNATURE_KEY = "finance_messaging_system_2024_secure_key";
    
    @Override
    public String generateSignature(TradeMessage message) {
        try {
            // 构建签名内容
            String signatureContent = buildSignatureContent(message);
            
            // 使用SHA-256算法生成签名
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((signatureContent + SIGNATURE_KEY).getBytes());
            
            // 返回Base64编码的签名
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("Failed to generate signature: {}", e.getMessage(), e);
            throw new RuntimeException("Signature generation failed", e);
        }
    }
    
    @Override
    public boolean verifySignature(TradeMessage message) {
        try {
            if (message.getSignature() == null || message.getSignature().isEmpty()) {
                log.error("Message signature is missing");
                return false;
            }
            
            // 重新生成签名并与消息中的签名比较
            String generatedSignature = generateSignature(message);
            return generatedSignature.equals(message.getSignature());
        } catch (Exception e) {
            log.error("Failed to verify signature: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public String encryptMessage(String content) {
        // 实际应用中应使用更安全的加密算法（如AES）
        // 这里简化处理，返回Base64编码
        return Base64.getEncoder().encodeToString(content.getBytes());
    }
    
    @Override
    public String decryptMessage(String encryptedContent) {
        // 实际应用中应使用更安全的解密算法（如AES）
        // 这里简化处理，解码Base64
        return new String(Base64.getDecoder().decode(encryptedContent));
    }
    
    /**
     * 构建签名内容
     */
    private String buildSignatureContent(TradeMessage message) {
        StringBuilder content = new StringBuilder();
        content.append(message.getTradeId()).append("|")
               .append(message.getTradeType()).append("|")
               .append(message.getStockCode()).append("|")
               .append(message.getQuantity()).append("|")
               .append(message.getPrice()).append("|")
               .append(message.getAmount()).append("|")
               .append(message.getBuyerId()).append("|")
               .append(message.getSellerId()).append("|")
               .append(message.getTimestamp()).append("|")
               .append(message.getVersion());
        return content.toString();
    }
}