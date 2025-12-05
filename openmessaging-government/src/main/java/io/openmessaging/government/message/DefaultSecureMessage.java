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

package io.openmessaging.government.message;

import io.openmessaging.KeyValue;
import io.openmessaging.message.Header;
import io.openmessaging.message.MessageFactory;
import io.openmessaging.extension.ExtensionHeader;
import io.openmessaging.government.security.MessageClassification;
import io.openmessaging.internal.DefaultKeyValue;

/**
 * 安全消息的默认实现类
 * 实现SecureMessage接口，包装原始Message对象并添加安全相关属性
 */
public class DefaultSecureMessage implements SecureMessage {
    private final io.openmessaging.message.Message originalMessage;
    private final KeyValue secureProperties;

    /**
     * 使用MessageFactory创建新的安全消息
     *
     * @param messageFactory MessageFactory实例
     * @param destination    消息目的地
     */
    public DefaultSecureMessage(MessageFactory messageFactory, String destination) {
        this.originalMessage = messageFactory.createBytesMessage(destination, new byte[0]);
        this.secureProperties = new DefaultKeyValue();
    }

    /**
     * 包装现有的Message对象创建安全消息
     *
     * @param originalMessage 原始Message对象
     */
    public DefaultSecureMessage(io.openmessaging.message.Message originalMessage) {
        this.originalMessage = originalMessage;
        this.secureProperties = new DefaultKeyValue();
    }

    @Override
    public Header header() {
        return originalMessage.header();
    }

    @Override
    public ExtensionHeader extensionHeader() {
        return originalMessage.extensionHeader();
    }

    @Override
    public KeyValue properties() {
        // 合并原始属性和安全属性
        KeyValue mergedProperties = originalMessage.properties();
        for (String key : secureProperties.keySet()) {
            mergedProperties.put(key, secureProperties.get(key));
        }
        return mergedProperties;
    }

    @Override
    public byte[] getData() {
        return originalMessage.getData();
    }

    @Override
    public SecureMessage setData(byte[] data) {
        originalMessage.setData(data);
        return this;
    }

    @Override
    public SecureMessage setClassification(MessageClassification classification) {
        if (classification != null) {
            secureProperties.put(PROPERTY_CLASSIFICATION, classification.getCode());
        } else {
            secureProperties.remove(PROPERTY_CLASSIFICATION);
        }
        return this;
    }

    @Override
    public MessageClassification getClassification() {
        String classificationCode = secureProperties.getString(PROPERTY_CLASSIFICATION, null);
        return MessageClassification.fromCode(classificationCode);
    }

    @Override
    public SecureMessage setSenderDepartmentId(String departmentId) {
        if (departmentId != null) {
            secureProperties.put(PROPERTY_SENDER_DEPARTMENT_ID, departmentId);
        } else {
            secureProperties.remove(PROPERTY_SENDER_DEPARTMENT_ID);
        }
        return this;
    }

    @Override
    public String getSenderDepartmentId() {
        return secureProperties.getString(PROPERTY_SENDER_DEPARTMENT_ID, null);
    }

    @Override
    public SecureMessage setSenderDepartmentName(String departmentName) {
        if (departmentName != null) {
            secureProperties.put(PROPERTY_SENDER_DEPARTMENT_NAME, departmentName);
        } else {
            secureProperties.remove(PROPERTY_SENDER_DEPARTMENT_NAME);
        }
        return this;
    }

    @Override
    public String getSenderDepartmentName() {
        return secureProperties.getString(PROPERTY_SENDER_DEPARTMENT_NAME, null);
    }

    @Override
    public SecureMessage setReceiverDepartmentId(String departmentId) {
        if (departmentId != null) {
            secureProperties.put(PROPERTY_RECEIVER_DEPARTMENT_ID, departmentId);
        } else {
            secureProperties.remove(PROPERTY_RECEIVER_DEPARTMENT_ID);
        }
        return this;
    }

    @Override
    public String getReceiverDepartmentId() {
        return secureProperties.getString(PROPERTY_RECEIVER_DEPARTMENT_ID, null);
    }

    @Override
    public SecureMessage setReceiverDepartmentName(String departmentName) {
        if (departmentName != null) {
            secureProperties.put(PROPERTY_RECEIVER_DEPARTMENT_NAME, departmentName);
        } else {
            secureProperties.remove(PROPERTY_RECEIVER_DEPARTMENT_NAME);
        }
        return this;
    }

    @Override
    public String getReceiverDepartmentName() {
        return secureProperties.getString(PROPERTY_RECEIVER_DEPARTMENT_NAME, null);
    }

    @Override
    public SecureMessage setDataAccessPermission(String permission) {
        if (permission != null) {
            secureProperties.put(PROPERTY_DATA_ACCESS_PERMISSION, permission);
        } else {
            secureProperties.remove(PROPERTY_DATA_ACCESS_PERMISSION);
        }
        return this;
    }

    @Override
    public String getDataAccessPermission() {
        return secureProperties.getString(PROPERTY_DATA_ACCESS_PERMISSION, null);
    }

    @Override
    public SecureMessage setEncrypted(boolean encrypted) {
        secureProperties.put(PROPERTY_ENCRYPTED, encrypted);
        return this;
    }

    @Override
    public boolean isEncrypted() {
        return secureProperties.getBoolean(PROPERTY_ENCRYPTED, false);
    }

    @Override
    public SecureMessage setAuditId(String auditId) {
        if (auditId != null) {
            secureProperties.put(PROPERTY_AUDIT_ID, auditId);
        } else {
            secureProperties.remove(PROPERTY_AUDIT_ID);
        }
        return this;
    }

    @Override
    public String getAuditId() {
        return secureProperties.getString(PROPERTY_AUDIT_ID, null);
    }

    @Override
    public SecureMessage setSecurityContext(String securityContext) {
        if (securityContext != null) {
            secureProperties.put("OMS_GOVERNMENT_SECURITY_CONTEXT", securityContext);
        } else {
            secureProperties.remove("OMS_GOVERNMENT_SECURITY_CONTEXT");
        }
        return this;
    }

    @Override
    public String getSecurityContext() {
        return secureProperties.getString("OMS_GOVERNMENT_SECURITY_CONTEXT", null);
    }

    /**
     * 获取原始Message对象
     *
     * @return 原始Message对象
     */
    public io.openmessaging.message.Message getOriginalMessage() {
        return originalMessage;
    }


}