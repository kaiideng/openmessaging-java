/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.openmessaging.government;

import io.openmessaging.MessagingAccessPoint;
import io.openmessaging.consumer.Consumer;
import io.openmessaging.consumer.PullConsumer;
import io.openmessaging.consumer.PushConsumer;
import io.openmessaging.producer.Producer;
import io.openmessaging.KeyValue;
import io.openmessaging.message.MessageFactory;
import io.openmessaging.government.consumer.SecureConsumer;
import io.openmessaging.government.consumer.DefaultSecureConsumer;
import io.openmessaging.government.producer.SecureProducer;
import io.openmessaging.government.producer.DefaultSecureProducer;
import io.openmessaging.government.message.SecureMessageFactory;
import io.openmessaging.government.message.DefaultSecureMessageFactory;
import io.openmessaging.government.security.MessageClassification;
import javax.crypto.SecretKey;
import io.openmessaging.government.crypto.SM4Crypto;
import java.security.NoSuchAlgorithmException;

/**
 * 安全消息接入点的默认实现类
 * 包装原始MessagingAccessPoint并添加安全相关功能
 */
public class DefaultSecureMessagingAccessPoint implements SecureMessagingAccessPoint {
    private final MessagingAccessPoint originalAccessPoint;
    private final SecureMessageFactory secureMessageFactory;
    private MessageClassification defaultClassification = MessageClassification.INTERNAL;
    private SecretKey globalEncryptionKey;
    private SecretKey globalDecryptionKey;
    private boolean globalEncryptionEnabled = true;
    private boolean globalPermissionCheckEnabled = true;
    private SecurePermissionValidator globalPermissionValidator;
    private SecureAccessLogListener globalAccessLogListener;

    /**
     * 使用原始MessagingAccessPoint创建安全消息接入点
     *
     * @param originalAccessPoint 原始MessagingAccessPoint实例
     */
    public DefaultSecureMessagingAccessPoint(MessagingAccessPoint originalAccessPoint) {
        this.originalAccessPoint = originalAccessPoint;
        this.secureMessageFactory = new DefaultSecureMessageFactory(originalAccessPoint.getMessageFactory());
        try {
            this.globalEncryptionKey = SM4Crypto.generateKey();
            this.globalDecryptionKey = this.globalEncryptionKey; // 默认加密和解密使用相同密钥
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to generate global SM4 encryption key", e);
        }
    }

    @Override
    public SecureProducer createSecureProducer() {
        Producer originalProducer = originalAccessPoint.createProducer();
        SecureProducer secureProducer = new DefaultSecureProducer(originalProducer);
        configureSecureProducer(secureProducer);
        return secureProducer;
    }

    @Override
    public SecureProducer createSecureProducer(MessageClassification defaultClassification) {
        SecureProducer secureProducer = createSecureProducer();
        secureProducer.setDefaultClassification(defaultClassification);
        return secureProducer;
    }

    @Override
    public SecureProducer createSecureProducer(String departmentId, String departmentName) {
        SecureProducer secureProducer = createSecureProducer();
        secureProducer.setDepartmentId(departmentId);
        secureProducer.setDepartmentName(departmentName);
        return secureProducer;
    }

    @Override
    public SecureProducer createSecureProducer(MessageClassification defaultClassification, String departmentId, String departmentName) {
        SecureProducer secureProducer = createSecureProducer(defaultClassification);
        secureProducer.setDepartmentId(departmentId);
        secureProducer.setDepartmentName(departmentName);
        return secureProducer;
    }

    @Override
    public SecureConsumer createSecureConsumer() {
        Consumer originalConsumer = originalAccessPoint.createConsumer();
        SecureConsumer secureConsumer = new DefaultSecureConsumer(originalConsumer);
        configureSecureConsumer(secureConsumer);
        return secureConsumer;
    }

    @Override
    public SecureConsumer createSecureConsumer(String departmentId, String departmentName) {
        SecureConsumer secureConsumer = createSecureConsumer();
        secureConsumer.setDepartmentId(departmentId);
        secureConsumer.setDepartmentName(departmentName);
        return secureConsumer;
    }

    @Override
    public SecureConsumer createSecureConsumer(String departmentId, String departmentName, MessageClassification maxAllowedClassification) {
        SecureConsumer secureConsumer = createSecureConsumer(departmentId, departmentName);
        secureConsumer.setMaxAllowedClassification(maxAllowedClassification);
        return secureConsumer;
    }

    @Override
    public SecureConsumer createSecurePullConsumer() {
        PullConsumer originalConsumer = originalAccessPoint.createPullConsumer();
        SecureConsumer secureConsumer = new DefaultSecureConsumer(originalConsumer);
        configureSecureConsumer(secureConsumer);
        return secureConsumer;
    }

    @Override
    public SecureConsumer createSecurePullConsumer(String departmentId, String departmentName) {
        SecureConsumer secureConsumer = createSecurePullConsumer();
        secureConsumer.setDepartmentId(departmentId);
        secureConsumer.setDepartmentName(departmentName);
        return secureConsumer;
    }

    @Override
    public SecureConsumer createSecurePushConsumer() {
        PushConsumer originalConsumer = originalAccessPoint.createPushConsumer();
        SecureConsumer secureConsumer = new DefaultSecureConsumer(originalConsumer);
        configureSecureConsumer(secureConsumer);
        return secureConsumer;
    }

    @Override
    public SecureConsumer createSecurePushConsumer(String departmentId, String departmentName) {
        SecureConsumer secureConsumer = createSecurePushConsumer();
        secureConsumer.setDepartmentId(departmentId);
        secureConsumer.setDepartmentName(departmentName);
        return secureConsumer;
    }

    /**
     * 配置安全生产者
     *
     * @param secureProducer 安全生产者实例
     */
    private void configureSecureProducer(SecureProducer secureProducer) {
        secureProducer.setDefaultClassification(defaultClassification);
        if (globalEncryptionKey != null) {
            // 注意：实际实现中需要设置解密密钥，但DefaultSecureProducer目前没有直接设置加密密钥的方法
            // 这里需要根据实际情况调整
        }
        if (globalEncryptionEnabled) {
            secureProducer.enableEncryption();
        } else {
            secureProducer.disableEncryption();
        }
    }

    /**
     * 配置安全消费者
     *
     * @param secureConsumer 安全消费者实例
     */
    private void configureSecureConsumer(SecureConsumer secureConsumer) {
        secureConsumer.setMaxAllowedClassification(MessageClassification.TOP_SECRET); // 默认允许接收最高密级
        if (globalDecryptionKey != null) {
            secureConsumer.setDecryptionKey(globalDecryptionKey);
        }
        if (globalEncryptionEnabled) {
            secureConsumer.enableDecryption();
        } else {
            secureConsumer.disableDecryption();
        }
        if (globalPermissionCheckEnabled) {
            secureConsumer.enablePermissionCheck();
        } else {
            secureConsumer.disablePermissionCheck();
        }
        if (globalPermissionValidator != null) {
            secureConsumer.registerPermissionValidator(new SecureConsumer.PermissionValidator() {
                @Override
                public boolean validatePermission(SecureConsumer consumer, io.openmessaging.government.message.SecureMessage message) {
                    return globalPermissionValidator.validateConsumerPermission(consumer, message);
                }

                @Override
                public void onPermissionDenied(SecureConsumer consumer, io.openmessaging.government.message.SecureMessage message, String reason) {
                    globalPermissionValidator.onPermissionDenied(consumer, message, reason);
                }
            });
        }
        if (globalAccessLogListener != null) {
            secureConsumer.registerAccessLogListener(new SecureConsumer.AccessLogListener() {
                @Override
                public void onAccessLog(SecureConsumer consumer, io.openmessaging.government.message.SecureMessage message, String action, String result) {
                    globalAccessLogListener.onConsumerReceive(consumer, message, result);
                }

                @Override
                public void onException(SecureConsumer consumer, io.openmessaging.government.message.SecureMessage message, String action, Exception exception) {
                    globalAccessLogListener.onException(consumer, message, action, exception);
                }
            });
        }
    }

    @Override
    public SecureMessageFactory getSecureMessageFactory() {
        return secureMessageFactory;
    }

    @Override
    public SecureMessagingAccessPoint setDefaultClassification(MessageClassification defaultClassification) {
        if (defaultClassification != null) {
            this.defaultClassification = defaultClassification;
        }
        return this;
    }

    @Override
    public MessageClassification getDefaultClassification() {
        return defaultClassification;
    }

    @Override
    public SecureMessagingAccessPoint setGlobalEncryptionKey(SecretKey encryptionKey) {
        this.globalEncryptionKey = encryptionKey;
        return this;
    }

    @Override
    public SecretKey getGlobalEncryptionKey() {
        return globalEncryptionKey;
    }

    @Override
    public SecureMessagingAccessPoint setGlobalDecryptionKey(SecretKey decryptionKey) {
        this.globalDecryptionKey = decryptionKey;
        return this;
    }

    @Override
    public SecretKey getGlobalDecryptionKey() {
        return globalDecryptionKey;
    }

    @Override
    public SecureMessagingAccessPoint enableGlobalEncryption() {
        this.globalEncryptionEnabled = true;
        return this;
    }

    @Override
    public SecureMessagingAccessPoint disableGlobalEncryption() {
        this.globalEncryptionEnabled = false;
        return this;
    }

    @Override
    public boolean isGlobalEncryptionEnabled() {
        return globalEncryptionEnabled;
    }

    @Override
    public SecureMessagingAccessPoint enableGlobalPermissionCheck() {
        this.globalPermissionCheckEnabled = true;
        return this;
    }

    @Override
    public SecureMessagingAccessPoint disableGlobalPermissionCheck() {
        this.globalPermissionCheckEnabled = false;
        return this;
    }

    @Override
    public boolean isGlobalPermissionCheckEnabled() {
        return globalPermissionCheckEnabled;
    }

    @Override
    public SecureMessagingAccessPoint registerGlobalPermissionValidator(SecurePermissionValidator permissionValidator) {
        this.globalPermissionValidator = permissionValidator;
        return this;
    }

    @Override
    public SecureMessagingAccessPoint registerGlobalAccessLogListener(SecureAccessLogListener accessLogListener) {
        this.globalAccessLogListener = accessLogListener;
        return this;
    }

    // 以下是实现MessagingAccessPoint接口的方法

    @Override
    public String version() {
        return originalAccessPoint.version();
    }

    @Override
    public KeyValue attributes() {
        return originalAccessPoint.attributes();
    }

    @Override
    public SecureProducer createProducer() {
        return createSecureProducer();
    }

    @Override
    public SecureConsumer createConsumer() {
        return createSecureConsumer();
    }

    @Override
    public SecureConsumer createPullConsumer() {
        return createSecurePullConsumer();
    }

    @Override
    public SecureConsumer createPushConsumer() {
        return createSecurePushConsumer();
    }

    @Override
    public MessageFactory getMessageFactory() {
        return secureMessageFactory;
    }

    @Override
    public void addInterceptor(io.openmessaging.interceptor.MessagingAccessPointInterceptor interceptor) {
        originalAccessPoint.addInterceptor(interceptor);
    }

    @Override
    public void removeInterceptor(io.openmessaging.interceptor.MessagingAccessPointInterceptor interceptor) {
        originalAccessPoint.removeInterceptor(interceptor);
    }

    @Override
    public io.openmessaging.transaction.TransactionStateCheckListener createTransactionStateCheckListener() {
        return originalAccessPoint.createTransactionStateCheckListener();
    }

    @Override
    public io.openmessaging.resource.ResourceManager getResourceManager() {
        return originalAccessPoint.getResourceManager();
    }

    // 以下是实现ServiceLifecycle接口的方法

    @Override
    public void startup() {
        originalAccessPoint.startup();
    }

    @Override
    public void shutdown() {
        originalAccessPoint.shutdown();
    }

    @Override
    public ServiceLifeState currentState() {
        return originalAccessPoint.currentState();
    }
}