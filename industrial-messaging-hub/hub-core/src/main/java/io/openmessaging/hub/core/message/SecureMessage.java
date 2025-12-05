package io.openmessaging.hub.core.message;

import io.openmessaging.KeyValue;
import io.openmessaging.consumer.MessageReceipt;
import io.openmessaging.extension.ExtensionHeader;
import io.openmessaging.hub.core.security.SecurityLevel;
import io.openmessaging.hub.core.security.SM4Utils;
import io.openmessaging.message.Header;
import io.openmessaging.message.Message;

/**
 * 涉密消息包装类
 * 扩展OpenMessaging的Message接口，添加密级和加密功能
 */
public class SecureMessage implements Message {
    
    private final Message delegate;
    private final SecurityLevel securityLevel;
    private final byte[] encryptionKey;
    
    /**
     * 构造函数
     * @param delegate 原始消息
     * @param securityLevel 密级
     * @param encryptionKey 加密密钥
     */
    public SecureMessage(Message delegate, SecurityLevel securityLevel, byte[] encryptionKey) {
        this.delegate = delegate;
        this.securityLevel = securityLevel;
        this.encryptionKey = encryptionKey;
        
        // 将密级信息添加到消息属性中
        delegate.properties().put("securityLevel", securityLevel.getName());
    }
    
    /**
     * 获取密级
     * @return 密级
     */
    public SecurityLevel getSecurityLevel() {
        return securityLevel;
    }
    
    /**
     * 获取加密密钥
     * @return 加密密钥
     */
    public byte[] getEncryptionKey() {
        return encryptionKey;
    }
    
    /**
     * 加密消息体
     * @throws Exception 加密时发生的异常
     */
    public void encryptBody() throws Exception {
        byte[] originalData = delegate.getData();
        if (originalData != null && originalData.length > 0) {
            String encryptedData = SM4Utils.encrypt(originalData, encryptionKey);
            delegate.setData(encryptedData.getBytes("UTF-8"));
            delegate.properties().put("encrypted", true);
        }
    }
    
    /**
     * 解密消息体
     * @throws Exception 解密时发生的异常
     */
    public void decryptBody() throws Exception {
        Boolean encrypted = delegate.properties().getBoolean("encrypted");
        if (encrypted != null && encrypted) {
            String encryptedData = new String(delegate.getData(), "UTF-8");
            byte[] decryptedData = SM4Utils.decrypt(encryptedData, encryptionKey);
            delegate.setData(decryptedData);
            delegate.properties().put("encrypted", false);
        }
    }
    
    @Override
    public Header header() {
        return delegate.header();
    }
    
    @Override
    public ExtensionHeader extensionHeader() {
        return delegate.extensionHeader();
    }
    
    @Override
    public KeyValue properties() {
        return delegate.properties();
    }
    
    @Override
    public byte[] getData() {
        return delegate.getData();
    }
    
    @Override
    public void setData(byte[] data) {
        delegate.setData(data);
    }
    
    @Override
    public MessageReceipt getMessageReceipt() {
        return delegate.getMessageReceipt();
    }
}