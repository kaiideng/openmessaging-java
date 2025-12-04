# 金融消息系统

金融高频交易场景的分布式消息交换系统，基于OpenMessaging规范设计，支持TLS 1.3加密、消息原子性投递、跨节点事务一致性校验等功能。

## 项目结构

```
finance-messaging-system/
├── finance-messaging-api/          # API模块
│   ├── src/main/java/com/finance/messaging/api/
│   │   ├── controller/            # API控制器
│   │   │   ├── MessageController.java
│   │   │   └── TransactionController.java
│   │   └── config/                # API配置
│   │       └── SwaggerConfig.java
│   └── src/main/resources/
│       └── application.yml        # API配置文件
├── finance-messaging-core/        # 核心模块
│   ├── src/main/java/com/finance/messaging/core/
│   │   ├── FinanceMessagingApplication.java  # 主启动类
│   │   ├── model/                 # 数据模型
│   │   │   └── TradeMessage.java
│   │   ├── constant/              # 常量定义
│   │   │   ├── MessageStatus.java
│   │   │   └── TradeType.java
│   │   ├── repository/            # 数据访问层
│   │   │   └── MessageRepository.java
│   │   └── service/               # 服务层
│   │       ├── MessageService.java
│   │       ├── MessageSecurityService.java
│   │       ├── TransactionService.java
│   │       └── impl/              # 服务实现
│   │           ├── MessageServiceImpl.java
│   │           ├── MessageSecurityServiceImpl.java
│   │           └── TransactionServiceImpl.java
│   └── src/main/resources/
│       └── application.yml        # 核心配置文件
├── finance-messaging-tls/         # TLS模块
│   ├── src/main/java/com/finance/messaging/tls/
│   │   ├── TlsConfiguration.java
│   │   ├── NettyTlsServer.java
│   │   ├── NettyTlsClient.java
│   │   ├── TlsServerHandler.java
│   │   └── TlsClientHandler.java
│   └── src/main/resources/
│       └── application.yml        # TLS配置文件
├── finance-messaging-web/         # Web模块
│   ├── src/main/java/com/finance/messaging/web/
│   │   ├── controller/            # Web控制器
│   │   │   ├── WebController.java
│   │   │   └── WebSocketController.java
│   │   └── config/                # Web配置
│   │       └── WebSocketConfig.java
│   └── src/main/resources/
│       ├── templates/             # Thymeleaf模板
│       │   ├── index.html
│       │   ├── messages.html
│       │   ├── message-detail.html
│       │   └── dashboard.html
│       └── application.yml        # Web配置文件
└── pom.xml                        # 父项目配置
```

## 核心功能

### 1. TLS 1.3加密通信
- 基于Netty实现TLS 1.3加密长连接
- 支持双向认证和单向认证
- 配置安全的密码套件
- 支持证书管理和信任库

### 2. 消息原子性投递
- 消息持久化存储
- 消息状态管理（PENDING、PROCESSING、SUCCESS、FAILED、ROLLBACKED、TIMEOUT）
- 消息重投机制
- 消息幂等性保证

### 3. 跨节点事务一致性
- 分布式事务管理
- 事务日志记录
- 一致性校验机制
- 事务回滚支持

### 4. 防重放/防篡改
- 消息签名验证
- 消息加密传输
- 时间戳校验
- 防重放攻击检查

### 5. Web前端可视化
- 消息流转轨迹展示
- 实时消息监控
- 消息列表和详情查看
- 消息回滚操作
- 系统仪表板

### 6. 异常告警和回滚
- 异常消息监控
- 告警通知机制
- 手动回滚功能
- 回滚日志记录

## 技术栈

- **后端框架**: Spring Boot 2.x
- **通信框架**: Netty 4.x
- **消息规范**: OpenMessaging
- **加密协议**: TLS 1.3
- **数据库**: H2（嵌入式）
- **ORM框架**: Spring Data JPA
- **前端框架**: Thymeleaf、Bootstrap 4
- **WebSocket**: STOMP over WebSocket
- **API文档**: Swagger 2
- **构建工具**: Maven

## 快速开始

### 1. 环境要求
- JDK 8或以上
- Maven 3.6或以上

### 2. 编译项目

```bash
cd finance-messaging-system
mvn clean install
```

### 3. 启动服务

#### 启动核心服务

```bash
cd finance-messaging-core
mvn spring-boot:run
```

核心服务将在 http://localhost:8080 启动

#### 启动Web服务

```bash
cd finance-messaging-web
mvn spring-boot:run
```

Web服务将在 http://localhost:8081 启动

#### 启动API服务

```bash
cd finance-messaging-api
mvn spring-boot:run
```

API服务将在 http://localhost:8082 启动

#### 启动TLS服务

```bash
cd finance-messaging-tls
mvn spring-boot:run
```

TLS服务将在 https://localhost:8443 启动

### 4. 访问系统

- Web前端: http://localhost:8081
- API文档: http://localhost:8082/swagger-ui.html
- H2数据库控制台: http://localhost:8080/h2-console

## API接口

### 消息管理接口

- `POST /api/messages/send` - 发送消息
- `GET /api/messages/{messageId}` - 根据消息ID查询消息
- `GET /api/messages/trade/{tradeId}` - 根据交易ID查询消息
- `GET /api/messages/all` - 查询所有消息
- `GET /api/messages/status/{status}` - 根据状态查询消息
- `PUT /api/messages/{messageId}/status` - 更新消息状态
- `POST /api/messages/{messageId}/rollback` - 回滚消息
- `POST /api/messages/{messageId}/validate` - 验证消息

### 事务管理接口

- `GET /api/transactions/{transactionId}/consistency` - 校验事务一致性
- `POST /api/transactions/{transactionId}/log` - 记录事务日志

## 配置说明

### 核心模块配置 (finance-messaging-core/src/main/resources/application.yml)

- 数据库配置
- JPA配置
- 消息系统配置
- 安全配置
- 性能配置
- 监控配置

### Web模块配置 (finance-messaging-web/src/main/resources/application.yml)

- Thymeleaf配置
- WebSocket配置
- 前端配置
- 监控配置

### API模块配置 (finance-messaging-api/src/main/resources/application.yml)

- API配置
- Swagger配置
- 安全配置
- 性能配置

### TLS模块配置 (finance-messaging-tls/src/main/resources/application.yml)

- TLS配置
- Netty配置
- 安全配置
- 性能配置

## 安全特性

### TLS 1.3加密
- 使用TLS 1.3协议进行加密通信
- 支持AES-256-GCM、ChaCha20-Poly1305等安全密码套件
- 证书验证和信任管理

### 消息安全
- 消息签名验证（SHA-256）
- 消息内容加密（AES）
- 防重放攻击检查
- 消息完整性校验

### 事务安全
- 分布式事务管理
- 事务日志记录
- 一致性校验
- 事务回滚机制

## 监控和管理

### 系统监控
- 消息状态监控
- 事务状态监控
- 连接状态监控
- 性能指标监控

### 管理功能
- 消息查询和管理
- 消息回滚操作
- 事务一致性校验
- 系统配置管理

## 测试

### 单元测试

```bash
mvn test
```

### 集成测试

```bash
mvn verify
```

## 部署

### 生产环境部署

1. 配置生产环境数据库（推荐使用MySQL或PostgreSQL）
2. 配置TLS证书（使用CA签发的正式证书）
3. 配置安全参数和密钥
4. 配置监控和日志系统
5. 配置负载均衡和高可用

### Docker部署

```bash
# 构建Docker镜像
mvn docker:build

# 运行Docker容器
docker run -p 8080:8080 finance-messaging-core
docker run -p 8081:8081 finance-messaging-web
docker run -p 8082:8082 finance-messaging-api
docker run -p 8443:8443 finance-messaging-tls
```

## 贡献

欢迎提交Issue和Pull Request来改进这个项目。

## 许可证

Apache License 2.0

## 联系方式

如有问题或建议，请联系：team@finance-messaging.com