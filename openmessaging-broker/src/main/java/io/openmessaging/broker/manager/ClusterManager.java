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

package io.openmessaging.broker.manager;

import io.openmessaging.broker.model.ClusterNode;
import io.openmessaging.broker.model.RouteInfo;
import java.util.List;
import java.util.Map;

/**
 * 集群管理接口，负责管理集群节点和路由拓扑
 */
public interface ClusterManager {

    /**
     * 启动集群管理服务
     */
    void start();

    /**
     * 停止集群管理服务
     */
    void stop();

    /**
     * 注册当前节点到集群
     */
    void registerSelf();

    /**
     * 获取所有集群节点
     * @return 节点列表
     */
    List<ClusterNode> getAllNodes();

    /**
     * 获取节点信息
     * @param nodeId 节点ID
     * @return 节点信息
     */
    ClusterNode getNodeInfo(String nodeId);

    /**
     * 检查节点是否存活
     * @param nodeId 节点ID
     * @return 是否存活
     */
    boolean isNodeAlive(String nodeId);

    /**
     * 注册主题路由信息
     * @param topic 主题名称
     * @param routeInfo 路由信息
     */
    void registerTopicRoute(String topic, RouteInfo routeInfo);

    /**
     * 获取主题路由信息
     * @param topic 主题名称
     * @return 路由信息
     */
    RouteInfo getTopicRoute(String topic);

    /**
     * 获取所有主题的路由信息
     * @return 路由信息映射
     */
    Map<String, RouteInfo> getAllTopicRoutes();

    /**
     * 移除主题路由信息
     * @param topic 主题名称
     */
    void removeTopicRoute(String topic);

    /**
     * 获取集群统计信息
     * @return 统计信息映射
     */
    Map<String, Object> getClusterStatistics();

    /**
     * 处理节点加入事件
     * @param node 加入的节点
     */
    void onNodeJoin(ClusterNode node);

    /**
     * 处理节点离开事件
     * @param nodeId 离开的节点ID
     */
    void onNodeLeave(String nodeId);
}
