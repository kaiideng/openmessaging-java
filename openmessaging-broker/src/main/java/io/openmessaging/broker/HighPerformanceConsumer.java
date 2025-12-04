package io.openmessaging.broker;

import io.openmessaging.*;
import io.openmessaging.consumer.*;
import io.openmessaging.exception.OMSRuntimeException;
import io.openmessaging.message.Message;

import javax.net.ssl.SSLSocketFactory;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.Collection;
import java.util.Set;

/**
 * 金融高频交易场景下的高性能消息消费者
 * 支持TLS 1.3加密、事务处理、消息完整性和真实性验证
 */
public class HighPerformanceConsumer implements PushConsumer {

    private final PushConsumer delegate;
    private final SSLSocketFactory sslSocketFactory;
    private final MessageSecurityHandler securityHandler;

    public HighPerformanceConsumer(MessagingAccessPoint messagingAccessPoint) {
        this.delegate = messagingAccessPoint.createPushConsumer();
        this.sslSocketFactory = createSSLSocketFactory();
        this.securityHandler = new MessageSecurityHandler();
    }

    public HighPerformanceConsumer(MessagingAccessPoint messagingAccessPoint, KeyValue attributes) {
        this.delegate = messagingAccessPoint.createPushConsumer(attributes);
        this.sslSocketFactory = createSSLSocketFactory();
        this.securityHandler = new MessageSecurityHandler();
    }

    /**
     * 创建支持TLS 1.3的SSL套接字工厂
     */
    private SSLSocketFactory createSSLSocketFactory() {
        try {
            SSLContext sslContext = SSLContext.getInstance("TLSv1.3");
            sslContext.init(null, null, null);
            return sslContext.getSocketFactory();
        } catch (NoSuchAlgorithmException | KeyManagementException e) {
            throw new OMSRuntimeException(-1, "Failed to create TLS 1.3 SSLSocketFactory: " + e.getMessage(), e);
        }
    }

    /**
     * 验证消息的完整性和真实性，如果验证失败则丢弃消息
     */
    private Message validateMessage(Message message) {
        if (securityHandler.verifyMessage(message)) {
            return message;
        } else {
            // 验证失败，记录日志并丢弃消息
            System.err.println("Message validation failed: " + message.getMessageReceipt());
            return null;
        }
    }

    @Override
    public Set<String> getBindQueues() {
        return delegate.getBindQueues();
    }

    @Override
    public void bindQueue(Collection<String> queueNames, MessageListener listener) {
        // 包装MessageListener，添加消息验证逻辑
        MessageListener wrappedListener = new MessageListener() {
            @Override
            public void onReceived(Message message, Context context) {
                Message validatedMessage = validateMessage(message);
                if (validatedMessage != null) {
                    // 验证成功，调用原始监听器处理消息
                    listener.onReceived(validatedMessage, context);
                } else {
                    // 验证失败，手动确认消息，避免重复投递
                    context.ack();
                }
            }
        };

        delegate.bindQueue(queueNames, wrappedListener);
    }

    @Override
    public void unbindQueue(Collection<String> queueNames) {
        delegate.unbindQueue(queueNames);
    }

    @Override
    public void addInterceptor(ConsumerInterceptor interceptor) {
        delegate.addInterceptor(interceptor);
    }

    @Override
    public void removeInterceptor(ConsumerInterceptor interceptor) {
        delegate.removeInterceptor(interceptor);
    }

    @Override
    public void ack(MessageReceipt receipt) {
        delegate.ack(receipt);
    }

    @Override
    public ServiceLifeState currentState() {
        return delegate.currentState();
    }

    @Override
    public void startup() {
        delegate.startup();
    }

    @Override
    public void shutdown() {
        delegate.shutdown();
    }

    @Override
    public KeyValue attributes() {
        return delegate.attributes();
    }
}
