# MindTrack

心理发作记录与分析系统 MVP

## 项目简介

MindTrack 是一个用于记录心理疾病患者（如抑郁症、双相情感障碍等）每次情绪/行为发作的系统，并基于历史记录生成简单规律分析。

## 技术栈

### 后端
- Spring Boot 3
- MyBatis-Plus
- MySQL
- RESTful API

### 前端
- Vue 3
- Composition API
- Element Plus
- Axios
- ECharts

## 功能特性

- 用户登录/注册
- 患者管理（添加/编辑/删除）
- 发作记录（记录诱因、情绪类型、行为表现等）
- 时间轴回放（按时间倒序展示发作记录）
- 统计分析（发作时间分布、诱因/情绪/行为统计）

## 快速开始

### 数据库初始化

```bash
mysql -u root -p < backend/src/main/resources/db/init.sql
```

### 后端启动

```bash
cd backend
mvn spring-boot:run
```

后端地址：http://localhost:8080

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端地址：http://localhost:3000

## 测试账号

- 用户名：test
- 密码：123456

## 项目结构

```
mindtrack/
├── backend/          # Spring Boot 后端
└── frontend/         # Vue 3 前端
```

## 注意事项

- 本系统仅用于记录和分析，不涉及医疗诊断和治疗
- MVP 版本，功能相对简单，可根据需求扩展
