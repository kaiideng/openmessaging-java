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
import io.openmessaging.producer.Producer;
import io.openmessaging.producer.SendResult;
import io.openmessaging.government.message.SecureMessage;
import io.openmessaging.government.message.SecureMessageFactory;
import io.openmessaging.government.security.MessageClassification;
import java.util.List;

/**
 * 安全生产者接口
 * 扩展Producer接口，用于发送安全消息
 */
public interface SecureProducer extends Producer, SecureMessageFactory {
    /**
     * 发送安全消息
     *
     * @param message 安全消息
     * @return 发送结果
     */
    SendResult send(SecureMessage message);

    /**
     * 异步发送安全消息
     *
     * @param message 安全消息
     * @return 异步发送结果的Future
     */
    Future<SendResult> sendAsync(SecureMessage message);

    /**
     * 单向发送安全消息（不关心发送结果）
     *
     * @param message 安全消息
     */
    void sendOneway(SecureMessage message);

    /**
     * 批量发送安全消息
     *
     * @param messages 安全消息列表
     */
    void send(List<SecureMessage> messages);

    /**
     * 异步批量发送安全消息
     *
     * @param messages 安全消息列表
     * @return 异步发送结果的Future
     */
    Future<SendResult> sendAsync(List<SecureMessage> messages);

    /**
     * 单向批量发送安全消息（不关心发送结果）
     *
     * @param messages 安全消息列表
     */
    void sendOneway(List<SecureMessage> messages);

    /**
     * 设置生产者的默认密级
     *
     * @param classification 默认密级
     * @return 当前SecureProducer实例
     */
    SecureProducer setDefaultClassification(MessageClassification classification);

    /**
     * 获取生产者的默认密级
     *
     * @return 默认密级
     */
    MessageClassification getDefaultClassification();

    /**
     * 设置生产者所属的部门ID
     *
     * @param departmentId 部门ID
     * @return 当前SecureProducer实例
     */
    SecureProducer setDepartmentId(String departmentId);

    /**
     * 获取生产者所属的部门ID
     *
     * @return 部门ID
     */
    String getDepartmentId();

    /**
     * 设置生产者所属的部门名称
     *
     * @param departmentName 部门名称
     * @return 当前SecureProducer实例
     */
    SecureProducer setDepartmentName(String departmentName);

    /**
     * 获取生产者所属的部门名称
     *
     * @return 部门名称
     */
    String getDepartmentName();

    /**
     * 启用消息加密
     *
     * @return 当前SecureProducer实例
     */
    SecureProducer enableEncryption();

    /**
     * 禁用消息加密
     *
     * @return 当前SecureProducer实例
     */
    SecureProducer disableEncryption();

    /**
     * 检查是否启用了消息加密
     *
     * @return 是否启用了消息加密
     */
    boolean isEncryptionEnabled();
}