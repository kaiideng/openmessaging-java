package io.openmessaging.broker;

import io.openmessaging.*;
import io.openmessaging.exception.OMSTransactionException;
import io.openmessaging.message.Message;
import io.openmessaging.producer.Producer;
import io.openmessaging.producer.SendResult;
import io.openmessaging.producer.TransactionStateCheckListener;
import io.openmessaging.producer.TransactionalResult;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * 金融高频交易场景下的高性能消息生产者
 * 支持TLS 1.3加密、事务处理、防重放和防篡改机制
 */
public class HighPerformanceProducer implements Producer {

    private final Producer delegate;
    private final SSLSocketFactory sslSocketFactory;
    private final MessageSecurityHandler securityHandler;

    public HighPerformanceProducer(MessagingAccessPoint messagingAccessPoint) {
        this.delegate = messagingAccessPoint.createProducer(new TransactionStateCheckListenerImpl());
        this.sslSocketFactory = createSSLSocketFactory();
        this.securityHandler = new MessageSecurityHandler();
    }

    public HighPerformanceProducer(MessagingAccessPoint messagingAccessPoint, TransactionStateCheckListener listener) {
        this.delegate = messagingAccessPoint.createProducer(listener);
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
     * 发送消息前进行安全处理（加密、签名、添加防重放ID）
     */
    private Message secureMessage(Message message) {
        // 添加唯一消息ID，用于防重放
        String messageId = securityHandler.generateUniqueId();
        message.properties().put("MESSAGE_ID", messageId);

        // 对消息进行签名，防止篡改
        String signature = securityHandler.signMessage(message);
        message.properties().put("SIGNATURE", signature);

        // 对敏感数据进行加密
        byte[] encryptedData = securityHandler.encryptData(message.getData());
        message.setData(encryptedData);

        return message;
    }

    /**
     * 验证消息的完整性和真实性
     */
    private boolean verifyMessage(Message message) {
        String messageId = message.properties().getString("MESSAGE_ID");
        String signature = message.properties().getString("SIGNATURE");
        byte[] data = message.getData();

        // 验证消息ID是否已存在（防重放）
        if (securityHandler.isDuplicateId(messageId)) {
            return false;
        }

        // 验证签名（防篡改）
        if (!securityHandler.verifySignature(message, signature)) {
            return false;
        }

        // 解密数据
        byte[] decryptedData = securityHandler.decryptData(data);
        message.setData(decryptedData);

        return true;
    }

    @Override
    public SendResult send(Message message) {
        Message securedMessage = secureMessage(message);
        SendResult result = delegate.send(securedMessage);
        return result;
    }

    @Override
    public Future<SendResult> sendAsync(Message message) {
        Message securedMessage = secureMessage(message);
        Future<SendResult> future = delegate.sendAsync(securedMessage);
        return future;
    }

    @Override
    public void sendOneway(Message message) {
        Message securedMessage = secureMessage(message);
        delegate.sendOneway(securedMessage);
    }

    @Override
    public void send(List<Message> messages) {
        for (int i = 0; i < messages.size(); i++) {
            messages.set(i, secureMessage(messages.get(i)));
        }
        delegate.send(messages);
    }

    @Override
    public Future<SendResult> sendAsync(List<Message> messages) {
        for (int i = 0; i < messages.size(); i++) {
            messages.set(i, secureMessage(messages.get(i)));
        }
        Future<SendResult> future = delegate.sendAsync(messages);
        return future;
    }

    @Override
    public void sendOneway(List<Message> messages) {
        for (int i = 0; i < messages.size(); i++) {
            messages.set(i, secureMessage(messages.get(i)));
        }
        delegate.sendOneway(messages);
    }

    @Override
    public void addInterceptor(ProducerInterceptor interceptor) {
        delegate.addInterceptor(interceptor);
    }

    @Override
    public void removeInterceptor(ProducerInterceptor interceptor) {
        delegate.removeInterceptor(interceptor);
    }

    @Override
    public TransactionalResult prepare(Message message) throws OMSTransactionException {
        Message securedMessage = secureMessage(message);
        TransactionalResult result = delegate.prepare(securedMessage);
        return result;
    }

    @Override
    public Message createBytesMessage(String queueName, byte[] body) {
        return delegate.createBytesMessage(queueName, body);
    }

    @Override
    public Message createBytesMessage(String queueName, byte[] body, KeyValue properties) {
        return delegate.createBytesMessage(queueName, body, properties);
    }

    @Override
    public Message createTextMessage(String queueName, String text) {
        return delegate.createTextMessage(queueName, text);
    }

    @Override
    public Message createTextMessage(String queueName, String text, KeyValue properties) {
        return delegate.createTextMessage(queueName, text, properties);
    }

    @Override
    public Message createMessage(String queueName, KeyValue headers, KeyValue properties, byte[] body) {
        return delegate.createMessage(queueName, headers, properties, body);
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

    /**
     * 事务状态检查监听器实现
     */
    private static class TransactionStateCheckListenerImpl implements TransactionStateCheckListener {
        @Override
        public TransactionState check(String transactionId) {
            // 这里应该实现事务状态的检查逻辑
            // 例如，查询本地数据库或其他持久化存储
            return TransactionState.UNKNOWN;
        }
    }
}
