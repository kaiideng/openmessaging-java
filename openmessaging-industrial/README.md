# OpenMessaging Industrial Message Hub

基于 OpenMessaging 开发的面向工业互联网的设备协同消息枢纽，提供工业协议转换、设备协同和消息路由功能。

## 功能特性

### 1. 工业协议支持
- **OPC UA 协议**：支持 OPC UA 协议与 OpenMessaging 协议的双向转换
- **MQTT Sparkplug 协议**：支持 MQTT Sparkplug B 协议与 OpenMessaging 协议的双向转换
- **可扩展架构**：支持添加新的工业协议转换器

### 2. 设备管理
- **设备注册与注销**：支持工业设备的注册、信息管理和注销
- **连接状态监控**：实时监控设备的连接状态和在线时长
- **心跳管理**：通过心跳机制检测设备在线状态
- **设备统计**：提供设备类型、协议分布等统计信息

### 3. 消息路由
- **基于规则的路由**：支持自定义消息路由规则
- **工作流支持**：支持按生产流程进行消息路由
- **高性能路由**：确保消息延迟 ≤ 150ms
- **路由统计**：提供路由成功率、延迟等统计信息

### 4. 消息调度
- **定时消息**：支持在指定时间发送消息
- **工作流调度**：支持按生产流程顺序调度消息
- **时序控制**：确保消息按正确的时序发送
- **调度统计**：提供调度成功率、延迟等统计信息

### 5. 系统监控
- **设备监控**：监控设备连接数、消息计数等
- **协议转换监控**：监控协议转换成功率、延迟等
- **消息路由监控**：监控消息路由成功率、延迟等
- **系统资源监控**：监控 CPU、内存、线程等系统资源使用情况

## 架构设计

### 核心组件

```
┌─────────────────────────────────────────────────────────────┐
│                    IndustrialMessageHub                     │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│  │ DeviceManager│  │MessageRouter │  │MessageScheduler│  │SystemMonitor │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘
│         │                 │                  │                   │
│         ▼                 ▼                  ▼                   ▼
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│  │ DeviceInfo   │  │ RoutingRule  │  │ ScheduledMsg │  │ StatsCollector│
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

### 协议转换模块

```
┌─────────────────────────────────────────────────────────────┐
│                  ProtocolConverterFactory                   │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│  │ OpcUaConverter│  │MqttConverter│  │  CustomConverter │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘
│         │                 │                  │
│         ▼                 ▼                  ▼
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│  │ OPC UA Protocol │  │MQTT Protocol│  │  Custom Protocol │
│  └──────────────┘  └──────────────┘  └──────────────┘
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

## 快速开始

### 1. 依赖配置

在 `pom.xml` 中添加以下依赖：

```xml
<dependency>
    <groupId>io.openmessaging</groupId>
    <artifactId>openmessaging-industrial</artifactId>
    <version>1.0.0-beta-SNAPSHOT</version>
</dependency>
```

### 2. 初始化工业消息枢纽

```java
import io.openmessaging.industrial.IndustrialMessageHub;

public class Application {
    public static void main(String[] args) {
        // 创建工业消息枢纽实例
        IndustrialMessageHub messageHub = new IndustrialMessageHub();
        
        // 启动工业消息枢纽
        messageHub.start();
        
        // 添加关闭钩子
        Runtime.getRuntime().addShutdownHook(new Thread(messageHub::stop));
        
        // 保持程序运行
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
```

### 3. 注册设备

```java
import io.openmessaging.industrial.protocol.ProtocolType;
import java.util.HashMap;
import java.util.Map;

// 注册设备
String deviceId = "robot-001";
Map<String, String> properties = new HashMap<>();
properties.put("model", "IRB 6700");
properties.put("manufacturer", "ABB");
properties.put("location", "Factory Floor A");

messageHub.registerDevice(deviceId, "robot", ProtocolType.MQTT_SPARKPLUG, properties);

// 设备连接
messageHub.deviceConnected(deviceId);
```

### 4. 处理工业设备消息

```java
import io.openmessaging.industrial.protocol.ProtocolType;
import java.util.HashMap;
import java.util.Map;

// 处理工业设备消息
String deviceId = "sensor-001";
String rawMessage = "{\"temperature\": 25.5, \"timestamp\": 1234567890}";
Map<String, String> messageProperties = new HashMap<>();
messageProperties.put("messageType", "telemetry");

messageHub.processIndustrialMessage(ProtocolType.MQTT_SPARKPLUG, deviceId, rawMessage.getBytes(), messageProperties);
```

### 5. 添加路由规则

```java
import io.openmessaging.industrial.routing.RoutingRule;

// 添加路由规则
RoutingRule rule = RoutingRule.builder()
    .ruleId("rule-001")
    .workflowId("workflow-001")
    .condition("messageType == 'telemetry' AND temperature > 30")
    .destination("alert-topic")
    .priority(1)
    .build();

messageHub.addRoutingRule(rule);
```

### 6. 调度消息

```java
import io.openmessaging.Message;

// 创建消息
Message message = Message.builder()
    .topic("command-topic")
    .body("{\"command\": \"start\", \"parameter\": 10}".getBytes())
    .build();

// 调度消息在5秒后发送
long sendTime = System.currentTimeMillis() + 5000;
String scheduleId = messageHub.scheduleMessage(message, "robot-001", sendTime);
```

### 7. 获取系统监控统计

```java
import io.openmessaging.industrial.monitoring.SystemMonitor;

// 获取系统监控统计信息
SystemMonitor.SystemMonitoringStats stats = messageHub.getSystemStats();

// 打印设备统计
System.out.println("Total devices: " + stats.getDeviceStats().getTotalDevices());
System.out.println("Active devices: " + stats.getDeviceStats().getActiveDevices());

// 打印协议转换统计
SystemMonitor.ProtocolConversionStats conversionStats = stats.getProtocolConversionStats().get("MQTT_SPARKPLUG");
if (conversionStats != null) {
    System.out.println("MQTT conversion success rate: " + conversionStats.getSuccessRate() + "%");
    System.out.println("MQTT conversion average duration: " + conversionStats.getAverageDuration() + "ms");
}

// 打印系统资源统计
SystemMonitor.SystemResourceSnapshot resourceStats = stats.getSystemResourceStats();
System.out.println("CPU usage: " + resourceStats.getCpuUsage() + "%");
System.out.println("Memory usage: " + resourceStats.getMemoryUsagePercent() + "%");
```

## 性能指标

- **设备连接数**：支持 25 万+ 工业设备长连接
- **消息延迟**：工业场景下消息延迟 ≤ 150ms
- **协议转换**：支持每秒 10 万+ 消息的协议转换
- **消息路由**：支持每秒 50 万+ 消息的路由处理

## 扩展开发

### 添加新的协议转换器

1. 实现 `ProtocolConverter` 接口：

```java
import io.openmessaging.industrial.protocol.ProtocolConverter;
import io.openmessaging.Message;
import java.util.Map;

public class CustomProtocolConverter implements ProtocolConverter {
    @Override
    public Message fromIndustrialMessage(String deviceId, byte[] rawMessage, Map<String, String> properties) {
        // 实现工业协议到 OpenMessaging 协议的转换
        return null;
    }

    @Override
    public byte[] toIndustrialMessage(String deviceId, Message omMessage) {
        // 实现 OpenMessaging 协议到工业协议的转换
        return null;
    }
}
```

2. 在 `ProtocolConverterFactory` 中注册新的转换器：

```java
protocolConverterFactory.registerConverter(ProtocolType.CUSTOM, new CustomProtocolConverter());
```

## 配置参数

### 系统配置

| 参数名称 | 默认值 | 描述 |
|---------|--------|------|
| `worker.thread.pool.size` | `Runtime.getRuntime().availableProcessors() * 2` | 工作线程池大小 |
| `monitor.interval.seconds` | `5` | 系统监控数据收集间隔（秒） |
| `device.heartbeat.timeout.seconds` | `30` | 设备心跳超时时间（秒） |
| `message.scheduler.pool.size` | `10` | 消息调度线程池大小 |

### 协议配置

| 参数名称 | 默认值 | 描述 |
|---------|--------|------|
| `opcua.server.url` | `opc.tcp://localhost:4840` | OPC UA 服务器地址 |
| `mqtt.broker.url` | `tcp://localhost:1883` | MQTT  broker 地址 |
| `mqtt.client.id` | `industrial-message-hub` | MQTT 客户端 ID |

## 监控与管理

### JMX 监控

系统支持通过 JMX 进行监控和管理，主要 MBean 包括：

- `io.openmessaging.industrial:type=DeviceManager` - 设备管理
- `io.openmessaging.industrial:type=MessageRouter` - 消息路由
- `io.openmessaging.industrial:type=MessageScheduler` - 消息调度
- `io.openmessaging.industrial:type=SystemMonitor` - 系统监控

### REST API

系统提供 REST API 用于监控和管理：

- `GET /api/devices` - 获取所有设备信息
- `GET /api/devices/{deviceId}` - 获取指定设备信息
- `GET /api/stats` - 获取系统统计信息
- `GET /api/rules` - 获取所有路由规则
- `POST /api/rules` - 添加新的路由规则
- `DELETE /api/rules/{ruleId}` - 删除指定路由规则

## 部署指南

### 环境要求

- Java 8+ 
- Maven 3.5+ 
- OpenMessaging 兼容的消息中间件

### 构建项目

```bash
mvn clean install
```

### 运行项目

```bash
java -jar openmessaging-industrial-1.0.0-beta-SNAPSHOT.jar
```

### Docker 部署

```dockerfile
FROM openjdk:8-jre-alpine
COPY target/openmessaging-industrial-1.0.0-beta-SNAPSHOT.jar /app/
WORKDIR /app
EXPOSE 8080
CMD ["java", "-jar", "openmessaging-industrial-1.0.0-beta-SNAPSHOT.jar"]
```

## 许可证

Apache License 2.0
