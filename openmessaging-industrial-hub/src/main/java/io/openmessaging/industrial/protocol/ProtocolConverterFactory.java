package io.openmessaging.industrial.protocol;

import io.openmessaging.industrial.protocol.opcua.OpcUaProtocolConverter;
import io.openmessaging.industrial.protocol.mqttsparkplug.MqttSparkplugProtocolConverter;

import java.util.HashMap;
import java.util.Map;

/**
 * 协议转换器工厂类，用于根据协议类型获取相应的协议转换器实例
 */
public class ProtocolConverterFactory {

    private static final Map<ProtocolConverter.ProtocolType, ProtocolConverter> CONVERTER_MAP = new HashMap<>();

    static {
        // 初始化所有支持的协议转换器
        CONVERTER_MAP.put(ProtocolConverter.ProtocolType.OPC_UA, new OpcUaProtocolConverter());
        CONVERTER_MAP.put(ProtocolConverter.ProtocolType.MQTT_SPARKPLUG, new MqttSparkplugProtocolConverter());
    }

    /**
     * 根据协议类型获取相应的协议转换器实例
     * 
     * @param protocolType 协议类型
     * @return 协议转换器实例
     * @throws IllegalArgumentException 如果不支持指定的协议类型
     */
    public static ProtocolConverter getConverter(ProtocolConverter.ProtocolType protocolType) {
        ProtocolConverter converter = CONVERTER_MAP.get(protocolType);
        if (converter == null) {
            throw new IllegalArgumentException("Unsupported protocol type: " + protocolType);
        }
        return converter;
    }

    /**
     * 检查是否支持指定的协议类型
     * 
     * @param protocolType 协议类型
     * @return 如果支持返回true，否则返回false
     */
    public static boolean supportsProtocol(ProtocolConverter.ProtocolType protocolType) {
        return CONVERTER_MAP.containsKey(protocolType);
    }

    /**
     * 获取所有支持的协议类型
     * 
     * @return 所有支持的协议类型数组
     */
    public static ProtocolConverter.ProtocolType[] getSupportedProtocols() {
        return CONVERTER_MAP.keySet().toArray(new ProtocolConverter.ProtocolType[0]);
    }
}