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

package io.openmessaging.broker.protocol;

/**
 * 协议工厂类，用于创建消息协议实例
 */
public class ProtocolFactory {

    /**
     * 创建默认的消息协议实例
     *
     * @return 消息协议实例
     */
    public static MessageProtocol createProtocol() {
        return new DefaultMessageProtocol();
    }

    /**
     * 根据协议类型创建消息协议实例
     *
     * @param protocolType 协议类型
     * @return 消息协议实例
     */
    public static MessageProtocol createProtocol(String protocolType) {
        switch (protocolType.toLowerCase()) {
            case "default":
                return new DefaultMessageProtocol();
            // 可以添加更多协议类型
            default:
                throw new IllegalArgumentException("Unsupported protocol type: " + protocolType);
        }
    }
}
