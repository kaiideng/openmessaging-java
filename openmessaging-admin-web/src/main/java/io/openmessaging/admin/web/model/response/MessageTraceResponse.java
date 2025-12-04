package io.openmessaging.admin.web.model.response;

import java.util.List;

/**
 * 消息轨迹响应
 */
public class MessageTraceResponse {

    /**
     * 消息ID
     */
    private String messageId;

    /**
     * 消息轨迹节点列表
     */
    private List<TraceNode> nodes;

    /**
     * 消息轨迹边列表
     */
    private List<TraceEdge> edges;

    // 构造方法
    public MessageTraceResponse() {
    }

    public MessageTraceResponse(String messageId, List<TraceNode> nodes, List<TraceEdge> edges) {
        this.messageId = messageId;
        this.nodes = nodes;
        this.edges = edges;
    }

    // Getter和Setter方法
    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public List<TraceNode> getNodes() {
        return nodes;
    }

    public void setNodes(List<TraceNode> nodes) {
        this.nodes = nodes;
    }

    public List<TraceEdge> getEdges() {
        return edges;
    }

    public void setEdges(List<TraceEdge> edges) {
        this.edges = edges;
    }

    /**
     * 轨迹节点类
     */
    public static class TraceNode {

        /**
         * 节点ID
         */
        private int id;

        /**
         * 节点标签
         */
        private String label;

        /**
         * 节点组
         */
        private String group;

        // 构造方法
        public TraceNode() {
        }

        public TraceNode(int id, String label, String group) {
            this.id = id;
            this.label = label;
            this.group = group;
        }

        // Getter和Setter方法
        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getGroup() {
            return group;
        }

        public void setGroup(String group) {
            this.group = group;
        }
    }

    /**
     * 轨迹边类
     */
    public static class TraceEdge {

        /**
         * 起点ID
         */
        private int from;

        /**
         * 终点ID
         */
        private int to;

        /**
         * 边标签
         */
        private String label;

        // 构造方法
        public TraceEdge() {
        }

        public TraceEdge(int from, int to, String label) {
            this.from = from;
            this.to = to;
            this.label = label;
        }

        // Getter和Setter方法
        public int getFrom() {
            return from;
        }

        public void setFrom(int from) {
            this.from = from;
        }

        public int getTo() {
            return to;
        }

        public void setTo(int to) {
            this.to = to;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }
    }
}
