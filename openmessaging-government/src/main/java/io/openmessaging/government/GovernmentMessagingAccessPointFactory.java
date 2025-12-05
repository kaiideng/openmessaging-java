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

package io.openmessaging.government;

import io.openmessaging.OMSContextFactory;
import io.openmessaging.MessagingAccessPoint;
import io.openmessaging.config.OMSConfig;
import io.openmessaging.government.config.GovernmentMessagingConfig;
import io.openmessaging.government.crypto.SM4Utils;
import java.util.Properties;

/**
 * 政务消息接入点工厂类
 * 用于创建SecureMessagingAccessPoint实例
 */
public class GovernmentMessagingAccessPointFactory {
    /**
     * 创建SecureMessagingAccessPoint实例
     *
     * @param properties 配置属性
     * @return SecureMessagingAccessPoint实例
     */
    public static SecureMessagingAccessPoint create(Properties properties) {
        // 创建原始MessagingAccessPoint
        MessagingAccessPoint originalAccessPoint = OMSContextFactory.createMessagingAccessPoint(properties);
        
        // 创建政务消息配置
        GovernmentMessagingConfig governmentConfig = GovernmentMessagingConfig.fromProperties(properties);
        
        // 生成默认加密密钥和初始化向量（如果未配置）
        if (governmentConfig.getEncryptKey() == null) {
            governmentConfig.setEncryptKey(SM4Utils.generateRandomKey());
        }
        if (governmentConfig.getEncryptIv() == null) {
            governmentConfig.setEncryptIv(SM4Utils.generateRandomIv());
        }
        
        // 创建并返回SecureMessagingAccessPoint实例
        return new DefaultSecureMessagingAccessPoint(originalAccessPoint, governmentConfig);
    }

    /**
     * 创建SecureMessagingAccessPoint实例
     *
     * @param endpoints 消息中间件端点
     * @param driver 消息中间件驱动类
     * @return SecureMessagingAccessPoint实例
     */
    public static SecureMessagingAccessPoint create(String endpoints, String driver) {;
        Properties properties = new Properties();
        properties.setProperty(OMSConfig.OMS_ENDPOINTS, endpoints);
        properties.setProperty(OMSConfig.OMS_DRIVER, driver);
        
        return create(properties);
    }

    /**
     * 创建SecureMessagingAccessPoint实例
     *
     * @param endpoints 消息中间件端点
     * @param driver 消息中间件驱动类
     * @param departmentId 部门ID
     * @param departmentName 部门名称
     * @return SecureMessagingAccessPoint实例
     */
    public static SecureMessagingAccessPoint create(String endpoints, String driver,
                                                   String departmentId, String departmentName) {;
        Properties properties = new Properties();
        properties.setProperty(OMSConfig.OMS_ENDPOINTS, endpoints);
        properties.setProperty(OMSConfig.OMS_DRIVER, driver);
        properties.setProperty(GovernmentMessagingConfig.OMS_GOVERNMENT_DEPARTMENT_ID, departmentId);
        properties.setProperty(GovernmentMessagingConfig.OMS_GOVERNMENT_DEPARTMENT_NAME, departmentName);
        
        return create(properties);
    }
}