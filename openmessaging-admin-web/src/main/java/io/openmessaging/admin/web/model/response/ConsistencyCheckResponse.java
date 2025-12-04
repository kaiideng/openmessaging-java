package io.openmessaging.admin.web.model.response;

import java.util.List;

/**
 * 一致性校验响应
 */
public class ConsistencyCheckResponse {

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
     * 一致性校验结果列表
     */
    private List<ConsistencyCheckResult> results;

    // 构造方法
    public ConsistencyCheckResponse() {
    }

    public ConsistencyCheckResponse(long total, int page, int size, List<ConsistencyCheckResult> results) {
        this.total = total;
        this.page = page;
        this.size = size;
        this.results = results;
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

    public List<ConsistencyCheckResult> getResults() {
        return results;
    }

    public void setResults(List<ConsistencyCheckResult> results) {
        this.results = results;
    }

    /**
     * 一致性校验结果类
     */
    public static class ConsistencyCheckResult {

        /**
         * 事务ID
         */
        private String transactionId;

        /**
         * 消息ID
         */
        private String messageId;

        /**
         * 交易金额
         */
        private String amount;

        /**
         * 交易时间
         */
        private String time;

        /**
         * 校验状态
         */
        private String status;

        /**
         * 状态CSS类
         */
        private String statusClass;

        // 构造方法
        public ConsistencyCheckResult() {
        }

        public ConsistencyCheckResult(String transactionId, String messageId, String amount, String time, String status, String statusClass) {
            this.transactionId = transactionId;
            this.messageId = messageId;
            this.amount = amount;
            this.time = time;
            this.status = status;
            this.statusClass = statusClass;
        }

        // Getter和Setter方法
        public String getTransactionId() {
            return transactionId;
        }

        public void setTransactionId(String transactionId) {
            this.transactionId = transactionId;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(String messageId) {
            this.messageId = messageId;
        }

        public String getAmount() {
            return amount;
        }

        public void setAmount(String amount) {
            this.amount = amount;
        }

        public String getTime() {
            return time;
        }

        public void setTime(String time) {
            this.time = time;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getStatusClass() {
            return statusClass;
        }

        public void setStatusClass(String statusClass) {
            this.statusClass = statusClass;
        }
    }
}
