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
package io.openmessaging.industrial.protocol;

import io.openmessaging.message.Message;

/**
 * 工业协议转换器接口，用于实现不同工业协议与OpenMessaging协议之间的双向转换
 */
public interface ProtocolConverter {

    /**
     * 将工业协议消息转换为OpenMessaging消息
     *
     * @param industrialMessage 工业协议消息
     * @param protocolType      工业协议类型
     * @return OpenMessaging消息
     */
    Message fromIndustrialMessage(Object industrialMessage, ProtocolType protocolType);

    /**
     * 将OpenMessaging消息转换为工业协议消息
     *
     * @param omsMessage   OpenMessaging消息
     * @param protocolType 工业协议类型
     * @return 工业协议消息
     */
    Object toIndustrialMessage(Message omsMessage, ProtocolType protocolType);

    /**
     * 工业协议类型枚举
     */
    enum ProtocolType {
        OPC_UA,
        MQTT_SPARKPLUG
    }
}