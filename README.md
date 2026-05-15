# 健身管理系统微服务

一个基于微服务架构的健身管理系统，包含用户管理、训练计划、饮食建议、AI 智能训练等模块。

## 项目结构

```
.
├── fitness-frontend/          # 前端项目 (Vue.js)
├── gym-microservices/         # 后端微服务 (Spring Boot)
│   ├── gym-ai-service/        # AI 训练计划服务
│   ├── gym-common/            # 公共模块
│   ├── gym-diet-service/      # 饮食服务
│   ├── gym-gateway/           # 网关服务
│   ├── gym-training-service/  # 训练服务
│   └── gym-user-service/      # 用户服务
└── src/                       # 主项目源码
```

## 技术栈

### 后端
- Spring Boot
- Spring Security + JWT
- MyBatis
- MySQL
- Redis
- WebSocket
- Maven

### 前端
- Vue.js
- Vite
- Axios

## 功能模块

- **用户管理**：注册、登录、角色权限（管理员、教练、学员）
- **训练计划**：制定训练计划、训练记录、进度追踪
- **饮食管理**：饮食建议、营养计划、饮食记录
- **AI 智能**：AI 训练计划生成、智能调整
- **社交互动**：好友系统、聊天室、成就系统
- **数据统计**：个人数据中心、管理员统计面板

## 快速开始

### 后端启动
```bash
cd gym-microservices
mvn clean install
# 分别启动各微服务
```

### 前端启动
```bash
cd fitness-frontend
npm install
npm run dev
```

## 数据库

执行 `gym-microservices/schema-all.sql` 初始化数据库结构。

## 作者

SUBEIXING
