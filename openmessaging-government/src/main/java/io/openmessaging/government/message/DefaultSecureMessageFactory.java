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

import io.openmessaging.exception.OMSMessageFormatException;
import io.openmessaging.message.MessageFactory;
import io.openmessaging.government.security.MessageClassification;

/**
 * 安全消息工厂的默认实现类
 * 实现SecureMessageFactory接口，包装原始MessageFactory并添加安全消息创建功能
 */
public class DefaultSecureMessageFactory implements SecureMessageFactory {
    private final MessageFactory originalMessageFactory;

    /**
     * 使用原始MessageFactory创建安全消息工厂
     *
     * @param originalMessageFactory 原始MessageFactory实例
     */
    public DefaultSecureMessageFactory(MessageFactory originalMessageFactory) {
        this.originalMessageFactory = originalMessageFactory;
    }

    @Override
    public SecureMessage createMessage(String queueName, byte[] body) {
        io.openmessaging.message.Message originalMessage = originalMessageFactory.createMessage(queueName, body);
        return new DefaultSecureMessage(originalMessage);
    }

    @Override
    public SecureMessage createMessage(String queueName, byte[] body, MessageClassification classification) {
        SecureMessage secureMessage = createMessage(queueName, body);
        secureMessage.setClassification(classification);
        return secureMessage;
    }

    @Override
    public SecureMessage createMessage(String queueName, byte[] body, MessageClassification classification,
                                       String senderDepartmentId, String senderDepartmentName) {
        SecureMessage secureMessage = createMessage(queueName, body, classification);
        secureMessage.setSenderDepartmentId(senderDepartmentId);
        secureMessage.setSenderDepartmentName(senderDepartmentName);
        return secureMessage;
    }

    @Override
    public SecureMessage createMessage(String queueName, byte[] body, MessageClassification classification,
                                       String senderDepartmentId, String senderDepartmentName,
                                       String receiverDepartmentId, String receiverDepartmentName) {
        SecureMessage secureMessage = createMessage(queueName, body, classification, senderDepartmentId, senderDepartmentName);
        secureMessage.setReceiverDepartmentId(receiverDepartmentId);
        secureMessage.setReceiverDepartmentName(receiverDepartmentName);
        return secureMessage;
    }

    @Override
    public SecureMessage wrapMessage(io.openmessaging.message.Message message) {
        if (message == null) {
            return null;
        }
        if (message instanceof SecureMessage) {
            return (SecureMessage) message;
        }
        return new DefaultSecureMessage(message);
    }
}