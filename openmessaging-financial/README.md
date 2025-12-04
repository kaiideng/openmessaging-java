# 金融交易消息系统

基于OpenMessaging开发的适配金融高频交易场景的分布式消息交换系统。

## 功能特性

### 核心功能
- **高性能消息处理**：支撑20万+交易终端加密长连接（TLS 1.3）
- **消息原子性投递**：保障消息的可靠投递和处理
- **跨节点事务一致性**：实现分布式事务的ACID特性
- **防重放/防篡改机制**：确保消息的唯一性和完整性
- **低延迟保证**：核心交易消息延迟≤30ms

### 可视化功能
- **实时监控仪表盘**：显示系统统计信息和关键指标
- **消息流转轨迹**：可视化展示消息在系统中的处理过程
- **一致性校验结果**：实时查看消息的一致性校验状态
- **异常告警管理**：及时发现和处理系统异常
- **手动回滚功能**：支持对异常消息的手动回滚操作

## 系统架构

### 模块结构
```
openmessaging-financial/
├── financial-common/          # 通用组件和工具类
├── financial-broker/          # 消息中间件核心服务
├── financial-client/          # 客户端SDK
└── financial-web/             # 前端可视化界面
```

### 技术栈

#### 后端技术
- **Java 8+**：开发语言
- **Spring Boot**：应用框架
- **Netty**：高性能网络通信
- **Redis**：缓存和状态存储
- **TLS 1.3**：安全加密通信
- **OpenMessaging**：消息标准

#### 前端技术
- **HTML5/CSS3**：页面结构和样式
- **JavaScript**：交互逻辑
- **Bootstrap**：UI框架
- **ECharts**：数据可视化
- **Thymeleaf**：模板引擎

## 快速开始

### 环境要求
- Java 8+ 
- Maven 3.6+ 
- Redis 5.0+ 

### 编译项目
```bash
mvn clean install -DskipTests
```

### 启动服务

#### 1. 启动Redis服务
```bash
redis-server
```

#### 2. 启动Broker服务
```bash
cd financial-broker
mvn spring-boot:run
```

#### 3. 启动Web服务
```bash
cd financial-web
mvn spring-boot:run
```

#### 4. 运行客户端示例
```bash
cd financial-client
mvn exec:java -Dexec.mainClass="org.openmessaging.financial.client.ClientExample"
```

### 访问前端界面
打开浏览器访问：http://localhost:8081/financial-web

## 核心组件说明

### financial-common 模块
通用组件库，包含：
- 消息模型定义
- 工具类（加密、序列化、时间处理等）
- 常量定义

### financial-broker 模块
消息中间件核心服务，包含：
- **NettyServer**：高性能TLS服务器
- **MessageHandler**：消息处理逻辑
- **MessageProcessingService**：消息处理服务
- **MessageValidationService**：消息验证服务
- **ReplayProtectionService**：防重放服务
- **MessageTraceService**：消息跟踪服务
- **AlarmService**：告警服务

### financial-client 模块
客户端SDK，包含：
- **FinancialMessageClient**：消息客户端
- **ClientMessageHandler**：客户端消息处理器
- **ClientExample**：使用示例

### financial-web 模块
前端可视化界面，包含：
- **DashboardController**：前端控制器
- **index.html**：主页面
- **ECharts集成**：数据可视化

## API接口

### REST API

#### 系统统计
```
GET /api/statistics
```

#### 查询消息
```
GET /api/messages/{messageId}
```

#### 查询消息跟踪
```
GET /api/messages/{messageId}/trace
```

#### 手动回滚消息
```
POST /api/messages/{messageId}/rollback
```

#### 获取告警列表
```
GET /api/alarms?limit=20
```

#### 获取告警详情
```
GET /api/alarms/{alarmId}
```

#### 更新告警状态
```
POST /api/alarms/{alarmId}/status?status=RESOLVED&handler=admin&remark=已处理
```

## 安全特性

### 加密通信
- 使用TLS 1.3协议进行端到端加密
- 支持自签名证书和CA证书
- 提供证书管理功能

### 消息安全
- **防篡改**：使用SHA-256签名验证消息完整性
- **防重放**：基于Redis的时间窗口机制
- **消息过期**：自动清理过期消息

### 访问控制
- IP白名单机制
- API密钥认证
- 权限分级管理

## 性能优化

### 网络优化
- 使用Netty的NIO模型
- 零拷贝技术
- 批量发送和接收

### 内存优化
- 对象池化
- 内存复用
- 垃圾回收优化

### 存储优化
- Redis持久化配置
- 数据压缩
- 索引优化

## 监控和告警

### 监控指标
- 消息吞吐量
- 消息延迟
- 连接数
- 错误率
- 内存使用情况
- CPU使用情况

### 告警类型
- 消息处理失败
- 连接异常
- 性能指标超限
- 系统资源不足

## 部署建议

### 生产环境部署
- 使用负载均衡器分发请求
- 配置Redis集群
- 启用监控和日志收集
- 定期备份数据

### 高可用性
- 多节点部署
- 故障自动切换
- 数据冗余存储

## 开发指南

### 代码规范
- 遵循Java编码规范
- 使用SLF4J进行日志记录
- 编写单元测试

### 开发流程
1. 需求分析
2. 设计评审
3. 编码实现
4. 单元测试
5. 集成测试
6. 代码审查
7. 部署上线

## 贡献指南

1. Fork项目
2. 创建特性分支
3. 提交更改
4. 推送到分支
5. 创建Pull Request

## 许可证

Apache License 2.0

## 联系方式

如有问题或建议，请通过以下方式联系：
- 邮箱：dev@openmessaging.org
- 论坛：https://forum.openmessaging.org
- GitHub：https://github.com/openmessaging/openmessaging-java