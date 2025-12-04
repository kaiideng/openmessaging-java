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
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.openmessaging.broker.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Broker Configuration Properties
 */
@Component
@ConfigurationProperties(prefix = "oms.broker")
public class BrokerConfig {

    // Node configuration
    private String nodeId = "broker-" + System.currentTimeMillis();
    private String host = "0.0.0.0";
    private int port = 8080;
    private int webPort = 8081;

    // Netty configuration
    private int bossThreadCount = Runtime.getRuntime().availableProcessors();
    private int workerThreadCount = Runtime.getRuntime().availableProcessors() * 2;
    private int soBacklog = 1024;
    private int soRcvbuf = 1024 * 1024;
    private int soSndbuf = 1024 * 1024;
    private boolean tcpNoDelay = true;
    private boolean soKeepalive = true;

    // Thread pool configuration
    private int corePoolSize = Runtime.getRuntime().availableProcessors() * 4;

    // RocksDB configuration
    private String dataDir = "./data";
    private boolean enableCompression = true;
    private int blockSize = 4 * 1024;
    private int writeBufferSize = 64 * 1024 * 1024;

    // ZooKeeper configuration
    private String zkServers = "localhost:2181";
    private int zkSessionTimeout = 30000;
    private int zkConnectionTimeout = 10000;
    private int zkRetryInterval = 1000;
    private String zkRootPath = "/oms-broker";

    // Redis configuration
    private String redisHost = "localhost";
    private int redisPort = 6379;
    private int redisTimeout = 3000;
    private String redisPassword;
    private int redisDatabase = 0;

    // Deduplication configuration
    private boolean deduplicationEnabled = true;
    private long deduplicationTtl = 300000; // 5 minutes in milliseconds
    private long deduplicationCleanupInterval = 60000; // 1 minute in milliseconds

    // Cluster configuration
    private int heartbeatInterval = 5000;
    private int nodeTimeout = 30000;

    // Message configuration
    private int maxMessageSize = 10 * 1024 * 1024;
    private int messageTTL = 24 * 60 * 60 * 1000; // 24 hours
    private int retryMaxAttempts = 3;
    private long retryInterval = 1000;

    // Monitoring configuration
    private boolean enableMonitoring = true;
    private int monitoringInterval = 1000;
    private int monitoringSampleRate = 100; // 100% sampling

    // Getters and Setters
    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public int getWebPort() {
        return webPort;
    }

    public void setWebPort(int webPort) {
        this.webPort = webPort;
    }

    public int getBossThreadCount() {
        return bossThreadCount;
    }

    public void setBossThreadCount(int bossThreadCount) {
        this.bossThreadCount = bossThreadCount;
    }

    public int getWorkerThreadCount() {
        return workerThreadCount;
    }

    public void setWorkerThreadCount(int workerThreadCount) {
        this.workerThreadCount = workerThreadCount;
    }

    public int getSoBacklog() {
        return soBacklog;
    }

    public void setSoBacklog(int soBacklog) {
        this.soBacklog = soBacklog;
    }

    public int getSoRcvbuf() {
        return soRcvbuf;
    }

    public void setSoRcvbuf(int soRcvbuf) {
        this.soRcvbuf = soRcvbuf;
    }

    public int getCorePoolSize() {
        return corePoolSize;
    }

    public void setCorePoolSize(int corePoolSize) {
        this.corePoolSize = corePoolSize;
    }

    public int getSoSndbuf() {
        return soSndbuf;
    }

    public void setSoSndbuf(int soSndbuf) {
        this.soSndbuf = soSndbuf;
    }

    public boolean isTcpNoDelay() {
        return tcpNoDelay;
    }

    public void setTcpNoDelay(boolean tcpNoDelay) {
        this.tcpNoDelay = tcpNoDelay;
    }

    public boolean isSoKeepalive() {
        return soKeepalive;
    }

    public void setSoKeepalive(boolean soKeepalive) {
        this.soKeepalive = soKeepalive;
    }

    public String getDataDir() {
        return dataDir;
    }

    public void setDataDir(String dataDir) {
        this.dataDir = dataDir;
    }

    public boolean isEnableCompression() {
        return enableCompression;
    }

    public void setEnableCompression(boolean enableCompression) {
        this.enableCompression = enableCompression;
    }

    public int getBlockSize() {
        return blockSize;
    }

    public void setBlockSize(int blockSize) {
        this.blockSize = blockSize;
    }

    public int getWriteBufferSize() {
        return writeBufferSize;
    }

    public void setWriteBufferSize(int writeBufferSize) {
        this.writeBufferSize = writeBufferSize;
    }

    public String getZkServers() {
        return zkServers;
    }

    public void setZkServers(String zkServers) {
        this.zkServers = zkServers;
    }

    public int getZkSessionTimeout() {
        return zkSessionTimeout;
    }

    public void setZkSessionTimeout(int zkSessionTimeout) {
        this.zkSessionTimeout = zkSessionTimeout;
    }

    public int getZkConnectionTimeout() {
        return zkConnectionTimeout;
    }

    public void setZkConnectionTimeout(int zkConnectionTimeout) {
        this.zkConnectionTimeout = zkConnectionTimeout;
    }

    public int getZkRetryInterval() {
        return zkRetryInterval;
    }

    public void setZkRetryInterval(int zkRetryInterval) {
        this.zkRetryInterval = zkRetryInterval;
    }

    public String getZkRootPath() {
        return zkRootPath;
    }

    public void setZkRootPath(String zkRootPath) {
        this.zkRootPath = zkRootPath;
    }

    public String getRedisHost() {
        return redisHost;
    }

    public void setRedisHost(String redisHost) {
        this.redisHost = redisHost;
    }

    public int getRedisPort() {
        return redisPort;
    }

    public void setRedisPort(int redisPort) {
        this.redisPort = redisPort;
    }

    public int getRedisTimeout() {
        return redisTimeout;
    }

    public void setRedisTimeout(int redisTimeout) {
        this.redisTimeout = redisTimeout;
    }

    public String getRedisPassword() {
        return redisPassword;
    }

    public void setRedisPassword(String redisPassword) {
        this.redisPassword = redisPassword;
    }

    public int getRedisDatabase() {
        return redisDatabase;
    }

    public void setRedisDatabase(int redisDatabase) {
        this.redisDatabase = redisDatabase;
    }

    public boolean isDeduplicationEnabled() {
        return deduplicationEnabled;
    }

    public void setDeduplicationEnabled(boolean deduplicationEnabled) {
        this.deduplicationEnabled = deduplicationEnabled;
    }

    public long getDeduplicationTtl() {
        return deduplicationTtl;
    }

    public void setDeduplicationTtl(long deduplicationTtl) {
        this.deduplicationTtl = deduplicationTtl;
    }

    public long getDeduplicationCleanupInterval() {
        return deduplicationCleanupInterval;
    }

    public void setDeduplicationCleanupInterval(long deduplicationCleanupInterval) {
        this.deduplicationCleanupInterval = deduplicationCleanupInterval;
    }

    public int getHeartbeatInterval() {
        return heartbeatInterval;
    }

    public void setHeartbeatInterval(int heartbeatInterval) {
        this.heartbeatInterval = heartbeatInterval;
    }

    public int getNodeTimeout() {
        return nodeTimeout;
    }

    public void setNodeTimeout(int nodeTimeout) {
        this.nodeTimeout = nodeTimeout;
    }

    public int getMaxMessageSize() {
        return maxMessageSize;
    }

    public void setMaxMessageSize(int maxMessageSize) {
        this.maxMessageSize = maxMessageSize;
    }

    public int getMessageTTL() {
        return messageTTL;
    }

    public void setMessageTTL(int messageTTL) {
        this.messageTTL = messageTTL;
    }

    public int getRetryMaxAttempts() {
        return retryMaxAttempts;
    }

    public void setRetryMaxAttempts(int retryMaxAttempts) {
        this.retryMaxAttempts = retryMaxAttempts;
    }

    public long getRetryInterval() {
        return retryInterval;
    }

    public void setRetryInterval(long retryInterval) {
        this.retryInterval = retryInterval;
    }

    public boolean isEnableMonitoring() {
        return enableMonitoring;
    }

    public void setEnableMonitoring(boolean enableMonitoring) {
        this.enableMonitoring = enableMonitoring;
    }

    public int getMonitoringInterval() {
        return monitoringInterval;
    }

    public void setMonitoringInterval(int monitoringInterval) {
        this.monitoringInterval = monitoringInterval;
    }

    public int getMonitoringSampleRate() {
        return monitoringSampleRate;
    }

    public void setMonitoringSampleRate(int monitoringSampleRate) {
        this.monitoringSampleRate = monitoringSampleRate;
    }
}