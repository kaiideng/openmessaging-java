package io.openmessaging.hub.core.alarm;

import io.openmessaging.hub.core.model.AuditLog;
import io.openmessaging.hub.core.model.MessageTrace;
import io.openmessaging.hub.core.security.SecurityLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 异常行为告警类
 * 用于检测和处理异常行为
 */
@Component
public class AnomalyAlarm {
    
    private static final Logger logger = LoggerFactory.getLogger(AnomalyAlarm.class);
    
    // 告警配置
    private static final int MAX_FAILED_ATTEMPTS = 5; // 最大失败尝试次数
    private static final long ALARM_WINDOW = TimeUnit.MINUTES.toMillis(10); // 告警时间窗口（10分钟）
    private static final int MAX_MESSAGES_PER_MINUTE = 100; // 每分钟最大消息数
    
    // 失败尝试计数
    private final Map<String, FailedAttempt> failedAttempts = new ConcurrentHashMap<>();
    
    // 消息速率计数
    private final Map<String, MessageRate> messageRates = new ConcurrentHashMap<>();
    
    /**
     * 检测审计日志中的异常行为
     * @param auditLog 审计日志
     */
    public void detectAuditLogAnomaly(AuditLog auditLog) {
        logger.debug("Detecting anomaly for audit log: {}", auditLog);
        
        // 检测失败尝试异常
        if (!auditLog.isSuccess()) {
            detectFailedAttemptAnomaly(auditLog);
        }
        
        // 检测高密级操作异常
        if (auditLog.getSecurityLevel() != null && auditLog.getSecurityLevel().getLevel() >= SecurityLevel.TOP_SECRET.getLevel()) {
            detectHighSecurityLevelAnomaly(auditLog);
        }
    }
    
    /**
     * 检测消息轨迹中的异常行为
     * @param messageTrace 消息轨迹
     */
    public void detectMessageTraceAnomaly(MessageTrace messageTrace) {
        logger.debug("Detecting anomaly for message trace: {}", messageTrace);
        
        // 检测消息速率异常
        detectMessageRateAnomaly(messageTrace);
        
        // 检测跨部门消息异常
        detectCrossDepartmentAnomaly(messageTrace);
    }
    
    /**
     * 检测失败尝试异常
     * @param auditLog 审计日志
     */
    private void detectFailedAttemptAnomaly(AuditLog auditLog) {
        String userId = auditLog.getUserId();
        String action = auditLog.getAction();
        String key = userId + "_" + action;
        
        FailedAttempt failedAttempt = failedAttempts.computeIfAbsent(key, k -> new FailedAttempt());
        failedAttempt.increment();
        
        // 清理过期的失败尝试
        if (System.currentTimeMillis() - failedAttempt.getFirstAttemptTime() > ALARM_WINDOW) {
            failedAttempts.remove(key);
            return;
        }
        
        // 检测是否超过最大失败尝试次数
        if (failedAttempt.getCount() >= MAX_FAILED_ATTEMPTS) {
            triggerAlarm("FAILED_ATTEMPTS_EXCEEDED", "User: " + userId + " has exceeded maximum failed attempts for action: " + action + " (" + failedAttempt.getCount() + " attempts)", auditLog);
            
            // 重置计数
            failedAttempts.remove(key);
        }
    }
    
    /**
     * 检测高密级操作异常
     * @param auditLog 审计日志
     */
    private void detectHighSecurityLevelAnomaly(AuditLog auditLog) {
        SecurityLevel securityLevel = auditLog.getSecurityLevel();
        String userId = auditLog.getUserId();
        String action = auditLog.getAction();
        
        // 高密级操作需要额外关注，这里简单记录日志，实际应用中可以发送告警通知
        logger.warn("High security level operation detected - User: {}, Action: {}, Security Level: {}", userId, action, securityLevel.getName());
        
        // 可以根据需要触发告警
        // triggerAlarm("HIGH_SECURITY_LEVEL_OPERATION", "User: " + userId + " performed a high security level operation: " + action + " (Level: " + securityLevel.getName() + ")", auditLog);
    }
    
    /**
     * 检测消息速率异常
     * @param messageTrace 消息轨迹
     */
    private void detectMessageRateAnomaly(MessageTrace messageTrace) {
        String userId = messageTrace.getSourceUserId();
        if (userId == null) {
            userId = messageTrace.getTargetUserId();
        }
        
        if (userId == null) {
            return;
        }
        
        MessageRate messageRate = messageRates.computeIfAbsent(userId, k -> new MessageRate());
        messageRate.increment();
        
        // 清理过期的消息计数
        messageRate.cleanup();
        
        // 检测是否超过每分钟最大消息数
        if (messageRate.getCount() > MAX_MESSAGES_PER_MINUTE) {
            triggerAlarm("MESSAGE_RATE_EXCEEDED", "User: " + userId + " has exceeded maximum message rate: " + messageRate.getCount() + "/min", messageTrace);
            
            // 重置计数
            messageRates.remove(userId);
        }
    }
    
    /**
     * 检测跨部门消息异常
     * @param messageTrace 消息轨迹
     */
    private void detectCrossDepartmentAnomaly(MessageTrace messageTrace) {
        String sourceDepartmentId = messageTrace.getSourceDepartmentId();
        String targetDepartmentId = messageTrace.getTargetDepartmentId();
        
        // 如果发送部门和接收部门不同，记录日志
        if (sourceDepartmentId != null && targetDepartmentId != null && !sourceDepartmentId.equals(targetDepartmentId)) {
            logger.info("Cross-department message detected - Source: {}, Target: {}, Message: {}", sourceDepartmentId, targetDepartmentId, messageTrace.getMessageId());
            
            // 可以根据需要触发告警
            // triggerAlarm("CROSS_DEPARTMENT_MESSAGE", "Cross-department message detected - Source: " + sourceDepartmentId + ", Target: " + targetDepartmentId + ", Message: " + messageTrace.getMessageId(), messageTrace);
        }
    }
    
    /**
     * 触发告警
     * @param alarmType 告警类型
     * @param message 告警消息
     * @param data 相关数据
     */
    private void triggerAlarm(String alarmType, String message, Object data) {
        logger.error("ALARM [{}]: {}", alarmType, message);
        
        // 实际应用中可以发送告警通知（邮件、短信、即时消息等）
        // 这里简单记录日志，实际应用中可以集成告警系统
        
        // 可以将告警信息存储到数据库或告警系统
        saveAlarm(alarmType, message, data);
    }
    
    /**
     * 保存告警信息
     * @param alarmType 告警类型
     * @param message 告警消息
     * @param data 相关数据
     */
    private void saveAlarm(String alarmType, String message, Object data) {
        // 实际应用中可以将告警信息存储到数据库
        logger.debug("Saving alarm - Type: {}, Message: {}, Data: {}", alarmType, message, data);
    }
    
    /**
     * 失败尝试计数类
     */
    private static class FailedAttempt {
        private int count;
        private long firstAttemptTime;
        
        public FailedAttempt() {
            this.count = 0;
            this.firstAttemptTime = System.currentTimeMillis();
        }
        
        public void increment() {
            this.count++;
        }
        
        public int getCount() {
            return count;
        }
        
        public long getFirstAttemptTime() {
            return firstAttemptTime;
        }
    }
    
    /**
     * 消息速率计数类
     */
    private static class MessageRate {
        private int count;
        private long lastResetTime;
        
        public MessageRate() {
            this.count = 0;
            this.lastResetTime = System.currentTimeMillis();
        }
        
        public void increment() {
            this.count++;
        }
        
        public int getCount() {
            return count;
        }
        
        public void cleanup() {
            // 每分钟重置一次计数
            if (System.currentTimeMillis() - lastResetTime > TimeUnit.MINUTES.toMillis(1)) {
                this.count = 0;
                this.lastResetTime = System.currentTimeMillis();
            }
        }
    }
}