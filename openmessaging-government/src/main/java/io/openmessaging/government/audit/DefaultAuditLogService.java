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
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * 审计日志服务的默认实现类
 * 基于内存存储审计日志
 */
public class DefaultAuditLogService implements AuditLogService {
    private final ConcurrentLinkedQueue<AuditLog> auditLogs = new ConcurrentLinkedQueue<>();
    private final AtomicLong logIdGenerator = new AtomicLong(0);
    private final ObjectMapper objectMapper;
    private static final int DEFAULT_RETENTION_DAYS = 90; // 默认保留90天日志

    public DefaultAuditLogService() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public String logMessageSend(String messageId, String producerId,
                               String senderDepartmentId, String senderDepartmentName,
                               String receiverDepartmentId, String receiverDepartmentName,
                               MessageClassification classification, String dataType,
                               int messageSize, String result, String errorMessage) {
        AuditLog log = new AuditLog();
        log.setLogId(generateLogId());
        log.setLogType("message_send");
        log.setTimestamp(new Date());
        log.setClientId(producerId);
        log.setClientType("producer");
        log.setDepartmentId(senderDepartmentId);
        log.setDepartmentName(senderDepartmentName);
        log.setMessageId(messageId);
        log.setClassification(classification);
        log.setDataType(dataType);
        log.setSenderDepartmentId(senderDepartmentId);
        log.setSenderDepartmentName(senderDepartmentName);
        log.setReceiverDepartmentId(receiverDepartmentId);
        log.setReceiverDepartmentName(receiverDepartmentName);
        log.setResult(result);
        log.setErrorMessage(errorMessage);
        log.setMessageSize(messageSize);

        auditLogs.offer(log);
        return log.getLogId();
    }

    @Override
    public String logMessageReceive(String messageId, String consumerId,
                                  String receiverDepartmentId, String receiverDepartmentName,
                                  MessageClassification classification, String dataType,
                                  String result, String errorMessage) {
        AuditLog log = new AuditLog();
        log.setLogId(generateLogId());
        log.setLogType("message_receive");
        log.setTimestamp(new Date());
        log.setClientId(consumerId);
        log.setClientType("consumer");
        log.setDepartmentId(receiverDepartmentId);
        log.setDepartmentName(receiverDepartmentName);
        log.setMessageId(messageId);
        log.setClassification(classification);
        log.setDataType(dataType);
        log.setReceiverDepartmentId(receiverDepartmentId);
        log.setReceiverDepartmentName(receiverDepartmentName);
        log.setResult(result);
        log.setErrorMessage(errorMessage);

        auditLogs.offer(log);
        return log.getLogId();
    }

    @Override
    public String logMessageAck(String messageId, String consumerId,
                              String departmentId, String departmentName,
                              String result, String errorMessage) {
        AuditLog log = new AuditLog();
        log.setLogId(generateLogId());
        log.setLogType("message_ack");
        log.setTimestamp(new Date());
        log.setClientId(consumerId);
        log.setClientType("consumer");
        log.setDepartmentId(departmentId);
        log.setDepartmentName(departmentName);
        log.setMessageId(messageId);
        log.setResult(result);
        log.setErrorMessage(errorMessage);

        auditLogs.offer(log);
        return log.getLogId();
    }

    @Override
    public String logPermissionCheck(String clientId, String clientType,
                                   String departmentId, String departmentName,
                                   String messageId, String permissionType,
                                   String result, String reason) {
        AuditLog log = new AuditLog();
        log.setLogId(generateLogId());
        log.setLogType("permission_check");
        log.setTimestamp(new Date());
        log.setClientId(clientId);
        log.setClientType(clientType);
        log.setDepartmentId(departmentId);
        log.setDepartmentName(departmentName);
        log.setMessageId(messageId);
        log.setOperationType(permissionType);
        log.setResult(result);
        log.setErrorMessage(reason);

        auditLogs.offer(log);
        return log.getLogId();
    }

    @Override
    public String logSystemOperation(String operatorId, String operatorName,
                                   String operationType, Map<String, Object> operationDetails,
                                   String result, String errorMessage) {
        AuditLog log = new AuditLog();
        log.setLogId(generateLogId());
        log.setLogType("system_operation");
        log.setTimestamp(new Date());
        log.setClientId(operatorId);
        log.setClientType("system");
        log.setDepartmentName(operatorName);
        log.setOperationType(operationType);
        log.setOperationDetails(operationDetails);
        log.setResult(result);
        log.setErrorMessage(errorMessage);

        auditLogs.offer(log);
        return log.getLogId();
    }

    @Override
    public List<AuditLog> queryAuditLogs(AuditLogQueryConditions queryConditions,
                                         int pageNum, int pageSize) {
        if (pageNum < 1 || pageSize < 1) {
            return Collections.emptyList();
        }

        List<AuditLog> filteredLogs = auditLogs.stream()
                .filter(log -> matchesCondition(log, queryConditions))
                .sorted(Comparator.comparing(AuditLog::getTimestamp).reversed())
                .collect(Collectors.toList());

        int startIndex = (pageNum - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, filteredLogs.size());

        return startIndex < filteredLogs.size() ? filteredLogs.subList(startIndex, endIndex) : Collections.emptyList();
    }

    @Override
    public AuditLog getAuditLogById(String logId) {
        return auditLogs.stream()
                .filter(log -> log.getLogId().equals(logId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public long getAuditLogCount(AuditLogQueryConditions queryConditions) {
        return auditLogs.stream()
                .filter(log -> matchesCondition(log, queryConditions))
                .count();
    }

    @Override
    public byte[] exportAuditLogs(AuditLogQueryConditions queryConditions, String format) {
        List<AuditLog> filteredLogs = auditLogs.stream()
                .filter(log -> matchesCondition(log, queryConditions))
                .sorted(Comparator.comparing(AuditLog::getTimestamp))
                .collect(Collectors.toList());

        try {
            switch (format.toLowerCase()) {
                case "json":
                    return objectMapper.writeValueAsBytes(filteredLogs);
                case "csv":
                    return exportToCsv(filteredLogs).getBytes(StandardCharsets.UTF_8);
                case "xml":
                    // XML导出实现
                    return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(filteredLogs);
                default:
                    throw new IllegalArgumentException("Unsupported export format: " + format);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to export audit logs", e);
        }
    }

    @Override
    public long cleanExpiredLogs(int retentionDays) {
        if (retentionDays <= 0) {
            retentionDays = DEFAULT_RETENTION_DAYS;
        }

        Date cutoffDate = Date.from(Instant.now().minus(retentionDays, ChronoUnit.DAYS));
        long removedCount = auditLogs.removeIf(log -> log.getTimestamp().before(cutoffDate));
        return removedCount;
    }

    /**
     * 生成唯一的日志ID
     *
     * @return 日志ID
     */
    private String generateLogId() {
        return "audit_" + System.currentTimeMillis() + "_" + logIdGenerator.incrementAndGet();
    }

    /**
     * 检查日志是否匹配查询条件
     *
     * @param log 审计日志
     * @param conditions 查询条件
     * @return true表示匹配，false表示不匹配
     */
    private boolean matchesCondition(AuditLog log, AuditLogQueryConditions conditions) {
        if (conditions == null) {
            return true;
        }

        // 日志类型匹配
        if (conditions.getLogType() != null && !conditions.getLogType().equals(log.getLogType())) {
            return false;
        }

        // 时间范围匹配
        if (conditions.getStartTime() != null && log.getTimestamp().before(conditions.getStartTime())) {
            return false;
        }
        if (conditions.getEndTime() != null && log.getTimestamp().after(conditions.getEndTime())) {
            return false;
        }

        // 部门ID匹配
        if (conditions.getDepartmentId() != null && !conditions.getDepartmentId().equals(log.getDepartmentId())) {
            return false;
        }

        // 客户端ID匹配
        if (conditions.getClientId() != null && !conditions.getClientId().equals(log.getClientId())) {
            return false;
        }

        // 消息ID匹配
        if (conditions.getMessageId() != null && !conditions.getMessageId().equals(log.getMessageId())) {
            return false;
        }

        // 结果匹配
        if (conditions.getResult() != null && !conditions.getResult().equals(log.getResult())) {
            return false;
        }

        // 密级匹配
        if (conditions.getClassification() != null && !conditions.getClassification().equals(log.getClassification())) {
            return false;
        }

        // 数据类型匹配
        if (conditions.getDataType() != null && !conditions.getDataType().equals(log.getDataType())) {
            return false;
        }

        return true;
    }

    /**
     * 将审计日志导出为CSV格式
     *
     * @param logs 审计日志列表
     * @return CSV格式的字符串
     */
    private String exportToCsv(List<AuditLog> logs) {
        StringBuilder csv = new StringBuilder();
        
        // CSV表头
        csv.append("Log ID,Log Type,Timestamp,Client ID,Client Type,Department ID,Department Name,Message ID,Classification,Data Type,Sender Department ID,Sender Department Name,Receiver Department ID,Receiver Department Name,Operation Type,Result,Error Message,Message Size\n");
        
        // CSV内容
        for (AuditLog log : logs) {
            csv.append(escapeCsvField(log.getLogId())).append(",");
            csv.append(escapeCsvField(log.getLogType())).append(",");
            csv.append(escapeCsvField(log.getTimestamp().toString())).append(",");
            csv.append(escapeCsvField(log.getClientId())).append(",");
            csv.append(escapeCsvField(log.getClientType())).append(",");
            csv.append(escapeCsvField(log.getDepartmentId())).append(",");
            csv.append(escapeCsvField(log.getDepartmentName())).append(",");
            csv.append(escapeCsvField(log.getMessageId())).append(",");
            csv.append(escapeCsvField(log.getClassification() != null ? log.getClassification().name() : "")).append(",");
            csv.append(escapeCsvField(log.getDataType())).append(",");
            csv.append(escapeCsvField(log.getSenderDepartmentId())).append(",");
            csv.append(escapeCsvField(log.getSenderDepartmentName())).append(",");
            csv.append(escapeCsvField(log.getReceiverDepartmentId())).append(",");
            csv.append(escapeCsvField(log.getReceiverDepartmentName())).append(",");
            csv.append(escapeCsvField(log.getOperationType())).append(",");
            csv.append(escapeCsvField(log.getResult())).append(",");
            csv.append(escapeCsvField(log.getErrorMessage())).append(",");
            csv.append(log.getMessageSize()).append("\n");
        }
        
        return csv.toString();
    }

    /**
     * 转义CSV字段中的特殊字符
     *
     * @param field 字段值
     * @return 转义后的字段值
     */
    private String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        
        // 如果字段包含逗号、双引号或换行符，则需要用双引号括起来
        if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
            // 转义双引号为两个双引号
            field = field.replace("\"", "\"\"");
            // 用双引号括起来
            return "\"" + field + "\"";
        }
        
        return field;
    }
}