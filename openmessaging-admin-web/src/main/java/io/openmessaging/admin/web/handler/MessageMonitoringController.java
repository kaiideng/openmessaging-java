package io.openmessaging.admin.web.handler;

import io.openmessaging.admin.web.model.response.SystemOverviewResponse;
import io.openmessaging.admin.web.model.response.MessageTraceResponse;
import io.openmessaging.admin.web.model.response.ConsistencyCheckResponse;
import io.openmessaging.admin.web.model.response.ExceptionAlertResponse;
import io.openmessaging.admin.web.service.MessageMonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 消息监控控制器，提供前端页面所需的API接口
 */
@RestController
@RequestMapping("/api/monitoring")
public class MessageMonitoringController {

    @Autowired
    private MessageMonitoringService messageMonitoringService;

    /**
     * 获取系统概览数据
     * @return 系统概览响应
     */
    @GetMapping("/overview")
    public SystemOverviewResponse getSystemOverview() {
        return messageMonitoringService.getSystemOverview();
    }

    /**
     * 查询消息轨迹
     * @param messageId 消息ID
     * @param traceDate 查询日期
     * @return 消息轨迹响应
     */
    @GetMapping("/message-trace")
    public MessageTraceResponse queryMessageTrace(
            @RequestParam("messageId") String messageId,
            @RequestParam("traceDate") String traceDate) {
        return messageMonitoringService.queryMessageTrace(messageId, traceDate);
    }

    /**
     * 获取一致性校验结果
     * @param page 页码
     * @param size 每页大小
     * @return 一致性校验响应
     */
    @GetMapping("/consistency-check")
    public ConsistencyCheckResponse getConsistencyCheckResults(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return messageMonitoringService.getConsistencyCheckResults(page, size);
    }

    /**
     * 获取异常告警列表
     * @param page 页码
     * @param size 每页大小
     * @return 异常告警响应
     */
    @GetMapping("/exception-alerts")
    public ExceptionAlertResponse getExceptionAlerts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return messageMonitoringService.getExceptionAlerts(page, size);
    }

    /**
     * 回滚异常消息
     * @param messageId 消息ID
     * @return 回滚结果
     */
    @PostMapping("/rollback/{messageId}")
    public String rollbackMessage(@PathVariable("messageId") String messageId) {
        boolean success = messageMonitoringService.rollbackMessage(messageId);
        return success ? "回滚成功" : "回滚失败";
    }
}
