package io.openmessaging.hub.core.producer;

import io.openmessaging.Future;
import io.openmessaging.KeyValue;
import io.openmessaging.Message;
import io.openmessaging.Producer;
import io.openmessaging.SendResult;
import io.openmessaging.hub.core.message.SecureMessage;
import io.openmessaging.hub.core.security.SecurityLevel;

/**
 * 涉密消息生产者包装类
 * 扩展OpenMessaging的Producer接口，添加加密功能
 */
public class SecureProducer implements Producer {
    
    private final Producer delegate;
    private final SecurityLevel defaultSecurityLevel;
    private final byte[] defaultEncryptionKey;
    
    /**
     * 构造函数
     * @param delegate 原始生产者
     * @param defaultSecurityLevel 默认密级
     * @param defaultEncryptionKey 默认加密密钥
     */
    public SecureProducer(Producer delegate, SecurityLevel defaultSecurityLevel, byte[] defaultEncryptionKey) {
        this.delegate = delegate;
        this.defaultSecurityLevel = defaultSecurityLevel;
        this.defaultEncryptionKey = defaultEncryptionKey;
    }
    
    /**
     * 发送涉密消息
     * @param message 原始消息
     * @param securityLevel 密级
     * @param encryptionKey 加密密钥
     * @return 发送结果
     */
    public SendResult send(Message message, SecurityLevel securityLevel, byte[] encryptionKey) {
        try {
            SecureMessage secureMessage = new SecureMessage(message, securityLevel, encryptionKey);
            secureMessage.encryptBody();
            return delegate.send(secureMessage);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send secure message", e);
        }
    }
    
    /**
     * 发送涉密消息（使用默认密级和密钥）
     * @param message 原始消息
     * @return 发送结果
     */
    public SendResult send(Message message) {
        return send(message, defaultSecurityLevel, defaultEncryptionKey);
    }
    
    @Override
    public Future<SendResult> sendAsync(Message message) {
        try {
            SecureMessage secureMessage = new SecureMessage(message, defaultSecurityLevel, defaultEncryptionKey);
            secureMessage.encryptBody();
            return delegate.sendAsync(secureMessage);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send secure message asynchronously", e);
        }
    }
    
    @Override
    public void sendOneway(Message message) {
        try {
            SecureMessage secureMessage = new SecureMessage(message, defaultSecurityLevel, defaultEncryptionKey);
            secureMessage.encryptBody();
            delegate.sendOneway(secureMessage);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send secure message oneway", e);
        }
    }
    
    @Override
    public void start() {
        delegate.start();
    }
    
    @Override
    public void shutdown() {
        delegate.shutdown();
    }
    
    @Override
    public String getName() {
        return delegate.getName();
    }
    
    @Override
    public KeyValue properties() {
        return delegate.properties();
    }
}