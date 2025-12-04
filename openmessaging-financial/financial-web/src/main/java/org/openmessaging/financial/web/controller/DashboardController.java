package org.openmessaging.financial.web.controller;

import org.openmessaging.financial.broker.service.MessageTraceService;
import org.openmessaging.financial.broker.service.AlarmService;
import org.openmessaging.financial.broker.service.MessageProcessingService;
import org.openmessaging.financial.common.model.FinancialMessage;
import org.openmessaging.financial.common.model.MessageTraceLog;
import org.openmessaging.financial.common.model.AlarmInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.util.List;
import java.util.Map;

/**
 * 前端仪表盘控制器
 * 处理前端页面请求和数据交互
 */
@Controller
@RequestMapping("/")
public class DashboardController {

    @Autowired
    private MessageProcessingService messageProcessingService;

    @Autowired
    private MessageTraceService messageTraceService;

    @Autowired
    private AlarmService alarmService;

    /**
     * 首页
     */
    @GetMapping
    public String index(Model model) {
        return "index";
    }

    /**
     * 获取系统统计信息
     */
    @GetMapping("/api/statistics")
    @ResponseBody
    public Map<String, Object> getStatistics() {
        return messageProcessingService.getStatistics();
    }

    /**
     * 根据消息ID查询消息
     */
    @GetMapping("/api/messages/{messageId}")
    @ResponseBody
    public FinancialMessage getMessage(@PathVariable String messageId) {
        // 这里需要实现根据消息ID查询消息的逻辑
        // 暂时返回null，需要后续实现
        return null;
    }

    /**
     * 查询消息跟踪日志
     */
    @GetMapping("/api/messages/{messageId}/trace")
    @ResponseBody
    public List<MessageTraceLog> getMessageTrace(@PathVariable String messageId) {
        return messageTraceService.getTraceLogsByMessageId(messageId);
    }

    /**
     * 手动触发消息回滚
     */
    @PostMapping("/api/messages/{messageId}/rollback")
    @ResponseBody
    public Map<String, Object> rollbackMessage(@PathVariable String messageId) {
        try {
            boolean success = messageProcessingService.rollbackMessage(messageId);
            return Map.of("success", success);
        } catch (Exception e) {
            return Map.of("success", false, "error", e.getMessage());
        }
    }

    /**
     * 获取所有告警
     */
    @GetMapping("/api/alarms")
    @ResponseBody
    public List<AlarmInfo> getAlarms(@RequestParam(defaultValue = "20") int limit) {
        List<AlarmInfo> alarms = alarmService.getAllAlarms();
        return alarms.subList(0, Math.min(limit, alarms.size()));
    }

    /**
     * 根据状态获取告警
     */
    @GetMapping("/api/alarms/status/{status}")
    @ResponseBody
    public List<AlarmInfo> getAlarmsByStatus(@PathVariable String status) {
        return alarmService.getAlarmsByStatus(status);
    }

    /**
     * 更新告警状态
     */
    @PostMapping("/api/alarms/{alarmId}/status")
    @ResponseBody
    public Map<String, Object> updateAlarmStatus(
            @PathVariable String alarmId,
            @RequestParam String status,
            @RequestParam(required = false) String handler,
            @RequestParam(required = false) String remark) {
        try {
            AlarmInfo alarm = alarmService.getAlarmById(alarmId);
            if (alarm == null) {
                return Map.of("success", false, "error", "告警不存在");
            }

            alarm.setStatus(status);
            alarm.setHandler(handler);
            alarm.setRemark(remark);
            alarmService.updateAlarmStatus(alarmId, status, handler, remark);

            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "error", e.getMessage());
        }
    }

    /**
     * 根据ID查询告警
     */
    @GetMapping("/api/alarms/{alarmId}")
    @ResponseBody
    public AlarmInfo getAlarmById(@PathVariable String alarmId) {
        return alarmService.getAlarmById(alarmId);
    }
}