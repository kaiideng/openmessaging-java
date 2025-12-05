package io.openmessaging.industrial.message;

import io.openmessaging.message.Message;
import io.openmessaging.industrial.encryption.MessageEncryptionService;

import java.util.HashMap;
import java.util.Map;

/**
 * 消息分级服务类，负责根据消息的安全级别进行不同的处理
 */
public class MessageClassificationService {

    private final MessageEncryptionService encryptionService;

    /**
     * 安全级别配置映射，存储不同安全级别的处理配置
     */
    private final Map<SecurityLevel, ClassificationConfig> classificationConfigMap;

    /**
     * 构造函数
     * 
     * @param encryptionService 消息加密服务
     */
    public MessageClassificationService(MessageEncryptionService encryptionService) {
        this.encryptionService = encryptionService;
        this.classificationConfigMap = new HashMap<>();
        initializeClassificationConfig();
    }

    /**
     * 初始化不同安全级别的处理配置
     */
    private void initializeClassificationConfig() {
        // 绝密级消息配置
        ClassificationConfig topSecretConfig = new ClassificationConfig();
        topSecretConfig.setEncryptionRequired(true);
        topSecretConfig.setEncryptionKeyRotationInterval(86400000); // 24小时
        topSecretConfig.setTransmissionChannel("secure_channel_1");
        topSecretConfig.setMaxTransmissionDelay(50); // 50毫秒
        topSecretConfig.setAuditRequired(true);
        topSecretConfig.setAuditDetailLevel(AuditDetailLevel.FULL);
        classificationConfigMap.put(SecurityLevel.TOP_SECRET, topSecretConfig);

        // 机密级消息配置
        ClassificationConfig secretConfig = new ClassificationConfig();
        secretConfig.setEncryptionRequired(true);
        secretConfig.setEncryptionKeyRotationInterval(604800000); // 7天
        secretConfig.setTransmissionChannel("secure_channel_2");
        secretConfig.setMaxTransmissionDelay(80); // 80毫秒
        secretConfig.setAuditRequired(true);
        secretConfig.setAuditDetailLevel(AuditDetailLevel.MEDIUM);
        classificationConfigMap.put(SecurityLevel.SECRET, secretConfig);

        // 秘密级消息配置
        ClassificationConfig confidentialConfig = new ClassificationConfig();
        confidentialConfig.setEncryptionRequired(true);
        confidentialConfig.setEncryptionKeyRotationInterval(2592000000L); // 30天
        confidentialConfig.setTransmissionChannel("secure_channel_3");
        confidentialConfig.setMaxTransmissionDelay(100); // 100毫秒
        confidentialConfig.setAuditRequired(true);
        confidentialConfig.setAuditDetailLevel(AuditDetailLevel.BASIC);
        classificationConfigMap.put(SecurityLevel.CONFIDENTIAL, confidentialConfig);
    }

    /**
     * 处理消息分级，根据安全级别进行相应的处理
     * 
     * @param message 原始消息
     * @param securityLevel 安全级别
     * @param senderDepartmentId 发送方部门ID
     * @param receiverDepartmentId 接收方部门ID
     * @return 处理后的安全消息
     * @throws Exception 处理过程中可能出现的异常
     */
    public SecureMessage processMessageClassification(Message message, 
                                                          SecurityLevel securityLevel, 
                                                          String senderDepartmentId, 
                                                          String receiverDepartmentId) throws Exception {
        if (message == null) {
            throw new IllegalArgumentException("原始消息不能为空");
        }

        if (securityLevel == null) {
            throw new IllegalArgumentException("安全级别不能为空");
        }

        if (senderDepartmentId == null || senderDepartmentId.isEmpty()) {
            throw new IllegalArgumentException("发送方部门ID不能为空");
        }

        if (receiverDepartmentId == null || receiverDepartmentId.isEmpty()) {
            throw new IllegalArgumentException("接收方部门ID不能为空");
        }

        // 获取安全级别对应的配置
        ClassificationConfig config = classificationConfigMap.get(securityLevel);
        if (config == null) {
            throw new IllegalArgumentException("不支持的安全级别：" + securityLevel);
        }

        // 根据配置进行加密
        SecureMessage secureMessage = null;
        if (config.isEncryptionRequired()) {
            secureMessage = encryptionService.encryptMessage(message, securityLevel.getDescription());
        }

        // 设置安全消息的其他属性
        if (secureMessage != null) {
            secureMessage.setSenderDepartmentId(senderDepartmentId);
            secureMessage.setReceiverDepartmentId(receiverDepartmentId);
            secureMessage.setSendTimestamp(System.currentTimeMillis());
        }

        return secureMessage;
    }

    /**
     * 获取安全级别对应的配置
     * 
     * @param securityLevel 安全级别
     * @return 安全级别对应的配置，如果找不到则返回null
     */
    public ClassificationConfig getClassificationConfig(SecurityLevel securityLevel) {
        return classificationConfigMap.get(securityLevel);
    }

    /**
     * 分类配置内部类
     */
    public static class ClassificationConfig {
        private boolean encryptionRequired;
        private long encryptionKeyRotationInterval;
        private String transmissionChannel;
        private int maxTransmissionDelay;
        private boolean auditRequired;
        private AuditDetailLevel auditDetailLevel;

        // getter和setter方法
        public boolean isEncryptionRequired() {
            return encryptionRequired;
        }

        public void setEncryptionRequired(boolean encryptionRequired) {
            this.encryptionRequired = encryptionRequired;
        }

        public long getEncryptionKeyRotationInterval() {
            return encryptionKeyRotationInterval;
        }

        public void setEncryptionKeyRotationInterval(long encryptionKeyRotationInterval) {
            this.encryptionKeyRotationInterval = encryptionKeyRotationInterval;
        }

        public String getTransmissionChannel() {
            return transmissionChannel;
        }

        public void setTransmissionChannel(String transmissionChannel) {
            this.transmissionChannel = transmissionChannel;
        }

        public int getMaxTransmissionDelay() {
            return maxTransmissionDelay;
        }

        public void setMaxTransmissionDelay(int maxTransmissionDelay) {
            this.maxTransmissionDelay = maxTransmissionDelay;
        }

        public boolean isAuditRequired() {
            return auditRequired;
        }

        public void setAuditRequired(boolean auditRequired) {
            this.auditRequired = auditRequired;
        }

        public AuditDetailLevel getAuditDetailLevel() {
            return auditDetailLevel;
        }

        public void setAuditDetailLevel(AuditDetailLevel auditDetailLevel) {
            this.auditDetailLevel = auditDetailLevel;
        }
    }

    /**
     * 审计详细级别枚举
     */
    public enum AuditDetailLevel {
        BASIC,   // 基本审计
        MEDIUM,  // 中等审计
        FULL     // 完整审计
    }
}
