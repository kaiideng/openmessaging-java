package io.openmessaging.industrial.message;

/**
 * 安全消息实体类，用于封装加密后的消息
 */
public class SecureMessage {

    /**
     * 原始消息ID
     */
    private String originalMessageId;

    /**
     * 加密后的消息内容（十六进制字符串）
     */
    private String encryptedContent;

    /**
     * 初始化向量（十六进制字符串）
     */
    private String iv;

    /**
     * 安全级别（绝密/机密/秘密）
     */
    private String securityLevel;

    /**
     * 加密算法
     */
    private String encryptionAlgorithm;

    /**
     * 加密模式
     */
    private String encryptionMode;

    /**
     * 发送方部门ID
     */
    private String senderDepartmentId;

    /**
     * 接收方部门ID
     */
    private String receiverDepartmentId;

    /**
     * 发送时间戳
     */
    private long sendTimestamp;

    /**
     * 接收时间戳
     */
    private long receiveTimestamp;

    /**
     * 获取原始消息ID
     * 
     * @return 原始消息ID
     */
    public String getOriginalMessageId() {
        return originalMessageId;
    }

    /**
     * 设置原始消息ID
     * 
     * @param originalMessageId 原始消息ID
     */
    public void setOriginalMessageId(String originalMessageId) {
        this.originalMessageId = originalMessageId;
    }

    /**
     * 获取加密后的消息内容
     * 
     * @return 加密后的消息内容（十六进制字符串）
     */
    public String getEncryptedContent() {
        return encryptedContent;
    }

    /**
     * 设置加密后的消息内容
     * 
     * @param encryptedContent 加密后的消息内容（十六进制字符串）
     */
    public void setEncryptedContent(String encryptedContent) {
        this.encryptedContent = encryptedContent;
    }

    /**
     * 获取初始化向量
     * 
     * @return 初始化向量（十六进制字符串）
     */
    public String getIv() {
        return iv;
    }

    /**
     * 设置初始化向量
     * 
     * @param iv 初始化向量（十六进制字符串）
     */
    public void setIv(String iv) {
        this.iv = iv;
    }

    /**
     * 获取安全级别
     * 
     * @return 安全级别（绝密/机密/秘密）
     */
    public String getSecurityLevel() {
        return securityLevel;
    }

    /**
     * 设置安全级别
     * 
     * @param securityLevel 安全级别（绝密/机密/秘密）
     */
    public void setSecurityLevel(String securityLevel) {
        this.securityLevel = securityLevel;
    }

    /**
     * 获取加密算法
     * 
     * @return 加密算法
     */
    public String getEncryptionAlgorithm() {
        return encryptionAlgorithm;
    }

    /**
     * 设置加密算法
     * 
     * @param encryptionAlgorithm 加密算法
     */
    public void setEncryptionAlgorithm(String encryptionAlgorithm) {
        this.encryptionAlgorithm = encryptionAlgorithm;
    }

    /**
     * 获取加密模式
     * 
     * @return 加密模式
     */
    public String getEncryptionMode() {
        return encryptionMode;
    }

    /**
     * 设置加密模式
     * 
     * @param encryptionMode 加密模式
     */
    public void setEncryptionMode(String encryptionMode) {
        this.encryptionMode = encryptionMode;
    }

    /**
     * 获取发送方部门ID
     * 
     * @return 发送方部门ID
     */
    public String getSenderDepartmentId() {
        return senderDepartmentId;
    }

    /**
     * 设置发送方部门ID
     * 
     * @param senderDepartmentId 发送方部门ID
     */
    public void setSenderDepartmentId(String senderDepartmentId) {
        this.senderDepartmentId = senderDepartmentId;
    }

    /**
     * 获取接收方部门ID
     * 
     * @return 接收方部门ID
     */
    public String getReceiverDepartmentId() {
        return receiverDepartmentId;
    }

    /**
     * 设置接收方部门ID
     * 
     * @param receiverDepartmentId 接收方部门ID
     */
    public void setReceiverDepartmentId(String receiverDepartmentId) {
        this.receiverDepartmentId = receiverDepartmentId;
    }

    /**
     * 获取发送时间戳
     * 
     * @return 发送时间戳
     */
    public long getSendTimestamp() {
        return sendTimestamp;
    }

    /**
     * 设置发送时间戳
     * 
     * @param sendTimestamp 发送时间戳
     */
    public void setSendTimestamp(long sendTimestamp) {
        this.sendTimestamp = sendTimestamp;
    }

    /**
     * 获取接收时间戳
     * 
     * @return 接收时间戳
     */
    public long getReceiveTimestamp() {
        return receiveTimestamp;
    }

    /**
     * 设置接收时间戳
     * 
     * @param receiveTimestamp 接收时间戳
     */
    public void setReceiveTimestamp(long receiveTimestamp) {
        this.receiveTimestamp = receiveTimestamp;
    }

    @Override
    public String toString() {
        return "SecureMessage{" +
                "originalMessageId='" + originalMessageId + '\'' +
                ", encryptedContent='" + encryptedContent + '\'' +
                ", iv='" + iv + '\'' +
                ", securityLevel='" + securityLevel + '\'' +
                ", encryptionAlgorithm='" + encryptionAlgorithm + '\'' +
                ", encryptionMode='" + encryptionMode + '\'' +
                ", senderDepartmentId='" + senderDepartmentId + '\'' +
                ", receiverDepartmentId='" + receiverDepartmentId + '\'' +
                ", sendTimestamp=" + sendTimestamp +
                ", receiveTimestamp=" + receiveTimestamp +
                '}';
    }
}
