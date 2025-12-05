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

package io.openmessaging.government.permission;

import io.openmessaging.government.security.MessageClassification;
import java.util.List;
import java.util.Set;

/**
 * 权限管理服务接口
 * 用于管理部门权限和消息访问控制
 */
public interface PermissionManager {

    /**
     * 检查部门是否有权限发送指定密级的消息
     *
     * @param departmentId 部门ID
     * @param classification 消息密级
     * @return true表示有权限，false表示无权限
     */
    boolean hasSendPermission(String departmentId, MessageClassification classification);

    /**
     * 检查部门是否有权限接收指定密级的消息
     *
     * @param departmentId 部门ID
     * @param classification 消息密级
     * @return true表示有权限，false表示无权限
     */
    boolean hasReceivePermission(String departmentId, MessageClassification classification);

    /**
     * 检查发送部门是否有权限向接收部门发送消息
     *
     * @param senderDepartmentId 发送方部门ID
     * @param receiverDepartmentId 接收方部门ID
     * @return true表示有权限，false表示无权限
     */
    boolean hasCrossDepartmentPermission(String senderDepartmentId, String receiverDepartmentId);

    /**
     * 检查部门是否有权限访问指定类型的数据
     *
     * @param departmentId 部门ID
     * @param dataType 数据类型
     * @return true表示有权限，false表示无权限
     */
    boolean hasDataAccessPermission(String departmentId, String dataType);

    /**
     * 检查消费者是否有权限访问消息
     *
     * @param consumerDepartmentId 消费者部门ID
     * @param message 消息对象
     * @return true表示有权限，false表示无权限
     */
    boolean hasMessageAccessPermission(String consumerDepartmentId, io.openmessaging.government.message.SecureMessage message);

    /**
     * 为部门添加发送权限
     *
     * @param departmentId 部门ID
     * @param classification 消息密级
     */
    void addSendPermission(String departmentId, MessageClassification classification);

    /**
     * 为部门添加接收权限
     *
     * @param departmentId 部门ID
     * @param classification 消息密级
     */
    void addReceivePermission(String departmentId, MessageClassification classification);

    /**
     * 为部门添加跨部门发送权限
     *
     * @param senderDepartmentId 发送方部门ID
     * @param receiverDepartmentId 接收方部门ID
     */
    void addCrossDepartmentPermission(String senderDepartmentId, String receiverDepartmentId);

    /**
     * 为部门添加数据访问权限
     *
     * @param departmentId 部门ID
     * @param dataType 数据类型
     */
    void addDataAccessPermission(String departmentId, String dataType);

    /**
     * 移除部门的发送权限
     *
     * @param departmentId 部门ID
     * @param classification 消息密级
     */
    void removeSendPermission(String departmentId, MessageClassification classification);

    /**
     * 移除部门的接收权限
     *
     * @param departmentId 部门ID
     * @param classification 消息密级
     */
    void removeReceivePermission(String departmentId, MessageClassification classification);

    /**
     * 移除部门的跨部门发送权限
     *
     * @param senderDepartmentId 发送方部门ID
     * @param receiverDepartmentId 接收方部门ID
     */
    void removeCrossDepartmentPermission(String senderDepartmentId, String receiverDepartmentId);

    /**
     * 移除部门的数据访问权限
     *
     * @param departmentId 部门ID
     * @param dataType 数据类型
     */
    void removeDataAccessPermission(String departmentId, String dataType);

    /**
     * 获取部门的所有发送权限
     *
     * @param departmentId 部门ID
     * @return 消息密级集合
     */
    Set<MessageClassification> getSendPermissions(String departmentId);

    /**
     * 获取部门的所有接收权限
     *
     * @param departmentId 部门ID
     * @return 消息密级集合
     */
    Set<MessageClassification> getReceivePermissions(String departmentId);

    /**
     * 获取部门可以发送消息的目标部门列表
     *
     * @param departmentId 部门ID
     * @return 目标部门ID列表
     */
    List<String> getAuthorizedReceiverDepartments(String departmentId);

    /**
     * 获取部门可以访问的数据类型列表
     *
     * @param departmentId 部门ID
     * @return 数据类型列表
     */
    List<String> getDataAccessPermissions(String departmentId);

    /**
     * 检查部门是否存在
     *
     * @param departmentId 部门ID
     * @return true表示存在，false表示不存在
     */
    boolean departmentExists(String departmentId);

    /**
     * 注册部门
     *
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @return true表示注册成功，false表示部门已存在
     */
    boolean registerDepartment(String departmentId, String departmentName);

    /**
     * 获取部门名称
     *
     * @param departmentId 部门ID
     * @return 部门名称
     */
    String getDepartmentName(String departmentId);

    /**
     * 获取所有部门列表
     *
     * @return 部门ID列表
     */
    List<String> getAllDepartments();

    /**
     * 权限变更监听器接口
     */
    interface PermissionChangeListener {
        /**
         * 当权限发生变更时触发
         *
         * @param departmentId 部门ID
         * @param permissionType 权限类型（如"send", "receive", "cross_department", "data_access"）
         * @param action 变更动作（如"add", "remove"）
         * @param details 变更详情
         */
        void onPermissionChanged(String departmentId, String permissionType, String action, Object details);
    }

    /**
     * 注册权限变更监听器
     *
     * @param listener 权限变更监听器
     */
    void addPermissionChangeListener(PermissionChangeListener listener);

    /**
     * 移除权限变更监听器
     *
     * @param listener 权限变更监听器
     */
    void removePermissionChangeListener(PermissionChangeListener listener);
}