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

package io.openmessaging.government.consumer;

import io.openmessaging.consumer.Consumer;
import io.openmessaging.consumer.PullConsumer;
import io.openmessaging.consumer.PushConsumer;
import io.openmessaging.consumer.MessageListener;
import io.openmessaging.interceptor.ConsumerInterceptor;
import io.openmessaging.KeyValue;
import io.openmessaging.message.MessageReceipt;
import io.openmessaging.government.crypto.SM4Crypto;
import io.openmessaging.government.message.SecureMessage;
import io.openmessaging.government.message.DefaultSecureMessage;
import io.openmessaging.government.security.MessageClassification;
import javax.crypto.SecretKey;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * 安全消费者的默认实现类
 * 包装原始Consumer并添加安全相关功能，如消息解密、权限校验、密级过滤等
 */
public class DefaultSecureConsumer implements SecureConsumer {
    private final Consumer originalConsumer;
    private String departmentId;
    private String departmentName;
    private MessageClassification maxAllowedClassification = MessageClassification.TOP_SECRET;
    private boolean decryptionEnabled = true;
    private SecretKey decryptionKey;
    private boolean permissionCheckEnabled = true;
    private PermissionValidator permissionValidator;
    private AccessLogListener accessLogListener;

    /**
     * 使用原始Consumer创建安全消费者
     *
     * @param originalConsumer 原始Consumer实例
     */
    public DefaultSecureConsumer(Consumer originalConsumer) {
        this.originalConsumer = originalConsumer;
    }

    @Override
    public SecureMessage receive(long timeout) {
        io.openmessaging.message.Message message = originalConsumer.receive(timeout);
        if (message == null) {
            return null;
        }

        SecureMessage secureMessage = new DefaultSecureMessage(message);
        return processMessageAfterReceive(secureMessage, "receive");
    }

    @Override
    public List<SecureMessage> batchReceive(int maxMessageNum, long timeout) {
        List<io.openmessaging.message.Message> messages = originalConsumer.batchReceive(maxMessageNum, timeout);
        if (messages == null || messages.isEmpty()) {
            return new ArrayList<>();
        }

        return messages.stream()
                .map(DefaultSecureMessage::new)
                .map(msg -> processMessageAfterReceive(msg, "batch_receive"))
                .filter(msg -> msg != null)
                .collect(Collectors.toList());
    }

    /**
     * 接收消息后处理，包括密级过滤、权限校验和解密
     *
     * @param message 安全消息
     * @param action 访问动作
     * @return 处理后的安全消息，如果被过滤则返回null
     */
    private SecureMessage processMessageAfterReceive(SecureMessage message, String action) {
        try {
            // 密级过滤
            if (!checkClassification(message)) {
                logAccess(message, action, "classification_filtered");
                return null;
            }

            // 权限校验
            if (!checkPermission(message)) {
                logAccess(message, action, "permission_denied");
                return null;
            }

            // 消息解密
            if (decryptionEnabled && message.isEncrypted() && decryptionKey != null) {
                try {
                    byte[] decryptedData = SM4Crypto.decryptCBC(message.getData(), decryptionKey);
                    message.setData(decryptedData);
                    message.setEncrypted(false);
                } catch (Exception e) {
                    logException(message, action, e);
                    logAccess(message, action, "decryption_failed");
                    return null;
                }
            }

            logAccess(message, action, "success");
            return message;
        } catch (Exception e) {
            logException(message, action, e);
            logAccess(message, action, "failed");
            return null;
        }
    }

    /**
     * 检查消息密级是否允许接收
     *
     * @param message 安全消息
     * @return true表示允许接收，false表示不允许
     */
    private boolean checkClassification(SecureMessage message) {
        MessageClassification messageClassification = message.getClassification();
        if (messageClassification == null) {
            return true; // 默认允许接收无密级的消息
        }

        return messageClassification.isLowerOrEqual(maxAllowedClassification);
    }

    /**
     * 检查消费者是否有访问消息的权限
     *
     * @param message 安全消息
     * @return true表示有权限，false表示无权限
     */
    private boolean checkPermission(SecureMessage message) {
        if (!permissionCheckEnabled || permissionValidator == null) {
            return true; // 未启用权限校验或未设置校验器时默认允许
        }

        try {
            return permissionValidator.validatePermission(this, message);
        } catch (Exception e) {
            logException(message, "permission_check", e);
            permissionValidator.onPermissionDenied(this, message, "Permission check failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * 记录访问日志
     *
     * @param message 安全消息
     * @param action 访问动作
     * @param result 访问结果
     */
    private void logAccess(SecureMessage message, String action, String result) {
        if (accessLogListener != null) {
            try {
                accessLogListener.onAccessLog(this, message, action, result);
            } catch (Exception e) {
                // 日志记录失败不影响主流程
                e.printStackTrace();
            }
        }
    }

    /**
     * 记录异常日志
     *
     * @param message 安全消息
     * @param action 访问动作
     * @param exception 异常信息
     */
    private void logException(SecureMessage message, String action, Exception exception) {
        if (accessLogListener != null) {
            try {
                accessLogListener.onException(this, message, action, exception);
            } catch (Exception e) {
                // 日志记录失败不影响主流程
                e.printStackTrace();
            }
        }
    }

    @Override
    public SecureConsumer setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
        return this;
    }

    @Override
    public String getDepartmentId() {
        return departmentId;
    }

    @Override
    public SecureConsumer setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
        return this;
    }

    @Override
    public String getDepartmentName() {
        return departmentName;
    }

    @Override
    public SecureConsumer setMaxAllowedClassification(MessageClassification maxClassification) {
        if (maxClassification != null) {
            this.maxAllowedClassification = maxClassification;
        }
        return this;
    }

    @Override
    public MessageClassification getMaxAllowedClassification() {
        return maxAllowedClassification;
    }

    @Override
    public SecureConsumer enableDecryption() {
        this.decryptionEnabled = true;
        return this;
    }

    @Override
    public SecureConsumer disableDecryption() {
        this.decryptionEnabled = false;
        return this;
    }

    @Override
    public boolean isDecryptionEnabled() {
        return decryptionEnabled;
    }

    @Override
    public SecureConsumer setDecryptionKey(SecretKey decryptionKey) {
        this.decryptionKey = decryptionKey;
        return this;
    }

    @Override
    public SecretKey getDecryptionKey() {
        return decryptionKey;
    }

    @Override
    public SecureConsumer enablePermissionCheck() {
        this.permissionCheckEnabled = true;
        return this;
    }

    @Override
    public SecureConsumer disablePermissionCheck() {
        this.permissionCheckEnabled = false;
        return this;
    }

    @Override
    public boolean isPermissionCheckEnabled() {
        return permissionCheckEnabled;
    }

    @Override
    public SecureConsumer registerPermissionValidator(PermissionValidator permissionValidator) {
        this.permissionValidator = permissionValidator;
        return this;
    }

    @Override
    public SecureConsumer registerAccessLogListener(AccessLogListener accessLogListener) {
        this.accessLogListener = accessLogListener;
        return this;
    }

    // 以下是实现Consumer接口的方法

    @Override
    public io.openmessaging.message.Message receive(long timeout) {
        SecureMessage secureMessage = receive(timeout);
        return secureMessage != null ? secureMessage.getOriginalMessage() : null;
    }

    @Override
    public List<io.openmessaging.message.Message> batchReceive(int maxMessageNum, long timeout) {
        List<SecureMessage> secureMessages = batchReceive(maxMessageNum, timeout);
        return secureMessages.stream()
                .map(SecureMessage::getOriginalMessage)
                .collect(Collectors.toList());
    }

    @Override
    public void ack(MessageReceipt receipt) {
        originalConsumer.ack(receipt);
        logAccessForAck(receipt, "success");
    }

    @Override
    public void addInterceptor(ConsumerInterceptor interceptor) {
        originalConsumer.addInterceptor(interceptor);
    }

    @Override
    public void removeInterceptor(ConsumerInterceptor interceptor) {
        originalConsumer.removeInterceptor(interceptor);
    }

    // 处理PushConsumer的方法
    @Override
    public void attachQueue(String queueName, MessageListener listener) {
        if (originalConsumer instanceof PushConsumer) {
            ((PushConsumer) originalConsumer).attachQueue(queueName, (message, receipt) -> {
                SecureMessage secureMessage = new DefaultSecureMessage(message);
                SecureMessage processedMessage = processMessageAfterReceive(secureMessage, "attach_queue_receive");
                if (processedMessage != null) {
                    listener.onReceived(processedMessage.getOriginalMessage(), receipt);
                }
            });
        } else {
            throw new UnsupportedOperationException("This consumer is not a PushConsumer");
        }
    }

    @Override
    public void detachQueue(String queueName) {
        if (originalConsumer instanceof PushConsumer) {
            ((PushConsumer) originalConsumer).detachQueue(queueName);
        } else {
            throw new UnsupportedOperationException("This consumer is not a PushConsumer");
        }
    }

    // 处理PullConsumer的方法
    @Override
    public List<String> getBindQueues() {
        if (originalConsumer instanceof PullConsumer) {
            return ((PullConsumer) originalConsumer).getBindQueues();
        } else {
            throw new UnsupportedOperationException("This consumer is not a PullConsumer");
        }
    }

    // 以下是实现ServiceLifecycle接口的方法

    @Override
    public void startup() {
        originalConsumer.startup();
    }

    @Override
    public void shutdown() {
        originalConsumer.shutdown();
    }

    @Override
    public ServiceLifeState currentState() {
        return originalConsumer.currentState();
    }

    // 以下是实现Client接口的方法

    @Override
    public KeyValue attributes() {
        return originalConsumer.attributes();
    }

    @Override
    public String clientId() {
        return originalConsumer.clientId();
    }

    /**
     * 为ack操作记录访问日志
     *
     * @param receipt 消息回执
     * @param result 操作结果
     */
    private void logAccessForAck(MessageReceipt receipt, String result) {
        // 由于MessageReceipt不包含消息内容，这里简化处理
        if (accessLogListener != null) {
            try {
                accessLogListener.onAccessLog(this, null, "ack", result);
            } catch (Exception e) {
                // 日志记录失败不影响主流程
                e.printStackTrace();
            }
        }
    }
}