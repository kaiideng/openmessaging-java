package org.openmessaging.financial.broker.config;

/**
 * Broker配置类
 * 定义Broker的基本配置信息
 */
public class BrokerConfig {

    /**
     * Broker服务端口
     */
    public static final int BROKER_PORT = 8888;

    /**
     * Web服务端口
     */
    public static final int WEB_PORT = 8080;

    /**
     * 最大连接数
     */
    public static final int MAX_CONNECTIONS = 250000;

    /**
     * 每个连接的最大并发请求数
     */
    public static final int MAX_REQUESTS_PER_CONNECTION = 100;

    /**
     * 消息超时时间（毫秒）
     */
    public static final long MESSAGE_TIMEOUT = 5000;

    /**
     * 防重放窗口大小（毫秒）
     */
    public static final long REPLAY_WINDOW_SIZE = 60000;

    /**
     * 消息延迟阈值（毫秒）
     */
    public static final long MESSAGE_LATENCY_THRESHOLD = 30;

    /**
     * Redis服务器地址
     */
    public static final String REDIS_HOST = "localhost";

    /**
     * Redis服务器端口
     */
    public static final int REDIS_PORT = 6379;

    /**
     * Redis数据库索引
     */
    public static final int REDIS_DB = 0;

    /**
     * Broker节点ID
     */
    public static final String BROKER_NODE_ID = "broker-node-001";

    /**
     * 心跳间隔（毫秒）
     */
    public static final long HEARTBEAT_INTERVAL = 30000;

    /**
     * 心跳超时时间（毫秒）
     */
    public static final long HEARTBEAT_TIMEOUT = 90000;
}