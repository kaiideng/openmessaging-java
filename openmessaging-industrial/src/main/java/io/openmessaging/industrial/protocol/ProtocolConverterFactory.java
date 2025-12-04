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

import io.openmessaging.message.MessageFactory;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import java.util.concurrent.ExecutionException;

/**
 * 协议转换器工厂类，用于创建和管理不同类型的协议转换器实例
 */
public class ProtocolConverterFactory {

    private final MessageFactory messageFactory;
    private final LoadingCache<ProtocolConverter.ProtocolType, ProtocolConverter> converterCache;

    public ProtocolConverterFactory(MessageFactory messageFactory) {
        this.messageFactory = messageFactory;
        this.converterCache = CacheBuilder.newBuilder()
            .build(new CacheLoader<ProtocolConverter.ProtocolType, ProtocolConverter>() {
                @Override
                public ProtocolConverter load(ProtocolConverter.ProtocolType protocolType) throws Exception {
                    return createConverter(protocolType);
                }
            });
    }

    /**
     * 根据协议类型获取协议转换器实例
     *
     * @param protocolType 协议类型
     * @return 协议转换器实例
     */
    public ProtocolConverter getConverter(ProtocolConverter.ProtocolType protocolType) {
        try {
            return converterCache.get(protocolType);
        } catch (ExecutionException e) {
            throw new RuntimeException("Failed to get protocol converter for type: " + protocolType, e.getCause());
        }
    }

    /**
     * 创建协议转换器实例
     *
     * @param protocolType 协议类型
     * @return 协议转换器实例
     */
    private ProtocolConverter createConverter(ProtocolConverter.ProtocolType protocolType) {
        switch (protocolType) {
            case OPC_UA:
                return new OpcUaProtocolConverter(messageFactory);
            case MQTT_SPARKPLUG:
                return new MqttSparkplugProtocolConverter(messageFactory);
            default:
                throw new IllegalArgumentException("Unsupported protocol type: " + protocolType);
        }
    }
}