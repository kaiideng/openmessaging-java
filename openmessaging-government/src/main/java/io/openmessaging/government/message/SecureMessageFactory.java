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
 * 安全消息工厂接口
 * 扩展MessageFactory接口，用于创建SecureMessage对象
 */
public interface SecureMessageFactory extends MessageFactory {
    /**
     * 创建一个SecureMessage对象
     *
     * @param queueName 目标队列名称
     * @param body 消息体数据
     * @return 创建的SecureMessage对象
     * @throws OMSMessageFormatException 当消息体超过最大长度或其他格式错误时抛出
     */
    @Override
    SecureMessage createMessage(String queueName, byte[] body);

    /**
     * 创建一个带有指定密级的SecureMessage对象
     *
     * @param queueName 目标队列名称
     * @param body 消息体数据
     * @param classification 消息密级
     * @return 创建的SecureMessage对象
     * @throws OMSMessageFormatException 当消息体超过最大长度或其他格式错误时抛出
     */
    SecureMessage createMessage(String queueName, byte[] body, MessageClassification classification);

    /**
     * 创建一个带有指定密级和发送方信息的SecureMessage对象
     *
     * @param queueName 目标队列名称
     * @param body 消息体数据
     * @param classification 消息密级
     * @param senderDepartmentId 发送方部门ID
     * @param senderDepartmentName 发送方部门名称
     * @return 创建的SecureMessage对象
     * @throws OMSMessageFormatException 当消息体超过最大长度或其他格式错误时抛出
     */
    SecureMessage createMessage(String queueName, byte[] body, MessageClassification classification,
                               String senderDepartmentId, String senderDepartmentName);

    /**
     * 创建一个完整的SecureMessage对象
     *
     * @param queueName 目标队列名称
     * @param body 消息体数据
     * @param classification 消息密级
     * @param senderDepartmentId 发送方部门ID
     * @param senderDepartmentName 发送方部门名称
     * @param receiverDepartmentId 接收方部门ID
     * @param receiverDepartmentName 接收方部门名称
     * @return 创建的SecureMessage对象
     * @throws OMSMessageFormatException 当消息体超过最大长度或其他格式错误时抛出
     */
    SecureMessage createMessage(String queueName, byte[] body, MessageClassification classification,
                               String senderDepartmentId, String senderDepartmentName,
                               String receiverDepartmentId, String receiverDepartmentName);

    /**
     * 将普通Message对象转换为SecureMessage对象
     *
     * @param message 普通Message对象
     * @return 转换后的SecureMessage对象
     */
    SecureMessage wrapMessage(io.openmessaging.message.Message message);
}