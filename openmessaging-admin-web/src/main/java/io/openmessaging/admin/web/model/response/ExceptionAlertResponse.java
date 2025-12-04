package io.openmessaging.admin.web.model.response;

import java.util.List;

/**
 * 异常告警响应
 */
public class ExceptionAlertResponse {

    /**
     * 总条数
     */
    private long total;

    /**
     * 页码
     */
    private int page;

    /**
     * 每页大小
     */
    private int size;

    /**
     * 异常告警列表
     */
    private List<ExceptionAlert> alerts;

    // 构造方法
    public ExceptionAlertResponse() {
    }

    public ExceptionAlertResponse(long total, int page, int size, List<ExceptionAlert> alerts) {
        this.total = total;
        this.page = page;
        this.size = size;
        this.alerts = alerts;
    }

    // Getter和Setter方法
    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public List<ExceptionAlert> getAlerts() {
        return alerts;
    }

    public void setAlerts(List<ExceptionAlert> alerts) {
        this.alerts = alerts;
    }

    /**
     * 异常告警类
     */
    public static class ExceptionAlert {

        /**
         * 告警ID
         */
        private String alertId;

        /**
         * 消息ID
         */
        private String messageId;

        /**
         * 异常类型
         */
        private String type;

        /**
         * 异常时间
         */
        private String time;

        /**
         * 严重程度
         */
        private String severity;

        /**
         * 严重程度CSS类
         */
        private String severityClass;

        // 构造方法
        public ExceptionAlert() {
        }

        public ExceptionAlert(String alertId, String messageId, String type, String time, String severity, String severityClass) {
            this.alertId = alertId;
            this.messageId = messageId;
            this.type = type;
            this.time = time;
            this.severity = severity;
            this.severityClass = severityClass;
        }

        // Getter和Setter方法
        public String getAlertId() {
            return alertId;
        }

        public void setAlertId(String alertId) {
            this.alertId = alertId;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(String messageId) {
            this.messageId = messageId;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getTime() {
            return time;
        }

        public void setTime(String time) {
            this.time = time;
        }

        public String getSeverity() {
            return severity;
        }

        public void setSeverity(String severity) {
            this.severity = severity;
        }

        public String getSeverityClass() {
            return severityClass;
        }

        public void setSeverityClass(String severityClass) {
            this.severityClass = severityClass;
        }
    }
}
