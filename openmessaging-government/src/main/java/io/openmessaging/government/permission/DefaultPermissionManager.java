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
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 权限管理服务的默认实现类
 * 基于内存存储权限信息
 */
public class DefaultPermissionManager implements PermissionManager {
    // 部门信息映射：部门ID -> 部门名称
    private final Map<String, String> departments = new ConcurrentHashMap<>();
    
    // 发送权限映射：部门ID -> 允许发送的密级集合
    private final Map<String, Set<MessageClassification>> sendPermissions = new ConcurrentHashMap<>();
    
    // 接收权限映射：部门ID -> 允许接收的密级集合
    private final Map<String, Set<MessageClassification>> receivePermissions = new ConcurrentHashMap<>();
    
    // 跨部门权限映射：发送方部门ID -> 允许接收的部门ID集合
    private final Map<String, Set<String>> crossDepartmentPermissions = new ConcurrentHashMap<>();
    
    // 数据访问权限映射：部门ID -> 允许访问的数据类型集合
    private final Map<String, Set<String>> dataAccessPermissions = new ConcurrentHashMap<>();
    
    // 权限变更监听器列表
    private final List<PermissionChangeListener> listeners = new CopyOnWriteArrayList<>();

    public DefaultPermissionManager() {
        // 默认添加一些基础权限配置
        initializeDefaultPermissions();
    }

    /**
     * 初始化默认权限配置
     */
    private void initializeDefaultPermissions() {
        // 注册默认部门
        registerDepartment("default", "默认部门");
        registerDepartment("dept001", "部门001");
        registerDepartment("dept002", "部门002");
        
        // 为默认部门添加基础权限
        addSendPermission("default", MessageClassification.INTERNAL);
        addSendPermission("default", MessageClassification.CONFIDENTIAL);
        addReceivePermission("default", MessageClassification.INTERNAL);
        addReceivePermission("default", MessageClassification.CONFIDENTIAL);
        addDataAccessPermission("default", "common");
    }

    @Override
    public boolean hasSendPermission(String departmentId, MessageClassification classification) {
        if (!departmentExists(departmentId) || classification == null) {
            return false;
        }
        
        Set<MessageClassification> permissions = sendPermissions.get(departmentId);
        return permissions != null && permissions.contains(classification);
    }

    @Override
    public boolean hasReceivePermission(String departmentId, MessageClassification classification) {
        if (!departmentExists(departmentId) || classification == null) {
            return false;
        }
        
        Set<MessageClassification> permissions = receivePermissions.get(departmentId);
        return permissions != null && permissions.contains(classification);
    }

    @Override
    public boolean hasCrossDepartmentPermission(String senderDepartmentId, String receiverDepartmentId) {
        if (!departmentExists(senderDepartmentId) || !departmentExists(receiverDepartmentId)) {
            return false;
        }
        
        // 同一部门默认允许
        if (senderDepartmentId.equals(receiverDepartmentId)) {
            return true;
        }
        
        Set<String> permissions = crossDepartmentPermissions.get(senderDepartmentId);
        return permissions != null && permissions.contains(receiverDepartmentId);
    }

    @Override
    public boolean hasDataAccessPermission(String departmentId, String dataType) {
        if (!departmentExists(departmentId) || dataType == null) {
            return false;
        }
        
        Set<String> permissions = dataAccessPermissions.get(departmentId);
        return permissions != null && permissions.contains(dataType);
    }

    @Override
    public boolean hasMessageAccessPermission(String consumerDepartmentId, io.openmessaging.government.message.SecureMessage message) {
        if (!departmentExists(consumerDepartmentId) || message == null) {
            return false;
        }
        
        // 检查接收密级权限
        MessageClassification classification = message.getClassification();
        if (!hasReceivePermission(consumerDepartmentId, classification)) {
            return false;
        }
        
        // 检查跨部门权限
        String senderDepartmentId = message.getSenderDepartmentId();
        if (senderDepartmentId != null && !hasCrossDepartmentPermission(senderDepartmentId, consumerDepartmentId)) {
            return false;
        }
        
        // 检查数据访问权限
        List<String> dataAccessPermissions = message.getDataAccessPermissions();
        if (dataAccessPermissions != null && !dataAccessPermissions.isEmpty()) {
            for (String dataType : dataAccessPermissions) {
                if (!hasDataAccessPermission(consumerDepartmentId, dataType)) {
                    return false;
                }
            }
        }
        
        return true;
    }

    @Override
    public void addSendPermission(String departmentId, MessageClassification classification) {
        if (!departmentExists(departmentId) || classification == null) {
            return;
        }
        
        sendPermissions.computeIfAbsent(departmentId, k -> ConcurrentHashMap.newKeySet())
                      .add(classification);
        
        notifyPermissionChange(departmentId, "send", "add", classification);
    }

    @Override
    public void addReceivePermission(String departmentId, MessageClassification classification) {
        if (!departmentExists(departmentId) || classification == null) {
            return;
        }
        
        receivePermissions.computeIfAbsent(departmentId, k -> ConcurrentHashMap.newKeySet())
                         .add(classification);
        
        notifyPermissionChange(departmentId, "receive", "add", classification);
    }

    @Override
    public void addCrossDepartmentPermission(String senderDepartmentId, String receiverDepartmentId) {
        if (!departmentExists(senderDepartmentId) || !departmentExists(receiverDepartmentId)) {
            return;
        }
        
        crossDepartmentPermissions.computeIfAbsent(senderDepartmentId, k -> ConcurrentHashMap.newKeySet())
                                 .add(receiverDepartmentId);
        
        notifyPermissionChange(senderDepartmentId, "cross_department", "add", receiverDepartmentId);
    }

    @Override
    public void addDataAccessPermission(String departmentId, String dataType) {
        if (!departmentExists(departmentId) || dataType == null) {
            return;
        }
        
        dataAccessPermissions.computeIfAbsent(departmentId, k -> ConcurrentHashMap.newKeySet())
                            .add(dataType);
        
        notifyPermissionChange(departmentId, "data_access", "add", dataType);
    }

    @Override
    public void removeSendPermission(String departmentId, MessageClassification classification) {
        if (!departmentExists(departmentId) || classification == null) {
            return;
        }
        
        Set<MessageClassification> permissions = sendPermissions.get(departmentId);
        if (permissions != null) {
            permissions.remove(classification);
            notifyPermissionChange(departmentId, "send", "remove", classification);
        }
    }

    @Override
    public void removeReceivePermission(String departmentId, MessageClassification classification) {
        if (!departmentExists(departmentId) || classification == null) {
            return;
        }
        
        Set<MessageClassification> permissions = receivePermissions.get(departmentId);
        if (permissions != null) {
            permissions.remove(classification);
            notifyPermissionChange(departmentId, "receive", "remove", classification);
        }
    }

    @Override
    public void removeCrossDepartmentPermission(String senderDepartmentId, String receiverDepartmentId) {
        if (!departmentExists(senderDepartmentId) || !departmentExists(receiverDepartmentId)) {
            return;
        }
        
        Set<String> permissions = crossDepartmentPermissions.get(senderDepartmentId);
        if (permissions != null) {
            permissions.remove(receiverDepartmentId);
            notifyPermissionChange(senderDepartmentId, "cross_department", "remove", receiverDepartmentId);
        }
    }

    @Override
    public void removeDataAccessPermission(String departmentId, String dataType) {
        if (!departmentExists(departmentId) || dataType == null) {
            return;
        }
        
        Set<String> permissions = dataAccessPermissions.get(departmentId);
        if (permissions != null) {
            permissions.remove(dataType);
            notifyPermissionChange(departmentId, "data_access", "remove", dataType);
        }
    }

    @Override
    public Set<MessageClassification> getSendPermissions(String departmentId) {
        if (!departmentExists(departmentId)) {
            return Collections.emptySet();
        }
        
        Set<MessageClassification> permissions = sendPermissions.get(departmentId);
        return permissions != null ? Collections.unmodifiableSet(permissions) : Collections.emptySet();
    }

    @Override
    public Set<MessageClassification> getReceivePermissions(String departmentId) {
        if (!departmentExists(departmentId)) {
            return Collections.emptySet();
        }
        
        Set<MessageClassification> permissions = receivePermissions.get(departmentId);
        return permissions != null ? Collections.unmodifiableSet(permissions) : Collections.emptySet();
    }

    @Override
    public List<String> getAuthorizedReceiverDepartments(String departmentId) {
        if (!departmentExists(departmentId)) {
            return Collections.emptyList();
        }
        
        Set<String> permissions = crossDepartmentPermissions.get(departmentId);
        return permissions != null ? new ArrayList<>(permissions) : Collections.emptyList();
    }

    @Override
    public List<String> getDataAccessPermissions(String departmentId) {
        if (!departmentExists(departmentId)) {
            return Collections.emptyList();
        }
        
        Set<String> permissions = dataAccessPermissions.get(departmentId);
        return permissions != null ? new ArrayList<>(permissions) : Collections.emptyList();
    }

    @Override
    public boolean departmentExists(String departmentId) {
        return departmentId != null && departments.containsKey(departmentId);
    }

    @Override
    public boolean registerDepartment(String departmentId, String departmentName) {
        if (departmentId == null || departmentName == null) {
            return false;
        }
        
        return departments.putIfAbsent(departmentId, departmentName) == null;
    }

    @Override
    public String getDepartmentName(String departmentId) {
        return departmentId != null ? departments.get(departmentId) : null;
    }

    @Override
    public List<String> getAllDepartments() {
        return new ArrayList<>(departments.keySet());
    }

    @Override
    public void addPermissionChangeListener(PermissionChangeListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    @Override
    public void removePermissionChangeListener(PermissionChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    /**
     * 通知权限变更
     *
     * @param departmentId 部门ID
     * @param permissionType 权限类型
     * @param action 变更动作
     * @param details 变更详情
     */
    private void notifyPermissionChange(String departmentId, String permissionType, String action, Object details) {
        for (PermissionChangeListener listener : listeners) {
            try {
                listener.onPermissionChanged(departmentId, permissionType, action, details);
            } catch (Exception e) {
                // 捕获异常，避免单个监听器失败影响其他监听器
                e.printStackTrace();
            }
        }
    }
}