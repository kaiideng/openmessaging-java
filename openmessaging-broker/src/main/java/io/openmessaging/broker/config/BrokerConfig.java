/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.openmessaging.broker.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Broker配置类，管理所有配置参数
 */
public class BrokerConfig {

    private static final Logger logger = LoggerFactory.getLogger(BrokerConfig.class);
    private static final String CONFIG_FILE = "broker.properties";

    // TCP服务器配置
    private int tcpPort = 8081;
    private int tcpBossThreads = Runtime.getRuntime().availableProcessors();
    private int tcpWorkerThreads = Runtime.getRuntime().availableProcessors() * 2;
    private int tcpBacklog = 1024;
    private int tcpSoTimeout = 30000;

    // Web服务器配置
    private int webPort = 8080;
    private int webBossThreads = 1;
    private int webWorkerThreads = Runtime.getRuntime().availableProcessors();

    // 消息存储配置
    private String messageStorePath = "./data/messages";
    private long messageStoreMaxSize = 1024 * 1024 * 1024; // 1GB
    private int messageStoreFlushInterval = 1000; // 1秒

    // 集群配置
    private String brokerId = "broker-1";
    private String clusterName = "default-cluster";
    private String[] clusterNodes = new String[0];

    // 性能配置
    private int maxConnections = 1000000; // 百万级连接
    private int messageBatchSize = 100;
    private long messageExpireTime = 24 * 60 * 60 * 1000; // 24小时

    /**
     * 加载配置文件
     */
    public void load() {
        Properties properties = new Properties();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (inputStream != null) {
                properties.load(inputStream);
                loadFromProperties(properties);
                logger.info("Loaded broker configuration from {}", CONFIG_FILE);
            } else {
                logger.warn("Configuration file {} not found, using default values", CONFIG_FILE);
            }
        } catch (IOException e) {
            logger.error("Failed to load configuration file", e);
        }
    }

    /**
     * 从Properties加载配置
     */
    private void loadFromProperties(Properties properties) {
        // TCP服务器配置
        tcpPort = getIntProperty(properties, "tcp.port", tcpPort);
        tcpBossThreads = getIntProperty(properties, "tcp.boss.threads", tcpBossThreads);
        tcpWorkerThreads = getIntProperty(properties, "tcp.worker.threads", tcpWorkerThreads);
        tcpBacklog = getIntProperty(properties, "tcp.backlog", tcpBacklog);
        tcpSoTimeout = getIntProperty(properties, "tcp.so.timeout", tcpSoTimeout);

        // Web服务器配置
        webPort = getIntProperty(properties, "web.port", webPort);
        webBossThreads = getIntProperty(properties, "web.boss.threads", webBossThreads);
        webWorkerThreads = getIntProperty(properties, "web.worker.threads", webWorkerThreads);

        // 消息存储配置
        messageStorePath = getStringProperty(properties, "message.store.path", messageStorePath);
        messageStoreMaxSize = getLongProperty(properties, "message.store.max.size", messageStoreMaxSize);
        messageStoreFlushInterval = getIntProperty(properties, "message.store.flush.interval", messageStoreFlushInterval);

        // 集群配置
        brokerId = getStringProperty(properties, "broker.id", brokerId);
        clusterName = getStringProperty(properties, "cluster.name", clusterName);
        String clusterNodesStr = getStringProperty(properties, "cluster.nodes", "");
        if (!clusterNodesStr.isEmpty()) {
            clusterNodes = clusterNodesStr.split(",");
        }

        // 性能配置
        maxConnections = getIntProperty(properties, "max.connections", maxConnections);
        messageBatchSize = getIntProperty(properties, "message.batch.size", messageBatchSize);
        messageExpireTime = getLongProperty(properties, "message.expire.time", messageExpireTime);
    }

    private int getIntProperty(Properties properties, String key, int defaultValue) {
        String value = properties.getProperty(key);
        return value != null ? Integer.parseInt(value) : defaultValue;
    }

    private long getLongProperty(Properties properties, String key, long defaultValue) {
        String value = properties.getProperty(key);
        return value != null ? Long.parseLong(value) : defaultValue;
    }

    private String getStringProperty(Properties properties, String key, String defaultValue) {
        String value = properties.getProperty(key);
        return value != null ? value : defaultValue;
    }

    // Getter和Setter方法
    public int getTcpPort() { return tcpPort; }
    public void setTcpPort(int tcpPort) { this.tcpPort = tcpPort; }

    public int getTcpBossThreads() { return tcpBossThreads; }
    public void setTcpBossThreads(int tcpBossThreads) { this.tcpBossThreads = tcpBossThreads; }

    public int getTcpWorkerThreads() { return tcpWorkerThreads; }
    public void setTcpWorkerThreads(int tcpWorkerThreads) { this.tcpWorkerThreads = tcpWorkerThreads; }

    public int getTcpBacklog() { return tcpBacklog; }
    public void setTcpBacklog(int tcpBacklog) { this.tcpBacklog = tcpBacklog; }

    public int getTcpSoTimeout() { return tcpSoTimeout; }
    public void setTcpSoTimeout(int tcpSoTimeout) { this.tcpSoTimeout = tcpSoTimeout; }

    public int getWebPort() { return webPort; }
    public void setWebPort(int webPort) { this.webPort = webPort; }

    public int getWebBossThreads() { return webBossThreads; }
    public void setWebBossThreads(int webBossThreads) { this.webBossThreads = webBossThreads; }

    public int getWebWorkerThreads() { return webWorkerThreads; }
    public void setWebWorkerThreads(int webWorkerThreads) { this.webWorkerThreads = webWorkerThreads; }

    public String getMessageStorePath() { return messageStorePath; }
    public void setMessageStorePath(String messageStorePath) { this.messageStorePath = messageStorePath; }

    public long getMessageStoreMaxSize() { return messageStoreMaxSize; }
    public void setMessageStoreMaxSize(long messageStoreMaxSize) { this.messageStoreMaxSize = messageStoreMaxSize; }

    public int getMessageStoreFlushInterval() { return messageStoreFlushInterval; }
    public void setMessageStoreFlushInterval(int messageStoreFlushInterval) { this.messageStoreFlushInterval = messageStoreFlushInterval; }

    public String getBrokerId() { return brokerId; }
    public void setBrokerId(String brokerId) { this.brokerId = brokerId; }

    public String getClusterName() { return clusterName; }
    public void setClusterName(String clusterName) { this.clusterName = clusterName; }

    public String[] getClusterNodes() { return clusterNodes; }
    public void setClusterNodes(String[] clusterNodes) { this.clusterNodes = clusterNodes; }

    public int getMaxConnections() { return maxConnections; }
    public void setMaxConnections(int maxConnections) { this.maxConnections = maxConnections; }

    public int getMessageBatchSize() { return messageBatchSize; }
    public void setMessageBatchSize(int messageBatchSize) { this.messageBatchSize = messageBatchSize; }

    public long getMessageExpireTime() { return messageExpireTime; }
    public void setMessageExpireTime(long messageExpireTime) { this.messageExpireTime = messageExpireTime; }
}
