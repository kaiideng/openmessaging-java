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

package io.openmessaging.government.producer;

import io.openmessaging.Future;
import io.openmessaging.KeyValue;
import io.openmessaging.producer.Producer;
import io.openmessaging.producer.SendResult;
import io.openmessaging.producer.TransactionStateCheckListener;
import io.openmessaging.interceptor.ProducerInterceptor;
import io.openmessaging.government.crypto.SM4Crypto;
import io.openmessaging.government.message.SecureMessage;
import io.openmessaging.government.message.SecureMessageFactory;
import io.openmessaging.government.message.DefaultSecureMessageFactory;
import io.openmessaging.government.security.MessageClassification;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 安全生产者的默认实现类
 * 包装原始Producer并添加安全相关功能，如消息加密、密级设置等
 */
public class DefaultSecureProducer implements SecureProducer {
    private final Producer originalProducer;
    private final SecureMessageFactory secureMessageFactory;
    private MessageClassification defaultClassification = MessageClassification.INTERNAL;
    private String departmentId;
    private String departmentName;
    private boolean encryptionEnabled = true;
    private SecretKey encryptionKey;

    /**
     * 使用原始Producer创建安全生产者
     *
     * @param originalProducer 原始Producer实例
     */
    public DefaultSecureProducer(Producer originalProducer) {
        this.originalProducer = originalProducer;
        this.secureMessageFactory = new DefaultSecureMessageFactory(originalProducer);
        try {
            this.encryptionKey = SM4Crypto.generateKey();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to generate SM4 encryption key", e);
        }
    }

    @Override
    public SendResult send(SecureMessage message) {
        SecureMessage processedMessage = processMessageBeforeSend(message);
        return originalProducer.send(processedMessage.getOriginalMessage());
    }

    @Override
    public Future<SendResult> sendAsync(SecureMessage message) {
        SecureMessage processedMessage = processMessageBeforeSend(message);
        return originalProducer.sendAsync(processedMessage.getOriginalMessage());
    }

    @Override
    public void sendOneway(SecureMessage message) {
        SecureMessage processedMessage = processMessageBeforeSend(message);
        originalProducer.sendOneway(processedMessage.getOriginalMessage());
    }

    @Override
    public void send(List<SecureMessage> messages) {
        List<io.openmessaging.message.Message> processedMessages = messages.stream()
                .map(this::processMessageBeforeSend)
                .map(SecureMessage::getOriginalMessage)
                .collect(Collectors.toList());
        originalProducer.send(processedMessages);
    }

    @Override
    public Future<SendResult> sendAsync(List<SecureMessage> messages) {
        List<io.openmessaging.message.Message> processedMessages = messages.stream()
                .map(this::processMessageBeforeSend)
                .map(SecureMessage::getOriginalMessage)
                .collect(Collectors.toList());
        return originalProducer.sendAsync(processedMessages);
    }

    @Override
    public void sendOneway(List<SecureMessage> messages) {
        List<io.openmessaging.message.Message> processedMessages = messages.stream()
                .map(this::processMessageBeforeSend)
                .map(SecureMessage::getOriginalMessage)
                .collect(Collectors.toList());
        originalProducer.sendOneway(processedMessages);
    }

    /**
     * 发送消息前处理，包括设置默认属性和加密
     *
     * @param message 原始安全消息
     * @return 处理后的安全消息
     */
    private SecureMessage processMessageBeforeSend(SecureMessage message) {
        // 设置默认密级
        if (message.getClassification() == null) {
            message.setClassification(defaultClassification);
        }

        // 设置发送方部门信息
        if (message.getSenderDepartmentId() == null && departmentId != null) {
            message.setSenderDepartmentId(departmentId);
        }
        if (message.getSenderDepartmentName() == null && departmentName != null) {
            message.setSenderDepartmentName(departmentName);
        }

        // 如果启用加密且消息未加密，则加密消息体
        if (encryptionEnabled && !message.isEncrypted()) {
            try {
                byte[] encryptedData = SM4Crypto.encryptCBC(message.getData(), encryptionKey);
                message.setData(encryptedData);
                message.setEncrypted(true);
            } catch (Exception e) {
                throw new RuntimeException("Failed to encrypt message", e);
            }
        }

        return message;
    }

    @Override
    public SecureProducer setDefaultClassification(MessageClassification classification) {
        if (classification != null) {
            this.defaultClassification = classification;
        }
        return this;
    }

    @Override
    public MessageClassification getDefaultClassification() {
        return defaultClassification;
    }

    @Override
    public SecureProducer setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
        return this;
    }

    @Override
    public String getDepartmentId() {
        return departmentId;
    }

    @Override
    public SecureProducer setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
        return this;
    }

    @Override
    public String getDepartmentName() {
        return departmentName;
    }

    @Override
    public SecureProducer enableEncryption() {
        this.encryptionEnabled = true;
        return this;
    }

    @Override
    public SecureProducer disableEncryption() {
        this.encryptionEnabled = false;
        return this;
    }

    @Override
    public boolean isEncryptionEnabled() {
        return encryptionEnabled;
    }

    // 以下是实现Producer接口的方法

    @Override
    public SendResult send(io.openmessaging.message.Message message) {
        SecureMessage secureMessage = secureMessageFactory.wrapMessage(message);
        return send(secureMessage);
    }

    @Override
    public Future<SendResult> sendAsync(io.openmessaging.message.Message message) {
        SecureMessage secureMessage = secureMessageFactory.wrapMessage(message);
        return sendAsync(secureMessage);
    }

    @Override
    public void sendOneway(io.openmessaging.message.Message message) {
        SecureMessage secureMessage = secureMessageFactory.wrapMessage(message);
        sendOneway(secureMessage);
    }

    @Override
    public void send(List<io.openmessaging.message.Message> messages) {
        List<SecureMessage> secureMessages = messages.stream()
                .map(secureMessageFactory::wrapMessage)
                .collect(Collectors.toList());
        send(secureMessages);
    }

    @Override
    public Future<SendResult> sendAsync(List<io.openmessaging.message.Message> messages) {
        List<SecureMessage> secureMessages = messages.stream()
                .map(secureMessageFactory::wrapMessage)
                .collect(Collectors.toList());
        return sendAsync(secureMessages);
    }

    @Override
    public void sendOneway(List<io.openmessaging.message.Message> messages) {
        List<SecureMessage> secureMessages = messages.stream()
                .map(secureMessageFactory::wrapMessage)
                .collect(Collectors.toList());
        sendOneway(secureMessages);
    }

    @Override
    public void addInterceptor(ProducerInterceptor interceptor) {
        originalProducer.addInterceptor(interceptor);
    }

    @Override
    public void removeInterceptor(ProducerInterceptor interceptor) {
        originalProducer.removeInterceptor(interceptor);
    }

    @Override
    public TransactionResult prepare(io.openmessaging.message.Message message) {
        SecureMessage secureMessage = secureMessageFactory.wrapMessage(message);
        SecureMessage processedMessage = processMessageBeforeSend(secureMessage);
        return originalProducer.prepare(processedMessage.getOriginalMessage());
    }

    // 以下是实现ServiceLifecycle接口的方法

    @Override
    public void startup() {
        originalProducer.startup();
    }

    @Override
    public void shutdown() {
        originalProducer.shutdown();
    }

    @Override
    public ServiceLifeState currentState() {
        return originalProducer.currentState();
    }

    // 以下是实现Client接口的方法

    @Override
    public KeyValue attributes() {
        return originalProducer.attributes();
    }

    @Override
    public String clientId() {
        return originalProducer.clientId();
    }

    // 以下是实现SecureMessageFactory接口的方法

    @Override
    public SecureMessage createMessage(String queueName, byte[] body) {
        return secureMessageFactory.createMessage(queueName, body);
    }

    @Override
    public SecureMessage createMessage(String queueName, byte[] body, MessageClassification classification) {
        return secureMessageFactory.createMessage(queueName, body, classification);
    }

    @Override
    public SecureMessage createMessage(String queueName, byte[] body, MessageClassification classification,
                                       String senderDepartmentId, String senderDepartmentName) {
        return secureMessageFactory.createMessage(queueName, body, classification, senderDepartmentId, senderDepartmentName);
    }

    @Override
    public SecureMessage createMessage(String queueName, byte[] body, MessageClassification classification,
                                       String senderDepartmentId, String senderDepartmentName,
                                       String receiverDepartmentId, String receiverDepartmentName) {
        return secureMessageFactory.createMessage(queueName, body, classification, senderDepartmentId, senderDepartmentName, receiverDepartmentId, receiverDepartmentName);
    }

    @Override
    public SecureMessage wrapMessage(io.openmessaging.message.Message message) {
        return secureMessageFactory.wrapMessage(message);
    }
}