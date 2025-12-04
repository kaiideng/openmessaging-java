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

import com.fasterxml.jackson.databind.ObjectMapper;
import io.openmessaging.message.Message;
import io.openmessaging.message.MessageFactory;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * MQTT Sparkplug协议转换器实现类
 */
public class MqttSparkplugProtocolConverter implements ProtocolConverter {

    private final MessageFactory messageFactory;
    private final ObjectMapper objectMapper;

    public MqttSparkplugProtocolConverter(MessageFactory messageFactory) {
        this.messageFactory = messageFactory;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Message fromIndustrialMessage(Object industrialMessage, ProtocolType protocolType) {
        if (protocolType != ProtocolType.MQTT_SPARKPLUG) {
            throw new IllegalArgumentException("Unsupported protocol type: " + protocolType);
        }

        if (!(industrialMessage instanceof MqttSparkplugMessageWrapper)) {
            throw new IllegalArgumentException("Invalid industrial message type: " + industrialMessage.getClass().getName());
        }

        MqttSparkplugMessageWrapper sparkplugMessage = (MqttSparkplugMessageWrapper) industrialMessage;
        try {
            // 解析Sparkplug消息负载
            Map<String, Object> payloadMap = objectMapper.readValue(sparkplugMessage.getMessage().getPayload(), Map.class);

            // 创建OpenMessaging消息
            Message omsMessage = messageFactory.createMessage(
                "industrial://mqtt-sparkplug/" + sparkplugMessage.getTopic(),
                sparkplugMessage.getMessage().getPayload()
            );

            // 设置消息属性
        omsMessage.properties().put("protocol", "MQTT_SPARKPLUG");
        omsMessage.properties().put("topic", sparkplugMessage.getTopic());
        omsMessage.properties().put("qos", String.valueOf(sparkplugMessage.getMessage().getQos()));
        omsMessage.properties().put("retained", String.valueOf(sparkplugMessage.getMessage().isRetained()));
        omsMessage.properties().put("timestamp", String.valueOf(System.currentTimeMillis()));

        // 添加Sparkplug消息特定属性
        if (payloadMap.containsKey("timestamp")) {
            omsMessage.properties().put("sparkplug_timestamp", payloadMap.get("timestamp").toString());
        }
        if (payloadMap.containsKey("metrics")) {
            omsMessage.properties().put("sparkplug_metrics_count", String.valueOf(((Map<?, ?>) payloadMap.get("metrics")).size()));
        }

            return omsMessage;
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert MQTT Sparkplug message to OMS message", e);
        }
    }

    @Override
    public Object toIndustrialMessage(Message omsMessage, ProtocolType protocolType) {
        if (protocolType != ProtocolType.MQTT_SPARKPLUG) {
            throw new IllegalArgumentException("Unsupported protocol type: " + protocolType);
        }

        try {
            // 从OpenMessaging消息中提取MQTT相关信息
        String topic = omsMessage.properties().getString("topic");
        if (topic == null) {
            throw new IllegalArgumentException("Missing topic in OMS message properties");
        }

        int qos = 0;
        if (omsMessage.properties().containsKey("qos")) {
            qos = Integer.parseInt(omsMessage.properties().getString("qos"));
        }

        boolean retained = false;
        if (omsMessage.properties().containsKey("retained")) {
            retained = Boolean.parseBoolean(omsMessage.properties().getString("retained"));
        }

            // 创建MQTT消息
        MqttMessage mqttMessage = new MqttMessage(omsMessage.getData());
        mqttMessage.setQos(qos);
        mqttMessage.setRetained(retained);

            return new MqttSparkplugMessageWrapper(topic, mqttMessage);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert OMS message to MQTT Sparkplug message", e);
        }
    }

    /**
     * MQTT Sparkplug消息包装类
     */
    public static class MqttSparkplugMessageWrapper {
        private final String topic;
        private final MqttMessage message;

        public MqttSparkplugMessageWrapper(String topic, MqttMessage message) {
            this.topic = topic;
            this.message = message;
        }

        public String getTopic() {
            return topic;
        }

        public MqttMessage getMessage() {
            return message;
        }
    }
}