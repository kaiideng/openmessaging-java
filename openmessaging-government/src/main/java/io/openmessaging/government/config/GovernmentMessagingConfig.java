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

package io.openmessaging.government.config;

import io.openmessaging.government.security.MessageClassification;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/**
 * 政务消息交换平台配置类
 * 管理平台的各种配置参数
 */
public class GovernmentMessagingConfig {
    // 配置属性名常量
    public static final String OMS_GOVERNMENT_ENABLED = "oms.government.enabled";
    public static final String OMS_GOVERNMENT_DEFAULT_CLASSIFICATION = "oms.government.default.classification";
    public static final String OMS_GOVERNMENT_ENCRYPT_ENABLED = "oms.government.encrypt.enabled";
    public static final String OMS_GOVERNMENT_ENCRYPT_KEY = "oms.government.encrypt.key";
    public static final String OMS_GOVERNMENT_ENCRYPT_IV = "oms.government.encrypt.iv";
    public static final String OMS_GOVERNMENT_PERMISSION_CHECK_ENABLED = "oms.government.permission.check.enabled";
    public static final String OMS_GOVERNMENT_AUDIT_LOG_ENABLED = "oms.government.audit.log.enabled";
    public static final String OMS_GOVERNMENT_AUDIT_LOG_RETENTION_DAYS = "oms.government.audit.log.retention.days";
    public static final String OMS_GOVERNMENT_DEPARTMENT_ID = "oms.government.department.id";
    public static final String OMS_GOVERNMENT_DEPARTMENT_NAME = "oms.government.department.name";
    public static final String OMS_GOVERNMENT_MESSAGE_TIMEOUT = "oms.government.message.timeout";
    public static final String OMS_GOVERNMENT_MESSAGE_SIZE_LIMIT = "oms.government.message.size.limit";
    public static final String OMS_GOVERNMENT_CONNECTION_POOL_SIZE = "oms.government.connection.pool.size";
    public static final String OMS_GOVERNMENT_MAX_CONCURRENT_CONSUMERS = "oms.government.max.concurrent.consumers";
    public static final String OMS_GOVERNMENT_HEARTBEAT_INTERVAL = "oms.government.heartbeat.interval";

    // 默认配置值
    private static final boolean DEFAULT_ENABLED = true;
    private static final MessageClassification DEFAULT_CLASSIFICATION = MessageClassification.CONFIDENTIAL;
    private static final boolean DEFAULT_ENCRYPT_ENABLED = true;
    private static final boolean DEFAULT_PERMISSION_CHECK_ENABLED = true;
    private static final boolean DEFAULT_AUDIT_LOG_ENABLED = true;
    private static final int DEFAULT_AUDIT_LOG_RETENTION_DAYS = 90;
    private static final long DEFAULT_MESSAGE_TIMEOUT = 30000; // 30秒
    private static final int DEFAULT_MESSAGE_SIZE_LIMIT = 1024 * 1024; // 1MB
    private static final int DEFAULT_CONNECTION_POOL_SIZE = 20;
    private static final int DEFAULT_MAX_CONCURRENT_CONSUMERS = 10;
    private static final long DEFAULT_HEARTBEAT_INTERVAL = 10000; // 10秒

    // 配置属性
    private boolean enabled;
    private MessageClassification defaultClassification;
    private boolean encryptEnabled;
    private byte[] encryptKey;
    private byte[] encryptIv;
    private boolean permissionCheckEnabled;
    private boolean auditLogEnabled;
    private int auditLogRetentionDays;
    private String departmentId;
    private String departmentName;
    private long messageTimeout;
    private int messageSizeLimit;
    private int connectionPoolSize;
    private int maxConcurrentConsumers;
    private long heartbeatInterval;

    /**
     * 从Properties创建配置
     *
     * @param properties 属性配置
     * @return GovernmentMessagingConfig实例
     */
    public static GovernmentMessagingConfig fromProperties(Properties properties) {
        GovernmentMessagingConfig config = new GovernmentMessagingConfig();
        
        // 基础配置
        config.setEnabled(getBooleanProperty(properties, OMS_GOVERNMENT_ENABLED, DEFAULT_ENABLED));
        
        // 密级配置
        String classificationStr = properties.getProperty(OMS_GOVERNMENT_DEFAULT_CLASSIFICATION);
        if (classificationStr != null) {
            try {
                config.setDefaultClassification(MessageClassification.valueOf(classificationStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                config.setDefaultClassification(DEFAULT_CLASSIFICATION);
            }
        } else {
            config.setDefaultClassification(DEFAULT_CLASSIFICATION);
        }
        
        // 加密配置
        config.setEncryptEnabled(getBooleanProperty(properties, OMS_GOVERNMENT_ENCRYPT_ENABLED, DEFAULT_ENCRYPT_ENABLED));
        
        // 权限校验配置
        config.setPermissionCheckEnabled(getBooleanProperty(properties, OMS_GOVERNMENT_PERMISSION_CHECK_ENABLED, DEFAULT_PERMISSION_CHECK_ENABLED));
        
        // 审计日志配置
        config.setAuditLogEnabled(getBooleanProperty(properties, OMS_GOVERNMENT_AUDIT_LOG_ENABLED, DEFAULT_AUDIT_LOG_ENABLED));
        config.setAuditLogRetentionDays(getIntProperty(properties, OMS_GOVERNMENT_AUDIT_LOG_RETENTION_DAYS, DEFAULT_AUDIT_LOG_RETENTION_DAYS));
        
        // 部门信息
        config.setDepartmentId(properties.getProperty(OMS_GOVERNMENT_DEPARTMENT_ID));
        config.setDepartmentName(properties.getProperty(OMS_GOVERNMENT_DEPARTMENT_NAME));
        
        // 消息配置
        config.setMessageTimeout(getLongProperty(properties, OMS_GOVERNMENT_MESSAGE_TIMEOUT, DEFAULT_MESSAGE_TIMEOUT));
        config.setMessageSizeLimit(getIntProperty(properties, OMS_GOVERNMENT_MESSAGE_SIZE_LIMIT, DEFAULT_MESSAGE_SIZE_LIMIT));
        
        // 连接池配置
        config.setConnectionPoolSize(getIntProperty(properties, OMS_GOVERNMENT_CONNECTION_POOL_SIZE, DEFAULT_CONNECTION_POOL_SIZE));
        config.setMaxConcurrentConsumers(getIntProperty(properties, OMS_GOVERNMENT_MAX_CONCURRENT_CONSUMERS, DEFAULT_MAX_CONCURRENT_CONSUMERS));
        
        // 心跳配置
        config.setHeartbeatInterval(getLongProperty(properties, OMS_GOVERNMENT_HEARTBEAT_INTERVAL, DEFAULT_HEARTBEAT_INTERVAL));
        
        return config;
    }

    /**
     * 将配置转换为Properties
     *
     * @return Properties实例
     */
    public Properties toProperties() {
        Properties properties = new Properties();
        
        properties.setProperty(OMS_GOVERNMENT_ENABLED, String.valueOf(enabled));
        properties.setProperty(OMS_GOVERNMENT_DEFAULT_CLASSIFICATION, defaultClassification.name());
        properties.setProperty(OMS_GOVERNMENT_ENCRYPT_ENABLED, String.valueOf(encryptEnabled));
        properties.setProperty(OMS_GOVERNMENT_PERMISSION_CHECK_ENABLED, String.valueOf(permissionCheckEnabled));
        properties.setProperty(OMS_GOVERNMENT_AUDIT_LOG_ENABLED, String.valueOf(auditLogEnabled));
        properties.setProperty(OMS_GOVERNMENT_AUDIT_LOG_RETENTION_DAYS, String.valueOf(auditLogRetentionDays));
        
        if (departmentId != null) {
            properties.setProperty(OMS_GOVERNMENT_DEPARTMENT_ID, departmentId);
        }
        if (departmentName != null) {
            properties.setProperty(OMS_GOVERNMENT_DEPARTMENT_NAME, departmentName);
        }
        
        properties.setProperty(OMS_GOVERNMENT_MESSAGE_TIMEOUT, String.valueOf(messageTimeout));
        properties.setProperty(OMS_GOVERNMENT_MESSAGE_SIZE_LIMIT, String.valueOf(messageSizeLimit));
        properties.setProperty(OMS_GOVERNMENT_CONNECTION_POOL_SIZE, String.valueOf(connectionPoolSize));
        properties.setProperty(OMS_GOVERNMENT_MAX_CONCURRENT_CONSUMERS, String.valueOf(maxConcurrentConsumers));
        properties.setProperty(OMS_GOVERNMENT_HEARTBEAT_INTERVAL, String.valueOf(heartbeatInterval));
        
        return properties;
    }

    // 获取Boolean类型属性的工具方法
    private static boolean getBooleanProperty(Properties properties, String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }

    // 获取Integer类型属性的工具方法
    private static int getIntProperty(Properties properties, String key, int defaultValue) {
        String value = properties.getProperty(key);
        try {
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // 获取Long类型属性的工具方法
    private static long getLongProperty(Properties properties, String key, long defaultValue) {
        String value = properties.getProperty(key);
        try {
            return value != null ? Long.parseLong(value) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // Getter和Setter方法
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public MessageClassification getDefaultClassification() {
        return defaultClassification;
    }

    public void setDefaultClassification(MessageClassification defaultClassification) {
        this.defaultClassification = defaultClassification;
    }

    public boolean isEncryptEnabled() {
        return encryptEnabled;
    }

    public void setEncryptEnabled(boolean encryptEnabled) {
        this.encryptEnabled = encryptEnabled;
    }

    public byte[] getEncryptKey() {;
        return encryptKey;
    }

    public void setEncryptKey(byte[] encryptKey) {;
        this.encryptKey = encryptKey;
    }

    public byte[] getEncryptIv() {;
        return encryptIv;
    }

    public void setEncryptIv(byte[] encryptIv) {;
        this.encryptIv = encryptIv;
    }

    public boolean isPermissionCheckEnabled() {;
        return permissionCheckEnabled;
    }

    public void setPermissionCheckEnabled(boolean permissionCheckEnabled) {;
        this.permissionCheckEnabled = permissionCheckEnabled;
    }

    public boolean isAuditLogEnabled() {;
        return auditLogEnabled;
    }

    public void setAuditLogEnabled(boolean auditLogEnabled) {;
        this.auditLogEnabled = auditLogEnabled;
    }

    public int getAuditLogRetentionDays() {;
        return auditLogRetentionDays;
    }

    public void setAuditLogRetentionDays(int auditLogRetentionDays) {;
        this.auditLogRetentionDays = auditLogRetentionDays;
    }

    public String getDepartmentId() {;
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {;
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {;
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {;
        this.departmentName = departmentName;
    }

    public long getMessageTimeout() {;
        return messageTimeout;
    }

    public void setMessageTimeout(long messageTimeout) {;
        this.messageTimeout = messageTimeout;
    }

    public int getMessageSizeLimit() {;
        return messageSizeLimit;
    }

    public void setMessageSizeLimit(int messageSizeLimit) {;
        this.messageSizeLimit = messageSizeLimit;
    }

    public int getConnectionPoolSize() {;
        return connectionPoolSize;
    }

    public void setConnectionPoolSize(int connectionPoolSize) {;
        this.connectionPoolSize = connectionPoolSize;
    }

    public int getMaxConcurrentConsumers() {;
        return maxConcurrentConsumers;
    }

    public void setMaxConcurrentConsumers(int maxConcurrentConsumers) {;
        this.maxConcurrentConsumers = maxConcurrentConsumers;
    }

    public long getHeartbeatInterval() {;
        return heartbeatInterval;
    }

    public void setHeartbeatInterval(long heartbeatInterval) {;
        this.heartbeatInterval = heartbeatInterval;
    }
}