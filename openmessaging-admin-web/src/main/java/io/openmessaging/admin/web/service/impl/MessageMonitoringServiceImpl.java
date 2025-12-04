package io.openmessaging.admin.web.service.impl;

import io.openmessaging.admin.web.model.response.SystemOverviewResponse;
import io.openmessaging.admin.web.model.response.MessageTraceResponse;
import io.openmessaging.admin.web.model.response.ConsistencyCheckResponse;
import io.openmessaging.admin.web.model.response.ExceptionAlertResponse;
import io.openmessaging.admin.web.service.MessageMonitoringService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 消息监控服务实现类
 */
@Service
public class MessageMonitoringServiceImpl implements MessageMonitoringService {

    private Random random = new Random();

    /**
     * 获取系统概览数据
     * @return 系统概览响应
     */
    @Override
    public SystemOverviewResponse getSystemOverview() {
        // 模拟数据 - 实际项目中应从数据库或其他数据源获取
        long activeConnections = random.nextInt(5000) + 15000;
        long messageThroughput = random.nextInt(5000) + 95000;
        long averageLatency = random.nextInt(10) + 15;
        double exceptionRate = random.nextDouble() * 0.1;

        return new SystemOverviewResponse(activeConnections, messageThroughput, averageLatency, exceptionRate);
    }

    /**
     * 查询消息轨迹
     * @param messageId 消息ID
     * @param traceDate 查询日期
     * @return 消息轨迹响应
     */
    @Override
    public MessageTraceResponse queryMessageTrace(String messageId, String traceDate) {
        // 模拟数据 - 实际项目中应从数据库或其他数据源获取
        List<MessageTraceResponse.TraceNode> nodes = new ArrayList<>();
        nodes.add(new MessageTraceResponse.TraceNode(1, "交易终端", "terminal"));
        nodes.add(new MessageTraceResponse.TraceNode(2, "消息生产者", "producer"));
        nodes.add(new MessageTraceResponse.TraceNode(3, "消息服务器", "server"));
        nodes.add(new MessageTraceResponse.TraceNode(4, "消息消费者", "consumer"));
        nodes.add(new MessageTraceResponse.TraceNode(5, "交易系统", "system"));

        List<MessageTraceResponse.TraceEdge> edges = new ArrayList<>();
        edges.add(new MessageTraceResponse.TraceEdge(1, 2, "发送消息"));
        edges.add(new MessageTraceResponse.TraceEdge(2, 3, "存储消息"));
        edges.add(new MessageTraceResponse.TraceEdge(3, 4, "投递消息"));
        edges.add(new MessageTraceResponse.TraceEdge(4, 5, "处理消息"));

        return new MessageTraceResponse(messageId, nodes, edges);
    }

    /**
     * 获取一致性校验结果
     * @param page 页码
     * @param size 每页大小
     * @return 一致性校验响应
     */
    @Override
    public ConsistencyCheckResponse getConsistencyCheckResults(int page, int size) {
        // 模拟数据 - 实际项目中应从数据库或其他数据源获取
        long total = 100;
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, (int) total);

        List<ConsistencyCheckResponse.ConsistencyCheckResult> results = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            String transactionId = "TXN" + String.format("%04d", i + 1);
            String messageId = "MSG" + String.format("%04d", i + 1);
            String amount = String.format("%,d", random.nextInt(20000) + 1000);
            String time = "2024-01-01 10:" + String.format("%02d", i / 2) + ":" + String.format("%02d", i % 60);
            
            boolean success = random.nextInt(100) > 5; // 95%的成功率
            String status = success ? "成功" : "失败";
            String statusClass = success ? "success" : "danger";

            results.add(new ConsistencyCheckResponse.ConsistencyCheckResult(
                    transactionId, messageId, amount, time, status, statusClass
            ));
        }

        return new ConsistencyCheckResponse(total, page, size, results);
    }

    /**
     * 获取异常告警列表
     * @param page 页码
     * @param size 每页大小
     * @return 异常告警响应
     */
    @Override
    public ExceptionAlertResponse getExceptionAlerts(int page, int size) {
        // 模拟数据 - 实际项目中应从数据库或其他数据源获取
        long total = 20;
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, (int) total);

        List<ExceptionAlertResponse.ExceptionAlert> alerts = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            String alertId = "ALERT" + String.format("%04d", i + 1);
            String messageId = "MSG" + String.format("%04d", random.nextInt(100) + 1);
            
            String[] exceptionTypes = {"事务一致性异常", "消息超时", "消息篡改", "消息重放"};
            String type = exceptionTypes[random.nextInt(exceptionTypes.length)];
            
            String time = "2024-01-01 10:" + String.format("%02d", random.nextInt(60)) + ":" + String.format("%02d", random.nextInt(60));
            
            boolean highSeverity = random.nextInt(100) > 60; // 40%的高严重程度
            String severity = highSeverity ? "高" : "中";
            String severityClass = highSeverity ? "danger" : "warning";

            alerts.add(new ExceptionAlertResponse.ExceptionAlert(
                    alertId, messageId, type, time, severity, severityClass
            ));
        }

        return new ExceptionAlertResponse(total, page, size, alerts);
    }

    /**
     * 回滚异常消息
     * @param messageId 消息ID
     * @return 回滚是否成功
     */
    @Override
    public boolean rollbackMessage(String messageId) {
        // 模拟数据 - 实际项目中应从数据库或其他数据源获取
        // 这里简单地返回一个随机的成功或失败结果
        return random.nextInt(100) > 10; // 90%的成功率
    }
}
