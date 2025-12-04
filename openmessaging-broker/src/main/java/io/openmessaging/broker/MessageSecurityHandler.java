package io.openmessaging.broker;

import io.openmessaging.KeyValue;
import io.openmessaging.message.Message;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 消息安全处理器，实现消息的加密、签名、防重放和防篡改机制
 */
public class MessageSecurityHandler {

    // 加密算法：AES-256
    private static final String ENCRYPTION_ALGORITHM = "AES";
    private static final int AES_KEY_SIZE = 256;

    // 签名算法：HMAC-SHA256
    private static final String SIGNATURE_ALGORITHM = "HmacSHA256";

    // 防重放ID缓存，保留最近5分钟的ID
    private static final long REPLAY_CACHE_EXPIRY = 5 * 60 * 1000; // 5分钟
    private final Map<String, Long> replayCache = new ConcurrentHashMap<>();

    // 加密密钥
    private final SecretKey encryptionKey;

    // 签名密钥
    private final SecretKey signatureKey;

    public MessageSecurityHandler() {
        this.encryptionKey = generateAESKey();
        this.signatureKey = generateAESKey();

        // 启动缓存清理线程
        startCacheCleanupThread();
    }

    public MessageSecurityHandler(SecretKey encryptionKey, SecretKey signatureKey) {
        this.encryptionKey = encryptionKey;
        this.signatureKey = signatureKey;

        // 启动缓存清理线程
        startCacheCleanupThread();
    }

    /**
     * 生成AES密钥
     */
    private SecretKey generateAESKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance(ENCRYPTION_ALGORITHM);
            keyGenerator.init(AES_KEY_SIZE, new SecureRandom());
            return keyGenerator.generateKey();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to generate AES key: " + e.getMessage(), e);
        }
    }

    /**
     * 生成唯一消息ID，用于防重放
     */
    public String generateUniqueId() {
        // 使用UUID结合时间戳生成唯一ID
        String uuid = java.util.UUID.randomUUID().toString();
        long timestamp = System.currentTimeMillis();
        return timestamp + "-" + uuid;
    }

    /**
     * 检查消息ID是否已存在（防重放）
     */
    public boolean isDuplicateId(String messageId) {
        if (replayCache.containsKey(messageId)) {
            return true;
        }

        // 添加到缓存
        replayCache.put(messageId, System.currentTimeMillis());
        return false;
    }

    /**
     * 对消息进行签名，防止篡改
     */
    public String signMessage(Message message) {
        try {
            Mac mac = Mac.getInstance(SIGNATURE_ALGORITHM);
            mac.init(new SecretKeySpec(signatureKey.getEncoded(), SIGNATURE_ALGORITHM));

            // 构建签名数据：消息ID + 消息体
            String messageId = message.properties().getString("MESSAGE_ID");
            byte[] body = message.getData();

            byte[] signData = new byte[messageId.getBytes().length + body.length];
            System.arraycopy(messageId.getBytes(), 0, signData, 0, messageId.getBytes().length);
            System.arraycopy(body, 0, signData, messageId.getBytes().length, body.length);

            // 生成签名
            byte[] signatureBytes = mac.doFinal(signData);
            return Base64.getEncoder().encodeToString(signatureBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to sign message: " + e.getMessage(), e);
        }
    }

    /**
     * 验证消息签名（防篡改）
     */
    public boolean verifySignature(Message message, String signature) {
        try {
            Mac mac = Mac.getInstance(SIGNATURE_ALGORITHM);
            mac.init(new SecretKeySpec(signatureKey.getEncoded(), SIGNATURE_ALGORITHM));

            // 构建签名数据：消息ID + 消息体
            String messageId = message.properties().getString("MESSAGE_ID");
            byte[] body = message.getData();

            byte[] signData = new byte[messageId.getBytes().length + body.length];
            System.arraycopy(messageId.getBytes(), 0, signData, 0, messageId.getBytes().length);
            System.arraycopy(body, 0, signData, messageId.getBytes().length, body.length);

            // 验证签名
            byte[] expectedSignatureBytes = mac.doFinal(signData);
            byte[] actualSignatureBytes = Base64.getDecoder().decode(signature);

            // 比较两个签名数组是否相等
            if (expectedSignatureBytes.length != actualSignatureBytes.length) {
                return false;
            }
            for (int i = 0; i < expectedSignatureBytes.length; i++) {
                if (expectedSignatureBytes[i] != actualSignatureBytes[i]) {
                    return false;
                }
            }
            return true;
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to verify message signature: " + e.getMessage(), e);
        }
    }

    /**
     * 对数据进行加密
     */
    public byte[] encryptData(byte[] data) {
        try {
            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, encryptionKey);
            return cipher.doFinal(data);
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt data: " + e.getMessage(), e);
        }
    }

    /**
     * 对数据进行解密
     */
    public byte[] decryptData(byte[] encryptedData) {
        try {
            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, encryptionKey);
            return cipher.doFinal(encryptedData);
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt data: " + e.getMessage(), e);
        }
    }

    /**
     * 启动缓存清理线程，定期清理过期的防重放ID
     */
    private void startCacheCleanupThread() {
        Thread cleanupThread = new Thread(() -> {
            while (true) {
                try {
                    // 每1分钟清理一次缓存
                    Thread.sleep(60 * 1000);

                    long currentTime = System.currentTimeMillis();
                    replayCache.entrySet().removeIf(entry -> 
                            currentTime - entry.getValue() > REPLAY_CACHE_EXPIRY);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        cleanupThread.setDaemon(true);
        cleanupThread.start();
    }
}
