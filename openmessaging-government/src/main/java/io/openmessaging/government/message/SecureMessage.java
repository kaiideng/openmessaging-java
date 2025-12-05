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

import io.openmessaging.message.Message;
import io.openmessaging.government.security.MessageClassification;

/**
 * 安全消息接口
 * 扩展OpenMessaging的Message接口，添加密级和安全相关的属性
 */
public interface SecureMessage extends Message {
    /**
     * 消息属性键：密级
     */
    String PROPERTY_CLASSIFICATION = "OMS_GOVERNMENT_CLASSIFICATION";

    /**
     * 消息属性键：发送方部门ID
     */
    String PROPERTY_SENDER_DEPARTMENT_ID = "OMS_GOVERNMENT_SENDER_DEPARTMENT_ID";

    /**
     * 消息属性键：发送方部门名称
     */
    String PROPERTY_SENDER_DEPARTMENT_NAME = "OMS_GOVERNMENT_SENDER_DEPARTMENT_NAME";

    /**
     * 消息属性键：接收方部门ID
     */
    String PROPERTY_RECEIVER_DEPARTMENT_ID = "OMS_GOVERNMENT_RECEIVER_DEPARTMENT_ID";

    /**
     * 消息属性键：接收方部门名称
     */
    String PROPERTY_RECEIVER_DEPARTMENT_NAME = "OMS_GOVERNMENT_RECEIVER_DEPARTMENT_NAME";

    /**
     * 消息属性键：数据访问权限
     */
    String PROPERTY_DATA_ACCESS_PERMISSION = "OMS_GOVERNMENT_DATA_ACCESS_PERMISSION";

    /**
     * 消息属性键：加密标志
     */
    String PROPERTY_ENCRYPTED = "OMS_GOVERNMENT_ENCRYPTED";

    /**
     * 消息属性键：安全审计ID
     */
    String PROPERTY_AUDIT_ID = "OMS_GOVERNMENT_AUDIT_ID";

    /**
     * 设置消息的密级
     *
     * @param classification 密级枚举
     * @return 当前SecureMessage实例
     */
    SecureMessage setClassification(MessageClassification classification);

    /**
     * 获取消息的密级
     *
     * @return 密级枚举，如果未设置则返回null
     */
    MessageClassification getClassification();

    /**
     * 设置发送方部门ID
     *
     * @param departmentId 发送方部门ID
     * @return 当前SecureMessage实例
     */
    SecureMessage setSenderDepartmentId(String departmentId);

    /**
     * 获取发送方部门ID
     *
     * @return 发送方部门ID，如果未设置则返回null
     */
    String getSenderDepartmentId();

    /**
     * 设置发送方部门名称
     *
     * @param departmentName 发送方部门名称
     * @return 当前SecureMessage实例
     */
    SecureMessage setSenderDepartmentName(String departmentName);

    /**
     * 获取发送方部门名称
     *
     * @return 发送方部门名称，如果未设置则返回null
     */
    String getSenderDepartmentName();

    /**
     * 设置接收方部门ID
     *
     * @param departmentId 接收方部门ID
     * @return 当前SecureMessage实例
     */
    SecureMessage setReceiverDepartmentId(String departmentId);

    /**
     * 获取接收方部门ID
     *
     * @return 接收方部门ID，如果未设置则返回null
     */
    String getReceiverDepartmentId();

    /**
     * 设置接收方部门名称
     *
     * @param departmentName 接收方部门名称
     * @return 当前SecureMessage实例
     */
    SecureMessage setReceiverDepartmentName(String departmentName);

    /**
     * 获取接收方部门名称
     *
     * @return 接收方部门名称，如果未设置则返回null
     */
    String getReceiverDepartmentName();

    /**
     * 设置数据访问权限
     *
     * @param permission 数据访问权限（如"READ", "WRITE", "READ_WRITE"等）
     * @return 当前SecureMessage实例
     */
    SecureMessage setDataAccessPermission(String permission);

    /**
     * 获取数据访问权限
     *
     * @return 数据访问权限，如果未设置则返回null
     */
    String getDataAccessPermission();

    /**
     * 设置加密标志
     *
     * @param encrypted 是否加密
     * @return 当前SecureMessage实例
     */
    SecureMessage setEncrypted(boolean encrypted);

    /**
     * 获取加密标志
     *
     * @return 是否加密，如果未设置则返回false
     */
    boolean isEncrypted();

    /**
     * 设置安全审计ID
     *
     * @param auditId 安全审计ID
     * @return 当前SecureMessage实例
     */
    SecureMessage setAuditId(String auditId);

    /**
     * 获取安全审计ID
     *
     * @return 安全审计ID，如果未设置则返回null
     */
    String getAuditId();

    /**
     * 设置消息的安全上下文信息
     *
     * @param securityContext 安全上下文信息
     * @return 当前SecureMessage实例
     */
    SecureMessage setSecurityContext(String securityContext);

    /**
     * 获取消息的安全上下文信息
     *
     * @return 安全上下文信息，如果未设置则返回null
     */
    String getSecurityContext();
}