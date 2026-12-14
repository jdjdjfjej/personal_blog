# 个人博客系统

基于 Vue 3 + Spring Boot 3 的前后端分离个人博客系统，包含前台博客展示和后台内容管理。

## 功能特性

- 用户注册、登录，基于 JWT 的认证与角色权限控制
- 文章发布、编辑、删除、我的文章、文章详情与浏览量统计
- 分类管理、按分类浏览文章
- 评论查看、发布和删除
- 管理员文章审核（通过 / 拒绝）
- 后台仪表盘、文章管理、分类管理、审核管理和数据统计
- 前台首页、分类页、文章详情、登录注册页面

## 技术栈

| 部分 | 技术 |
| --- | --- |
| 前端 | Vue 3、Vite、Vue Router、Pinia、Element Plus、Axios |
| 后端 | Spring Boot 3.2、Java 17、Spring Security、JWT、MyBatis-Plus、Hutool |
| 数据库 | MySQL 8 |
| 构建 | Maven、npm |

## 系统架构

```mermaid
flowchart LR
    U[浏览器] --> F[Vue 3 + Vite 前端]
    F -->|/api REST 接口| B[Spring Boot 3 后端]
    B --> S[Spring Security + JWT]
    B --> M[MyBatis-Plus]
    M --> D[(MySQL 8)]
```

## 目录结构

```text
个人博客系统/
├── vue3-blog/            # 前端项目
│   ├── src/
│   ├── package.json
│   └── vite.config.js
└── personal-blog/        # 后端项目
    ├── src/main/java/com/blog/
    ├── src/main/resources/
    ├── personal_blog.sql
    └── pom.xml
```

## 本地运行

### 1. 环境准备

- JDK 17
- Maven 3.9+
- Node.js 18+
- MySQL 8.x

### 2. 初始化数据库

创建数据库：

```sql
CREATE DATABASE personal_blog CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

导入 `personal-blog/personal_blog.sql`，或使用 Navicat / MySQL 命令行导入。

### 3. 配置后端

复制配置模板：

```powershell
Copy-Item personal-blog\src\main\resources\application.example.yml personal-blog\src\main\resources\application.yml
```

然后修改 `application.yml` 中的 MySQL 账号密码和 JWT 密钥。

用 IDEA 打开 `personal-blog`，运行 `com.blog.BlogApplication`；或在项目目录执行：

```powershell
mvn spring-boot:run
```

后端启动在 `http://localhost:8080`，接口前缀为 `/api`。

### 4. 启动前端

```powershell
cd vue3-blog
npm install
npm run dev
```

浏览器访问 `http://localhost:3000`。

### 5. 演示账号

导入 SQL 后可使用以下测试账号登录（仅用于本地演示，部署到公网前请修改密码）：

- 用户名：`admin`
- 密码：`123456`

## API 模块

| 模块 | 前缀 |
| --- | --- |
| 认证 | `/api/auth` |
| 文章 | `/api/articles` |
| 文章审核 | `/api/articles/review` |
| 分类 | `/api/categories` |
| 评论 | `/api/comment` |
| 统计 | `/api/statistics` |

## 说明

- 本地配置文件 `application.yml` 不提交到仓库，请根据 `application.example.yml` 自行创建。
- SQL 文件和演示账号仅用于项目演示。
