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
import io.openmessaging.message.MessageFactory;
import org.eclipse.milo.opcua.stack.core.types.builtin.DataValue;
import org.eclipse.milo.opcua.stack.core.types.builtin.NodeId;
import org.eclipse.milo.opcua.stack.core.types.builtin.Variant;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * OPC UA协议转换器实现类
 */
public class OpcUaProtocolConverter implements ProtocolConverter {

    private final MessageFactory messageFactory;

    public OpcUaProtocolConverter(MessageFactory messageFactory) {
        this.messageFactory = messageFactory;
    }

    @Override
    public Message fromIndustrialMessage(Object industrialMessage, ProtocolType protocolType) {
        if (protocolType != ProtocolType.OPC_UA) {
            throw new IllegalArgumentException("Unsupported protocol type: " + protocolType);
        }

        if (!(industrialMessage instanceof OpcUaMessageWrapper)) {
            throw new IllegalArgumentException("Invalid industrial message type: " + industrialMessage.getClass().getName());
        }

        OpcUaMessageWrapper opcUaMessage = (OpcUaMessageWrapper) industrialMessage;
        Message omsMessage = messageFactory.createMessage(
            "industrial://opcua/" + opcUaMessage.getNodeId().getNamespaceIndex() + "/" + opcUaMessage.getNodeId().getIdentifier(),
            opcUaMessage.getValue().getValue().toString().getBytes(StandardCharsets.UTF_8)
        );

        // 设置消息属性
        omsMessage.properties().put("protocol", "OPC_UA");
        omsMessage.properties().put("nodeId", opcUaMessage.getNodeId().toString());
        omsMessage.properties().put("timestamp", String.valueOf(opcUaMessage.getValue().getSourceTime().getJavaTime()));
        omsMessage.properties().put("dataType", opcUaMessage.getValue().getValue().getDataType().toString());

        return omsMessage;
    }

    @Override
    public Object toIndustrialMessage(Message omsMessage, ProtocolType protocolType) {
        if (protocolType != ProtocolType.OPC_UA) {
            throw new IllegalArgumentException("Unsupported protocol type: " + protocolType);
        }

        // 从OpenMessaging消息中提取OPC UA相关信息
        String nodeIdStr = omsMessage.properties().getString("nodeId");
        if (nodeIdStr == null) {
            throw new IllegalArgumentException("Missing nodeId in OMS message properties");
        }

        NodeId nodeId = NodeId.parse(nodeIdStr);
        Variant variant = new Variant(new String(omsMessage.getData(), StandardCharsets.UTF_8));
        DataValue dataValue = new DataValue(variant);

        return new OpcUaMessageWrapper(nodeId, dataValue);
    }

    /**
     * OPC UA消息包装类
     */
    public static class OpcUaMessageWrapper {
        private final NodeId nodeId;
        private final DataValue value;

        public OpcUaMessageWrapper(NodeId nodeId, DataValue value) {
            this.nodeId = nodeId;
            this.value = value;
        }

        public NodeId getNodeId() {
            return nodeId;
        }

        public DataValue getValue() {
            return value;
        }
    }
}