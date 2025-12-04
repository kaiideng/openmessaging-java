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

package io.openmessaging.broker;

import io.openmessaging.broker.config.BrokerConfig;
import io.openmessaging.broker.service.MessageService;
import io.openmessaging.broker.service.impl.MessageServiceImpl;
import io.openmessaging.broker.manager.ClusterManager;
import io.openmessaging.broker.manager.impl.ClusterManagerImpl;
import io.openmessaging.broker.netty.TcpServer;
import io.openmessaging.broker.web.WebServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 消息代理启动类
 */
public class BrokerStartup {

    private static final Logger logger = LoggerFactory.getLogger(BrokerStartup.class);

    private static TcpServer tcpServer;
    private static WebServer webServer;
    private static MessageService messageService;
    private static ClusterManager clusterManager;

    public static void main(String[] args) {
        logger.info("Starting OpenMessaging Broker...");

        try {
            // 加载配置
            BrokerConfig config = new BrokerConfig();
            config.load();

            // 初始化服务
            messageService = new MessageServiceImpl(config);
            clusterManager = new ClusterManagerImpl(config);

            // 启动服务
            startServices(config);

            // 注册关闭钩子
            registerShutdownHook();

            logger.info("OpenMessaging Broker started successfully");

            // 保持主线程运行
            Thread.currentThread().join();
        } catch (Exception e) {
            logger.error("Failed to start OpenMessaging Broker", e);
            System.exit(1);
        }
    }

    private static void startServices(BrokerConfig config) {
        // 启动消息服务
        try {
            messageService.start();
            logger.info("Message service started");
        } catch (Exception e) {
            logger.error("Failed to start message service", e);
            throw new RuntimeException(e);
        }

        // 启动集群管理
        try {
            clusterManager.start();
            logger.info("Cluster manager started");
        } catch (Exception e) {
            logger.error("Failed to start cluster manager", e);
            throw new RuntimeException(e);
        }

        // 启动TCP服务器（使用单独的线程）
        ExecutorService tcpServerExecutor = Executors.newSingleThreadExecutor();
        tcpServerExecutor.execute(() -> {
            try {
                tcpServer = new TcpServer(config, messageService, clusterManager);
                tcpServer.start();
                logger.info("TCP server started on port {}", config.getTcpPort());
            } catch (Exception e) {
                logger.error("Failed to start TCP server", e);
            }
        });

        // 启动Web服务器（使用单独的线程）
        ExecutorService webServerExecutor = Executors.newSingleThreadExecutor();
        webServerExecutor.execute(() -> {
            try {
                webServer = new WebServer(config, messageService, clusterManager);
                webServer.start();
                logger.info("Web server started on port {}", config.getWebPort());
            } catch (Exception e) {
                logger.error("Failed to start web server", e);
            }
        });
    }

    private static void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutting down OpenMessaging Broker...");

            try {
                if (tcpServer != null) {
                    tcpServer.stop();
                    logger.info("TCP server stopped");
                }
            } catch (Exception e) {
                logger.error("Failed to stop TCP server", e);
            }

            try {
                if (webServer != null) {
                    webServer.stop();
                    logger.info("Web server stopped");
                }
            } catch (Exception e) {
                logger.error("Failed to stop web server", e);
            }

            try {
                if (messageService != null) {
                    messageService.stop();
                    logger.info("Message service stopped");
                }
            } catch (Exception e) {
                logger.error("Failed to stop message service", e);
            }

            try {
                if (clusterManager != null) {
                    clusterManager.stop();
                    logger.info("Cluster manager stopped");
                }
            } catch (Exception e) {
                logger.error("Failed to stop cluster manager", e);
            }

            logger.info("OpenMessaging Broker shutdown completed");
        }));
    }
}
