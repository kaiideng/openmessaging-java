package io.openmessaging.admin.web.service;

import io.openmessaging.admin.web.model.response.SystemOverviewResponse;
import io.openmessaging.admin.web.model.response.MessageTraceResponse;
import io.openmessaging.admin.web.model.response.ConsistencyCheckResponse;
import io.openmessaging.admin.web.model.response.ExceptionAlertResponse;

/**
 * 消息监控服务接口
 */
public interface MessageMonitoringService {

    /**
     * 获取系统概览数据
     * @return 系统概览响应
     */
    SystemOverviewResponse getSystemOverview();

    /**
     * 查询消息轨迹
     * @param messageId 消息ID
     * @param traceDate 查询日期
     * @return 消息轨迹响应
     */
    MessageTraceResponse queryMessageTrace(String messageId, String traceDate);

    /**
     * 获取一致性校验结果
     * @param page 页码
     * @param size 每页大小
     * @return 一致性校验响应
     */
    ConsistencyCheckResponse getConsistencyCheckResults(int page, int size);

    /**
     * 获取异常告警列表
     * @param page 页码
     * @param size 每页大小
     * @return 异常告警响应
     */
    ExceptionAlertResponse getExceptionAlerts(int page, int size);

    /**
     * 回滚异常消息
     * @param messageId 消息ID
     * @return 回滚是否成功
     */
    boolean rollbackMessage(String messageId);
}
