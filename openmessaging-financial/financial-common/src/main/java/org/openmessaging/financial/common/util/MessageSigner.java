package org.openmessaging.financial.common.util;

import org.apache.commons.codec.digest.DigestUtils;
import org.openmessaging.financial.common.model.TransactionMessage;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * 消息签名工具类
 * 实现消息的防篡改和完整性校验
 */
public class MessageSigner {

    private static final String SIGNATURE_ALGORITHM = "SHA-256";
    private static final String SIGNATURE_KEY = "financial_transaction_secret_key_2024";

    /**
     * 为交易消息生成签名
     * @param message 交易消息
     * @return 签名字符串
     */
    public static String sign(TransactionMessage message) {
        try {
            String dataToSign = buildSignData(message);
            MessageDigest digest = MessageDigest.getInstance(SIGNATURE_ALGORITHM);
            byte[] hash = digest.digest((dataToSign + SIGNATURE_KEY).getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to generate signature", e);
        }
    }

    /**
     * 验证消息签名的有效性
     * @param message 交易消息
     * @return true if signature is valid, false otherwise
     */
    public static boolean verify(TransactionMessage message) {
        if (message.getSignature() == null || message.getSignature().isEmpty()) {
            return false;
        }

        String expectedSignature = sign(message);
        return expectedSignature.equals(message.getSignature());
    }

    /**
     * 构建用于签名的数据字符串
     * @param message 交易消息
     * @return 待签名数据
     */
    private static String buildSignData(TransactionMessage message) {
        StringBuilder sb = new StringBuilder();
        sb.append(message.getMessageId()).append("|")
          .append(message.getTransactionId()).append("|")
          .append(message.getTransactionType()).append("|")
          .append(message.getSenderId()).append("|")
          .append(message.getReceiverId()).append("|")
          .append(message.getAmount()).append("|")
          .append(message.getCurrency()).append("|")
          .append(message.getTimestamp()).append("|")
          .append(message.getNonce());
        return sb.toString();
    }

    /**
     * 生成防重放检查的唯一标识
     * @param message 交易消息
     * @return 唯一标识字符串
     */
    public static String generateReplayId(TransactionMessage message) {
        return DigestUtils.md5Hex(message.getSenderId() + "|" + message.getNonce() + "|" + message.getTimestamp());
    }
}