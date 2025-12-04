package io.openmessaging.admin.web.model.response;

/**
 * 系统概览响应
 */
public class SystemOverviewResponse {

    /**
     * 活跃连接数
     */
    private long activeConnections;

    /**
     * 消息吞吐量（条/秒）
     */
    private long messageThroughput;

    /**
     * 平均延迟（毫秒）
     */
    private long averageLatency;

    /**
     * 消息异常率（%）
     */
    private double exceptionRate;

    // 构造方法
    public SystemOverviewResponse() {
    }

    public SystemOverviewResponse(long activeConnections, long messageThroughput, long averageLatency, double exceptionRate) {
        this.activeConnections = activeConnections;
        this.messageThroughput = messageThroughput;
        this.averageLatency = averageLatency;
        this.exceptionRate = exceptionRate;
    }

    // Getter和Setter方法
    public long getActiveConnections() {
        return activeConnections;
    }

    public void setActiveConnections(long activeConnections) {
        this.activeConnections = activeConnections;
    }

    public long getMessageThroughput() {
        return messageThroughput;
    }

    public void setMessageThroughput(long messageThroughput) {
        this.messageThroughput = messageThroughput;
    }

    public long getAverageLatency() {
        return averageLatency;
    }

    public void setAverageLatency(long averageLatency) {
        this.averageLatency = averageLatency;
    }

    public double getExceptionRate() {
        return exceptionRate;
    }

    public void setExceptionRate(double exceptionRate) {
        this.exceptionRate = exceptionRate;
    }
}
