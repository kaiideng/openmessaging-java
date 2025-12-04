package org.openmessaging.financial.broker.controller;

import org.openmessaging.financial.broker.service.AlarmService;
import org.openmessaging.financial.broker.service.MessageProcessingService;
import org.openmessaging.financial.broker.service.MessageTraceService;
import org.openmessaging.financial.common.model.Alarm;
import org.openmessaging.financial.common.model.MessageTraceLog;
import org.openmessaging.financial.common.model.TransactionMessage;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * REST API控制器
 * 提供前端可视化界面所需的接口
 */
@RestController
@RequestMapping("/api")
public class FinancialMessageController {

    @Resource
    private MessageProcessingService messageProcessingService;

    @Resource
    private MessageTraceService messageTraceService;

    @Resource
    private AlarmService alarmService;

    /**
     * 获取系统统计信息
     * @return 统计信息
     */
    @GetMapping("/statistics")
    public Map<String, Object> getStatistics() {
        return Map.of(
            "totalMessages", messageProcessingService.getTotalMessages(),
            "successfulMessages", messageProcessingService.getSuccessfulMessages(),
            "failedMessages", messageProcessingService.getFailedMessages(),
            "averageLatency", messageProcessingService.getAverageLatency()
        );
    }

    /**
     * 根据消息ID查询消息
     * @param messageId 消息ID
     * @return 交易消息
     */
    @GetMapping("/messages/{messageId}")
    public TransactionMessage getMessageById(@PathVariable String messageId) {
        return messageProcessingService.getMessageById(messageId);
    }

    /**
     * 根据消息ID查询跟踪日志
     * @param messageId 消息ID
     * @return 跟踪日志列表
     */
    @GetMapping("/messages/{messageId}/trace")
    public List<MessageTraceLog> getMessageTrace(@PathVariable String messageId) {
        return messageTraceService.getTraceLogsByMessageId(messageId);
    }

    /**
     * 手动触发消息回滚
     * @param messageId 消息ID
     * @return 回滚结果
     */
    @PostMapping("/messages/{messageId}/rollback")
    public Map<String, Boolean> rollbackMessage(@PathVariable String messageId) {
        boolean success = messageProcessingService.manualRollbackMessage(messageId);
        return Map.of("success", success);
    }

    /**
     * 获取所有告警信息
     * @param limit 限制数量
     * @return 告警列表
     */
    @GetMapping("/alarms")
    public List<Alarm> getAllAlarms(@RequestParam(defaultValue = "100") int limit) {
        return alarmService.getAllAlarms(limit);
    }

    /**
     * 根据状态获取告警信息
     * @param status 告警状态
     * @param limit 限制数量
     * @return 告警列表
     */
    @GetMapping("/alarms/status/{status}")
    public List<Alarm> getAlarmsByStatus(@PathVariable Alarm.AlarmStatus status, 
                                         @RequestParam(defaultValue = "100") int limit) {
        return alarmService.getAlarmsByStatus(status, limit);
    }

    /**
     * 更新告警状态
     * @param alarmId 告警ID
     * @param status 新状态
     * @param handler 处理人
     * @param remark 处理备注
     * @return 更新结果
     */
    @PostMapping("/alarms/{alarmId}/status")
    public Map<String, Boolean> updateAlarmStatus(@PathVariable String alarmId, 
                                                 @RequestParam Alarm.AlarmStatus status, 
                                                 @RequestParam String handler, 
                                                 @RequestParam(required = false) String remark) {
        boolean success = alarmService.updateAlarmStatus(alarmId, status, handler, remark);
        return Map.of("success", success);
    }

    /**
     * 根据告警ID查询告警信息
     * @param alarmId 告警ID
     * @return 告警信息
     */
    @GetMapping("/alarms/{alarmId}")
    public Alarm getAlarmById(@PathVariable String alarmId) {
        return alarmService.getAlarmById(alarmId);
    }
}