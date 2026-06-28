# 健身管理系统

基于 Spring Boot 的个性化健身计划与进度跟踪系统，支持三端（用户端/教练端/管理端）完整功能。

## 技术栈

### 后端技术

- **框架**: Spring Boot 2.7.15
- **语言**: Java 11
- **数据库**: MySQL 8.0 + Redis
- **安全**: Spring Security + JWT
- **微服务**: Spring Cloud Gateway

### 前端技术

- **框架**: Vue 3 + TypeScript
- **UI库**: Element Plus
- **构建工具**: Vite
- **状态管理**: Pinia
- **图表**: ECharts
- **WebSocket**: SockJS + STOMP

## 项目结构

```
├── src/                              # 单体应用后端代码
│   ├── main/java/com/hxx/gym/       # Java 源代码
│   │   ├── controller/               # REST API 控制层
│   │   ├── service/                  # 业务逻辑层
│   │   ├── repository/               # 数据访问层
│   │   ├── entity/                   # 实体类
│   │   ├── security/                 # 安全配置
│   │   └── config/                   # 配置类
│   └── main/resources/               # 配置文件与SQL脚本
├── gym-microservices/                # 微服务架构版本
│   ├── gym-user-service/             # 用户服务
│   ├── gym-training-service/         # 训练服务
│   ├── gym-diet-service/             # 饮食服务
│   ├── gym-ai-service/               # AI服务
│   └── gym-gateway/                  # API网关
├── fitness-frontend/                 # 前端代码
│   └── src/views/                    # 页面视图
│       ├── user/                     # 用户端页面
│       ├── trainer/                  # 教练端页面
│       └── admin/                    # 管理端页面
└── schema-all.sql                    # 完整数据库表结构
```

## 功能特性

### 用户端

- 用户注册与登录
- 身体数据管理（身高、体重、体脂率等）
- 健身目标设定
- 个性化训练计划
- 训练进度跟踪
- 饮食建议与营养计划
- 社交互动与成就系统
- 教练咨询

### 教练端

- 学员管理
- 在线指导
- 训练计划定制
- 训练记录查看
- 成就管理

### 管理端

- 用户管理
- 教练管理与审核
- 训练计划管理
- 数据统计分析
- 系统设置

## 环境要求

- JDK 11+
- MySQL 8.0+
- Redis 6.0+
- Node.js 20+
- Maven 3.8+

## 快速开始

### 1. 数据库配置

创建数据库并导入 SQL：

```sql
CREATE DATABASE gym_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gym_db;
SOURCE schema-all.sql;
SOURCE src/main/resources/create_admin_trainer.sql;
```

### 2. 后端启动

```bash
# 进入项目目录
cd d:\Gym

# 编译项目
mvn clean package -DskipTests

# 运行单体应用
java -jar target/Gym-0.0.1-SNAPSHOT.jar
```

或者使用 Maven 直接运行：

```bash
mvn spring-boot:run
```

### 3. 前端启动

```bash
cd fitness-frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

## 配置说明

后端配置文件：`src/main/resources/application.properties`

```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/gym_db
spring.datasource.username=root
spring.datasource.password=password

# Redis配置
spring.redis.host=localhost
spring.redis.port=6379
```

## 接口文档

启动后访问：`http://localhost:8080/swagger-ui.html`

## 默认账号

| 角色  | 用户名     | 密码         |
| --- | ------- | ---------- |
| 管理员 | admin   | admin123   |
| 教练  | trainer | trainer123 |
| 用户  | user    | user123    |

## License

MIT License
