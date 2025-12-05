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
import io.openmessaging.government.consumer.SecureConsumer;
import io.openmessaging.government.producer.SecureProducer;
import io.openmessaging.government.message.SecureMessageFactory;
import io.openmessaging.government.security.MessageClassification;
import javax.crypto.SecretKey;

/**
 * 安全消息接入点接口
 * 扩展OpenMessaging的MessagingAccessPoint接口，添加安全相关功能
 */
public interface SecureMessagingAccessPoint extends MessagingAccessPoint {

    /**
     * 创建安全生产者
     *
     * @return 安全生产者实例
     */
    SecureProducer createSecureProducer();

    /**
     * 创建安全生产者，并设置默认密级
     *
     * @param defaultClassification 默认密级
     * @return 安全生产者实例
     */
    SecureProducer createSecureProducer(MessageClassification defaultClassification);

    /**
     * 创建安全生产者，并设置部门信息
     *
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @return 安全生产者实例
     */
    SecureProducer createSecureProducer(String departmentId, String departmentName);

    /**
     * 创建安全生产者，并设置默认密级和部门信息
     *
     * @param defaultClassification 默认密级
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @return 安全生产者实例
     */
    SecureProducer createSecureProducer(MessageClassification defaultClassification, String departmentId, String departmentName);

    /**
     * 创建安全消费者
     *
     * @return 安全消费者实例
     */
    SecureConsumer createSecureConsumer();

    /**
     * 创建安全消费者，并设置部门信息
     *
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @return 安全消费者实例
     */
    SecureConsumer createSecureConsumer(String departmentId, String departmentName);

    /**
     * 创建安全消费者，并设置部门信息和允许接收的最高密级
     *
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @param maxAllowedClassification 允许接收的最高密级
     * @return 安全消费者实例
     */
    SecureConsumer createSecureConsumer(String departmentId, String departmentName, MessageClassification maxAllowedClassification);

    /**
     * 创建安全拉取消费者
     *
     * @return 安全拉取消费者实例
     */
    SecureConsumer createSecurePullConsumer();

    /**
     * 创建安全拉取消费者，并设置部门信息
     *
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @return 安全拉取消费者实例
     */
    SecureConsumer createSecurePullConsumer(String departmentId, String departmentName);

    /**
     * 创建安全推送消费者
     *
     * @return 安全推送消费者实例
     */
    SecureConsumer createSecurePushConsumer();

    /**
     * 创建安全推送消费者，并设置部门信息
     *
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @return 安全推送消费者实例
     */
    SecureConsumer createSecurePushConsumer(String departmentId, String departmentName);

    /**
     * 获取安全消息工厂
     *
     * @return 安全消息工厂实例
     */
    SecureMessageFactory getSecureMessageFactory();

    /**
     * 设置全局默认密级
     *
     * @param defaultClassification 默认密级
     * @return 当前SecureMessagingAccessPoint实例
     */
    SecureMessagingAccessPoint setDefaultClassification(MessageClassification defaultClassification);

    /**
     * 获取全局默认密级
     *
     * @return 全局默认密级
     */
    MessageClassification getDefaultClassification();

    /**
     * 设置全局加密密钥
     *
     * @param encryptionKey 加密密钥
     * @return 当前SecureMessagingAccessPoint实例
     */
    SecureMessagingAccessPoint setGlobalEncryptionKey(SecretKey encryptionKey);

    /**
     * 获取全局加密密钥
     *
     * @return 全局加密密钥
     */
    SecretKey getGlobalEncryptionKey();

    /**
     * 设置全局解密密钥
     *
     * @param decryptionKey 解密密钥
     * @return 当前SecureMessagingAccessPoint实例
     */
    SecureMessagingAccessPoint setGlobalDecryptionKey(SecretKey decryptionKey);

    /**
     * 获取全局解密密钥
     *
     * @return 全局解密密钥
     */
    SecretKey getGlobalDecryptionKey();

    /**
     * 启用全局消息加密
     *
     * @return 当前SecureMessagingAccessPoint实例
     */
    SecureMessagingAccessPoint enableGlobalEncryption();

    /**
     * 禁用全局消息加密
     *
     * @return 当前SecureMessagingAccessPoint实例
     */
    SecureMessagingAccessPoint disableGlobalEncryption();

    /**
     * 检查是否启用了全局消息加密
     *
     * @return true表示启用全局加密，false表示禁用
     */
    boolean isGlobalEncryptionEnabled();

    /**
     * 启用全局权限校验
     *
     * @return 当前SecureMessagingAccessPoint实例
     */
    SecureMessagingAccessPoint enableGlobalPermissionCheck();

    /**
     * 禁用全局权限校验
     *
     * @return 当前SecureMessagingAccessPoint实例
     */
    SecureMessagingAccessPoint disableGlobalPermissionCheck();

    /**
     * 检查是否启用了全局权限校验
     *
     * @return true表示启用全局权限校验，false表示禁用
     */
    boolean isGlobalPermissionCheckEnabled();

    /**
     * 注册全局权限校验器
     *
     * @param permissionValidator 权限校验器实例
     * @return 当前SecureMessagingAccessPoint实例
     */
    SecureMessagingAccessPoint registerGlobalPermissionValidator(SecurePermissionValidator permissionValidator);

    /**
     * 注册全局访问日志监听器
     *
     * @param accessLogListener 访问日志监听器实例
     * @return 当前SecureMessagingAccessPoint实例
     */
    SecureMessagingAccessPoint registerGlobalAccessLogListener(SecureAccessLogListener accessLogListener);

    /**
     * 全局权限校验器接口
     */
    interface SecurePermissionValidator {
        /**
         * 校验生产者是否有权限发送消息
         *
         * @param producer 生产者实例
         * @param message 要发送的消息
         * @return true表示有权限，false表示无权限
         */
        boolean validateProducerPermission(SecureProducer producer, io.openmessaging.government.message.SecureMessage message);

        /**
         * 校验消费者是否有权限接收消息
         *
         * @param consumer 消费者实例
         * @param message 要接收的消息
         * @return true表示有权限，false表示无权限
         */
        boolean validateConsumerPermission(SecureConsumer consumer, io.openmessaging.government.message.SecureMessage message);

        /**
         * 当权限校验失败时的处理方法
         *
         * @param client 客户端实例（Producer或Consumer）
         * @param message 消息
         * @param reason 权限校验失败的原因
         */
        void onPermissionDenied(Object client, io.openmessaging.government.message.SecureMessage message, String reason);
    }

    /**
     * 全局访问日志监听器接口
     */
    interface SecureAccessLogListener {
        /**
         * 记录生产者发送消息日志
         *
         * @param producer 生产者实例
         * @param message 发送的消息
         * @param result 发送结果
         */
        void onProducerSend(SecureProducer producer, io.openmessaging.government.message.SecureMessage message, String result);

        /**
         * 记录消费者接收消息日志
         *
         * @param consumer 消费者实例
         * @param message 接收的消息
         * @param result 接收结果
         */
        void onConsumerReceive(SecureConsumer consumer, io.openmessaging.government.message.SecureMessage message, String result);

        /**
         * 记录异常日志
         *
         * @param client 客户端实例（Producer或Consumer）
         * @param message 消息
         * @param action 操作动作
         * @param exception 异常信息
         */
        void onException(Object client, io.openmessaging.government.message.SecureMessage message, String action, Exception exception);
    }

    // 以下是重写MessagingAccessPoint接口的方法，返回安全版本的客户端

    @Override
    SecureProducer createProducer();

    @Override
    SecureConsumer createConsumer();

    @Override
    SecureConsumer createPullConsumer();

    @Override
    SecureConsumer createPushConsumer();
}