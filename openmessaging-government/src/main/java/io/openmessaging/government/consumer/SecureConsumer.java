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
import io.openmessaging.government.message.SecureMessage;
import io.openmessaging.government.security.MessageClassification;
import java.util.List;

/**
 * 安全消费者接口
 * 扩展OpenMessaging的Consumer接口，添加安全相关功能
 */
public interface SecureConsumer extends Consumer {

    /**
     * 接收安全消息，支持设置超时时间
     *
     * @param timeout 超时时间，单位毫秒
     * @return 安全消息对象
     */
    SecureMessage receive(long timeout);

    /**
     * 批量接收安全消息，支持设置超时时间和最大数量
     *
     * @param maxMessageNum 最大消息数量
     * @param timeout 超时时间，单位毫秒
     * @return 安全消息列表
     */
    List<SecureMessage> batchReceive(int maxMessageNum, long timeout);

    /**
     * 设置消费者所属部门ID
     *
     * @param departmentId 部门ID
     * @return 当前SecureConsumer实例
     */
    SecureConsumer setDepartmentId(String departmentId);

    /**
     * 获取消费者所属部门ID
     *
     * @return 部门ID
     */
    String getDepartmentId();

    /**
     * 设置消费者所属部门名称
     *
     * @param departmentName 部门名称
     * @return 当前SecureConsumer实例
     */
    SecureConsumer setDepartmentName(String departmentName);

    /**
     * 获取消费者所属部门名称
     *
     * @return 部门名称
     */
    String getDepartmentName();

    /**
     * 设置允许接收的最高密级
     * 消费者只能接收密级小于等于此设置的消息
     *
     * @param maxClassification 允许接收的最高密级
     * @return 当前SecureConsumer实例
     */
    SecureConsumer setMaxAllowedClassification(MessageClassification maxClassification);

    /**
     * 获取允许接收的最高密级
     *
     * @return 允许接收的最高密级
     */
    MessageClassification getMaxAllowedClassification();

    /**
     * 启用消息解密
     * 接收消息时自动解密加密的消息体
     *
     * @return 当前SecureConsumer实例
     */
    SecureConsumer enableDecryption();

    /**
     * 禁用消息解密
     * 接收消息时不解密消息体
     *
     * @return 当前SecureConsumer实例
     */
    SecureConsumer disableDecryption();

    /**
     * 检查是否启用了解密功能
     *
     * @return true表示启用解密，false表示禁用
     */
    boolean isDecryptionEnabled();

    /**
     * 设置解密密钥
     *
     * @param decryptionKey 解密密钥
     * @return 当前SecureConsumer实例
     */
    SecureConsumer setDecryptionKey(javax.crypto.SecretKey decryptionKey);

    /**
     * 获取解密密钥
     *
     * @return 解密密钥
     */
    javax.crypto.SecretKey getDecryptionKey();

    /**
     * 启用权限校验
     * 接收消息时校验消费者是否有访问该消息的权限
     *
     * @return 当前SecureConsumer实例
     */
    SecureConsumer enablePermissionCheck();

    /**
     * 禁用权限校验
     * 接收消息时不校验访问权限
     *
     * @return 当前SecureConsumer实例
     */
    SecureConsumer disablePermissionCheck();

    /**
     * 检查是否启用了权限校验
     *
     * @return true表示启用权限校验，false表示禁用
     */
    boolean isPermissionCheckEnabled();

    /**
     * 注册权限校验器
     *
     * @param permissionValidator 权限校验器实例
     * @return 当前SecureConsumer实例
     */
    SecureConsumer registerPermissionValidator(PermissionValidator permissionValidator);

    /**
     * 注册访问日志监听器
     *
     * @param accessLogListener 访问日志监听器实例
     * @return 当前SecureConsumer实例
     */
    SecureConsumer registerAccessLogListener(AccessLogListener accessLogListener);

    /**
     * 权限校验器接口
     * 用于校验消费者是否有访问消息的权限
     */
    interface PermissionValidator {
        /**
         * 校验消费者是否有访问消息的权限
         *
         * @param consumer 消费者实例
         * @param message 要访问的消息
         * @return true表示有权限，false表示无权限
         */
        boolean validatePermission(SecureConsumer consumer, SecureMessage message);

        /**
         * 当权限校验失败时的处理方法
         *
         * @param consumer 消费者实例
         * @param message 要访问的消息
         * @param reason 权限校验失败的原因
         */
        void onPermissionDenied(SecureConsumer consumer, SecureMessage message, String reason);
    }

    /**
     * 访问日志监听器接口
     * 用于记录消息访问日志
     */
    interface AccessLogListener {
        /**
         * 记录消息访问日志
         *
         * @param consumer 消费者实例
         * @param message 访问的消息
         * @param action 访问动作（如"receive", "ack"等）
         * @param result 访问结果（如"success", "failed", "permission_denied"等）
         */
        void onAccessLog(SecureConsumer consumer, SecureMessage message, String action, String result);

        /**
         * 记录异常访问日志
         *
         * @param consumer 消费者实例
         * @param message 访问的消息
         * @param action 访问动作
         * @param exception 异常信息
         */
        void onException(SecureConsumer consumer, SecureMessage message, String action, Exception exception);
    }
}