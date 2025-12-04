package org.openmessaging.financial.broker.service;

import org.openmessaging.financial.broker.config.BrokerConfig;
import org.openmessaging.financial.common.model.Alarm;
import org.openmessaging.financial.common.model.TransactionMessage;
import org.openmessaging.financial.common.util.MessageSigner;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * 消息验证服务类
 * 实现消息的完整性、有效性和一致性校验
 */
@Service
public class MessageValidationService {

    @Resource
    private ReplayProtectionService replayProtectionService;

    @Resource
    private AlarmService alarmService;

    /**
     * 验证交易消息的完整性和有效性
     * @param message 交易消息
     * @return true if message is valid, false otherwise
     */
    public boolean validateMessage(TransactionMessage message) {
        // 检查消息基本字段
        if (!validateBasicFields(message)) {
            createAlarm(message, Alarm.AlarmType.MESSAGE_TAMPERED, "消息字段不完整或无效");
            return false;
        }

        // 检查消息签名
        if (!validateSignature(message)) {
            createAlarm(message, Alarm.AlarmType.MESSAGE_TAMPERED, "消息签名验证失败");
            return false;
        }

        // 检查防重放
        if (replayProtectionService.isReplayMessage(message)) {
            createAlarm(message, Alarm.AlarmType.MESSAGE_DUPLICATE, "消息为重放消息");
            return false;
        }

        // 检查消息超时
        if (isMessageTimeout(message)) {
            createAlarm(message, Alarm.AlarmType.MESSAGE_TIMEOUT, "消息已超时");
            return false;
        }

        return true;
    }

    /**
     * 验证消息基本字段
     * @param message 交易消息
     * @return true if fields are valid, false otherwise
     */
    private boolean validateBasicFields(TransactionMessage message) {
        return message != null &&
                message.getMessageId() != null && !message.getMessageId().isEmpty() &&
                message.getTransactionId() != null && !message.getTransactionId().isEmpty() &&
                message.getTransactionType() != null && !message.getTransactionType().isEmpty() &&
                message.getSenderId() != null && !message.getSenderId().isEmpty() &&
                message.getReceiverId() != null && !message.getReceiverId().isEmpty() &&
                message.getCurrency() != null && !message.getCurrency().isEmpty() &&
                message.getNonce() != null && !message.getNonce().isEmpty() &&
                message.getSignature() != null && !message.getSignature().isEmpty();
    }

    /**
     * 验证消息签名
     * @param message 交易消息
     * @return true if signature is valid, false otherwise
     */
    private boolean validateSignature(TransactionMessage message) {
        return MessageSigner.verify(message);
    }

    /**
     * 检查消息是否超时
     * @param message 交易消息
     * @return true if message is timeout, false otherwise
     */
    private boolean isMessageTimeout(TransactionMessage message) {
        long currentTime = System.currentTimeMillis();
        return (currentTime - message.getTimestamp()) > BrokerConfig.MESSAGE_TIMEOUT;
    }

    /**
     * 创建告警
     * @param message 交易消息
     * @param type 告警类型
     * @param content 告警内容
     */
    private void createAlarm(TransactionMessage message, Alarm.AlarmType type, String content) {
        Alarm alarm = new Alarm();
        alarm.setMessageId(message.getMessageId());
        alarm.setTransactionId(message.getTransactionId());
        alarm.setLevel(Alarm.AlarmLevel.ERROR);
        alarm.setType(type);
        alarm.setTitle("消息验证失败");
        alarm.setContent(content);
        alarm.setOccurTime(LocalDateTime.now());
        alarmService.createAlarm(alarm);
    }
}