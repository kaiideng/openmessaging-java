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

package io.openmessaging.government.demo;

import io.openmessaging.*;
import io.openmessaging.government.*;
import io.openmessaging.government.message.SecureMessage;
import io.openmessaging.government.message.SecureMessageFactory;
import io.openmessaging.government.producer.SecureProducer;
import io.openmessaging.government.consumer.SecureConsumer;
import io.openmessaging.government.security.MessageClassification;
import io.openmessaging.government.crypto.SM4Utils;
import io.openmessaging.government.permission.PermissionManager;
import io.openmessaging.government.audit.AuditLogService;
import io.openmessaging.government.audit.AuditLog;
import io.openmessaging.government.audit.AuditLogQueryConditions;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/**
 * 政务消息交换平台演示类
 * 展示如何使用政务消息交换平台的各种功能
 */
public class GovernmentMessagingDemo {
    public static void main(String[] args) throws Exception {
        // 1. 初始化配置
        Properties properties = new Properties();
        properties.setProperty(OMSContextFactory.OMS_DRIVER, "io.openmessaging.rocketmq.MQDriver");
        properties.setProperty(OMSContextFactory.OMS_ENDPOINTS, "rocketmq://localhost:9876");
        properties.setProperty(GovernmentMessagingConfig.OMS_GOVERNMENT_DEPARTMENT_ID, "dep001");
        properties.setProperty(GovernmentMessagingConfig.OMS_GOVERNMENT_DEPARTMENT_NAME, "示例部门");
        properties.setProperty(GovernmentMessagingConfig.OMS_GOVERNMENT_DEFAULT_CLASSIFICATION, "CONFIDENTIAL");
        properties.setProperty(GovernmentMessagingConfig.OMS_GOVERNMENT_ENCRYPT_ENABLED, "true");
        properties.setProperty(GovernmentMessagingConfig.OMS_GOVERNMENT_PERMISSION_CHECK_ENABLED, "true");
        properties.setProperty(GovernmentMessagingConfig.OMS_GOVERNMENT_AUDIT_LOG_ENABLED, "true");

        // 2. 创建安全消息接入点
        SecureMessagingAccessPoint secureMessagingAccessPoint = GovernmentMessagingAccessPointFactory.create(properties);
        
        // 3. 获取权限管理器和审计日志服务
        PermissionManager permissionManager = secureMessagingAccessPoint.getPermissionManager();
        AuditLogService auditLogService = secureMessagingAccessPoint.getAuditLogService();

        // 4. 配置权限（演示）
        configurePermissions(permissionManager);

        // 5. 创建安全生产者
        SecureProducer secureProducer = secureMessagingAccessPoint.createSecureProducer();
        secureProducer.start();

        // 6. 创建安全消费者
        SecureConsumer secureConsumer = secureMessagingAccessPoint.createSecureConsumer("test_queue");
        secureConsumer.start();

        // 7. 发送安全消息
        sendSecureMessages(secureProducer);

        // 8. 接收安全消息
        receiveSecureMessages(secureConsumer);

        // 9. 查询审计日志
        queryAuditLogs(auditLogService);

        // 10. 关闭资源
        secureProducer.shutdown();
        secureConsumer.shutdown();
        secureMessagingAccessPoint.shutdown();
    }

    /**
     * 配置权限
     */
    private static void configurePermissions(PermissionManager permissionManager) throws Exception {
        // 添加部门
        permissionManager.addDepartment("dep001", "示例部门");
        permissionManager.addDepartment("dep002", "其他部门");
        
        // 配置发送权限
        permissionManager.addSendPermission("dep001", "test_queue");
        permissionManager.addSendPermission("dep002", "test_queue");
        
        // 配置接收权限
        permissionManager.addReceivePermission("dep001", "test_queue");
        permissionManager.addReceivePermission("dep002", "test_queue");
        
        // 配置跨部门权限
        permissionManager.addCrossDepartmentPermission("dep001", "dep002");
        permissionManager.addCrossDepartmentPermission("dep002", "dep001");
        
        // 配置数据访问权限
        permissionManager.addDataAccessPermission("dep001", "person_info");
        permissionManager.addDataAccessPermission("dep002", "person_info");
    }

    /**
     * 发送安全消息
     */
    private static void sendSecureMessages(SecureProducer secureProducer) throws Exception {
        // 创建不同密级的消息
        SecureMessage secretMessage = secureProducer.createMessage("test_queue", 
            "这是一条秘密消息".getBytes(), 
            MessageClassification.SECRET, 
            "dep001", "示例部门", 
            "dep002", "其他部门");
        secretMessage.setDataType("person_info");
        
        SecureMessage confidentialMessage = secureProducer.createMessage("test_queue", 
            "这是一条机密消息".getBytes(), 
            MessageClassification.CONFIDENTIAL, 
            "dep001", "示例部门", 
            "dep002", "其他部门");
        confidentialMessage.setDataType("document");
        
        // 发送消息
        System.out.println("发送秘密消息: " + new String(secretMessage.getData()));
        secureProducer.send(secretMessage);
        
        System.out.println("发送机密消息: " + new String(confidentialMessage.getData()));
        secureProducer.send(confidentialMessage);
        
        // 异步发送消息
        secureProducer.sendAsync(confidentialMessage, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {;
                System.out.println("异步发送成功: " + sendResult.messageId());
            }

            @Override
            public void onException(OMSException e) {;
                System.err.println("异步发送失败: " + e.getMessage());
            }
        });
    }

    /**
     * 接收安全消息
     */
    private static void receiveSecureMessages(SecureConsumer secureConsumer) throws Exception {
        System.out.println("开始接收消息...");
        
        // 接收消息
        for (int i = 0; i < 3; i++) {
            SecureMessage message = secureConsumer.receive(1000, TimeUnit.MILLISECONDS);
            if (message != null) {
                System.out.println("收到消息:");
                System.out.println("  消息ID: " + message.messageId());
                System.out.println("  密级: " + message.getClassification());
                System.out.println("  发送方部门: " + message.getSenderDepartmentId() + " - " + message.getSenderDepartmentName());
                System.out.println("  接收方部门: " + message.getReceiverDepartmentId() + " - " + message.getReceiverDepartmentName());
                System.out.println("  数据类型: " + message.getDataType());
                System.out.println("  消息内容: " + new String(message.getData()));
                
                // 确认消息
                secureConsumer.ack(message.messageId());
                System.out.println("  消息已确认");
            }
        }
    }

    /**
     * 查询审计日志
     */
    private static void queryAuditLogs(AuditLogService auditLogService) throws Exception {
        System.out.println("\n查询审计日志...");
        
        // 创建查询条件
        AuditLogQueryConditions conditions = new AuditLogQueryConditions();
        conditions.setLogType("message_send");
        conditions.setDepartmentId("dep001");
        
        // 查询日志
        List<AuditLog> logs = auditLogService.queryAuditLogs(conditions, 1, 10);
        System.out.println("查询到 " + logs.size() + " 条发送日志:");
        
        for (AuditLog log : logs) {
            System.out.println("  日志ID: " + log.getLogId());
            System.out.println("  时间: " + log.getTimestamp());
            System.out.println("  消息ID: " + log.getMessageId());
            System.out.println("  密级: " + log.getClassification());
            System.out.println("  结果: " + log.getResult());
        }
        
        // 查询接收日志
        conditions.setLogType("message_receive");
        logs = auditLogService.queryAuditLogs(conditions, 1, 10);
        System.out.println("\n查询到 " + logs.size() + " 条接收日志:");
        
        for (AuditLog log : logs) {
            System.out.println("  日志ID: " + log.getLogId());
            System.out.println("  时间: " + log.getTimestamp());
            System.out.println("  消息ID: " + log.getMessageId());
            System.out.println("  结果: " + log.getResult());
        }
    }
}