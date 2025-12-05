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

package io.openmessaging.government.audit;

import io.openmessaging.government.security.MessageClassification;
import java.util.List;
import java.util.Map;
import java.util.Date;

/**
 * 审计日志服务接口
 * 用于记录消息交换的审计日志
 */
public interface AuditLogService {

    /**
     * 记录消息发送审计日志
     *
     * @param messageId 消息ID
     * @param producerId 生产者ID
     * @param senderDepartmentId 发送方部门ID
     * @param senderDepartmentName 发送方部门名称
     * @param receiverDepartmentId 接收方部门ID
     * @param receiverDepartmentName 接收方部门名称
     * @param classification 消息密级
     * @param dataType 数据类型
     * @param messageSize 消息大小（字节）
     * @param result 发送结果（success/failed）
     * @param errorMessage 错误信息（如果发送失败）
     * @return 审计日志ID
     */
    String logMessageSend(String messageId, String producerId, 
                         String senderDepartmentId, String senderDepartmentName,
                         String receiverDepartmentId, String receiverDepartmentName,
                         MessageClassification classification, String dataType,
                         int messageSize, String result, String errorMessage);

    /**
     * 记录消息接收审计日志
     *
     * @param messageId 消息ID
     * @param consumerId 消费者ID
     * @param receiverDepartmentId 接收方部门ID
     * @param receiverDepartmentName 接收方部门名称
     * @param classification 消息密级
     * @param dataType 数据类型
     * @param result 接收结果（success/failed/permission_denied/classification_filtered）
     * @param errorMessage 错误信息（如果接收失败）
     * @return 审计日志ID
     */
    String logMessageReceive(String messageId, String consumerId,
                            String receiverDepartmentId, String receiverDepartmentName,
                            MessageClassification classification, String dataType,
                            String result, String errorMessage);

    /**
     * 记录消息确认审计日志
     *
     * @param messageId 消息ID
     * @param consumerId 消费者ID
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @param result 确认结果（success/failed）
     * @param errorMessage 错误信息（如果确认失败）
     * @return 审计日志ID
     */
    String logMessageAck(String messageId, String consumerId,
                        String departmentId, String departmentName,
                        String result, String errorMessage);

    /**
     * 记录权限校验审计日志
     *
     * @param clientId 客户端ID
     * @param clientType 客户端类型（producer/consumer）
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @param messageId 消息ID
     * @param permissionType 权限类型（send/receive/cross_department/data_access）
     * @param result 校验结果（granted/denied）
     * @param reason 校验原因
     * @return 审计日志ID
     */
    String logPermissionCheck(String clientId, String clientType,
                             String departmentId, String departmentName,
                             String messageId, String permissionType,
                             String result, String reason);

    /**
     * 记录系统操作审计日志
     *
     * @param operatorId 操作人员ID
     * @param operatorName 操作人员名称
     * @param operationType 操作类型（如"create_department", "add_permission", "remove_permission"等）
     * @param operationDetails 操作详情
     * @param result 操作结果（success/failed）
     * @param errorMessage 错误信息（如果操作失败）
     * @return 审计日志ID
     */
    String logSystemOperation(String operatorId, String operatorName,
                             String operationType, Map<String, Object> operationDetails,
                             String result, String errorMessage);

    /**
     * 根据条件查询审计日志
     *
     * @param queryConditions 查询条件
     * @param pageNum 页码（从1开始）
     * @param pageSize 每页大小
     * @return 审计日志列表
     */
    List<AuditLog> queryAuditLogs(AuditLogQueryConditions queryConditions,
                                 int pageNum, int pageSize);

    /**
     * 根据ID查询审计日志
     *
     * @param logId 审计日志ID
     * @return 审计日志对象
     */
    AuditLog getAuditLogById(String logId);

    /**
     * 获取审计日志总数
     *
     * @param queryConditions 查询条件
     * @return 日志总数
     */
    long getAuditLogCount(AuditLogQueryConditions queryConditions);

    /**
     * 导出审计日志
     *
     * @param queryConditions 查询条件
     * @param format 导出格式（如"csv", "json", "xml"）
     * @return 导出的日志数据
     */
    byte[] exportAuditLogs(AuditLogQueryConditions queryConditions, String format);

    /**
     * 清理过期的审计日志
     *
     * @param retentionDays 保留天数，超过该天数的日志将被清理
     * @return 被清理的日志数量
     */
    long cleanExpiredLogs(int retentionDays);

    /**
     * 审计日志查询条件类
     */
    class AuditLogQueryConditions {
        private String logType; // 日志类型：message_send/message_receive/message_ack/permission_check/system_operation
        private Date startTime; // 开始时间
        private Date endTime; // 结束时间
        private String departmentId; // 部门ID
        private String clientId; // 客户端ID
        private String messageId; // 消息ID
        private String result; // 操作结果
        private MessageClassification classification; // 消息密级
        private String dataType; // 数据类型

        // Getter和Setter方法
        public String getLogType() { return logType; }
        public void setLogType(String logType) { this.logType = logType; }
        public Date getStartTime() { return startTime; }
        public void setStartTime(Date startTime) { this.startTime = startTime; }
        public Date getEndTime() { return endTime; }
        public void setEndTime(Date endTime) { this.endTime = endTime; }
        public String getDepartmentId() { return departmentId; }
        public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
        public String getClientId() { return clientId; }
        public void setClientId(String clientId) { this.clientId = clientId; }
        public String getMessageId() { return messageId; }
        public void setMessageId(String messageId) { this.messageId = messageId; }
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
        public MessageClassification getClassification() { return classification; }
        public void setClassification(MessageClassification classification) { this.classification = classification; }
        public String getDataType() { return dataType; }
        public void setDataType(String dataType) { this.dataType = dataType; }
    }

    /**
     * 审计日志类
     */
    class AuditLog {
        private String logId; // 日志ID
        private String logType; // 日志类型
        private Date timestamp; // 时间戳
        private String clientId; // 客户端ID
        private String clientType; // 客户端类型
        private String departmentId; // 部门ID
        private String departmentName; // 部门名称
        private String messageId; // 消息ID
        private MessageClassification classification; // 消息密级
        private String dataType; // 数据类型
        private String senderDepartmentId; // 发送方部门ID
        private String senderDepartmentName; // 发送方部门名称
        private String receiverDepartmentId; // 接收方部门ID
        private String receiverDepartmentName; // 接收方部门名称
        private String operationType; // 操作类型
        private Map<String, Object> operationDetails; // 操作详情
        private String result; // 操作结果
        private String errorMessage; // 错误信息
        private int messageSize; // 消息大小

        // Getter和Setter方法
        public String getLogId() { return logId; }
        public void setLogId(String logId) { this.logId = logId; }
        public String getLogType() { return logType; }
        public void setLogType(String logType) { this.logType = logType; }
        public Date getTimestamp() { return timestamp; }
        public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
        public String getClientId() { return clientId; }
        public void setClientId(String clientId) { this.clientId = clientId; }
        public String getClientType() { return clientType; }
        public void setClientType(String clientType) { this.clientType = clientType; }
        public String getDepartmentId() { return departmentId; }
        public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
        public String getDepartmentName() { return departmentName; }
        public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
        public String getMessageId() { return messageId; }
        public void setMessageId(String messageId) { this.messageId = messageId; }
        public MessageClassification getClassification() { return classification; }
        public void setClassification(MessageClassification classification) { this.classification = classification; }
        public String getDataType() { return dataType; }
        public void setDataType(String dataType) { this.dataType = dataType; }
        public String getSenderDepartmentId() { return senderDepartmentId; }
        public void setSenderDepartmentId(String senderDepartmentId) { this.senderDepartmentId = senderDepartmentId; }
        public String getSenderDepartmentName() { return senderDepartmentName; }
        public void setSenderDepartmentName(String senderDepartmentName) { this.senderDepartmentName = senderDepartmentName; }
        public String getReceiverDepartmentId() { return receiverDepartmentId; }
        public void setReceiverDepartmentId(String receiverDepartmentId) { this.receiverDepartmentId = receiverDepartmentId; }
        public String getReceiverDepartmentName() { return receiverDepartmentName; }
        public void setReceiverDepartmentName(String receiverDepartmentName) { this.receiverDepartmentName = receiverDepartmentName; }
        public String getOperationType() { return operationType; }
        public void setOperationType(String operationType) { this.operationType = operationType; }
        public Map<String, Object> getOperationDetails() { return operationDetails; }
        public void setOperationDetails(Map<String, Object> operationDetails) { this.operationDetails = operationDetails; }
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        public int getMessageSize() { return messageSize; }
        public void setMessageSize(int messageSize) { this.messageSize = messageSize; }
    }
}