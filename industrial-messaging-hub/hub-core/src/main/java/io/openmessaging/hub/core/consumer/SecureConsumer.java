package io.openmessaging.hub.core.consumer;

import io.openmessaging.KeyValue;
import io.openmessaging.Message;
import io.openmessaging.MessageListener;
import io.openmessaging.PushConsumer;
import io.openmessaging.hub.core.message.SecureMessage;
import io.openmessaging.hub.core.security.SecurityLevel;

/**
 * 涉密消息消费者包装类
 * 扩展OpenMessaging的PushConsumer接口，添加解密功能
 */
public class SecureConsumer implements PushConsumer {
    
    private final PushConsumer delegate;
    private final byte[] decryptionKey;
    
    /**
     * 构造函数
     * @param delegate 原始消费者
     * @param decryptionKey 解密密钥
     */
    public SecureConsumer(PushConsumer delegate, byte[] decryptionKey) {
        this.delegate = delegate;
        this.decryptionKey = decryptionKey;
    }
    
    /**
     * 绑定队列并设置涉密消息监听器
     * @param queueName 队列名称
     * @param listener 涉密消息监听器
     */
    public void bindQueue(String queueName, final SecureMessageListener listener) {
        delegate.bindQueue(queueName, new MessageListener() {
            @Override
            public void onReceived(Message message, Context context) {
                try {
                    // 解析密级信息
                    String securityLevelName = message.properties().getString("securityLevel");
                    SecurityLevel securityLevel = SecurityLevel.fromName(securityLevelName);
                    
                    // 创建涉密消息并解密
                    SecureMessage secureMessage = new SecureMessage(message, securityLevel, decryptionKey);
                    secureMessage.decryptBody();
                    
                    // 调用监听器处理解密后的消息
                    listener.onReceived(secureMessage, context);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to process secure message", e);
                }
            }
        });
    }
    
    @Override
    public void bindQueue(String queueName, MessageListener listener) {
        bindQueue(queueName, new SecureMessageListener() {
            @Override
            public void onReceived(SecureMessage message, Context context) {
                listener.onReceived(message, context);
            }
        });
    }
    
    @Override
    public void unbindQueue(String queueName) {
        delegate.unbindQueue(queueName);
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
    
    /**
     * 涉密消息监听器接口
     */
    public interface SecureMessageListener {
        void onReceived(SecureMessage message, Context context);
    }
}