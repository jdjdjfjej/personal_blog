# 个人博客系统 - 前端

## 项目结构

```
前端/
├── public/                    # 静态资源
├── src/
│   ├── assets/               # 资源文件
│   ├── components/           # 公共组件
│   │   ├── Header.vue       # 头部组件
│   │   ├── Footer.vue       # 底部组件
│   │   └── ArticleCard.vue  # 文章卡片组件
│   ├── views/               # 页面组件
│   │   ├── frontend/        # 前台页面
│   │   │   ├── Home.vue    # 首页
│   │   │   ├── ArticleDetail.vue  # 文章详情
│   │   │   └── Category.vue       # 分类页面
│   │   ├── admin/          # 后台管理页面
│   │   │   ├── Dashboard.vue      # 仪表盘
│   │   │   ├── ArticleList.vue    # 文章列表
│   │   │   ├── ArticleEdit.vue    # 文章编辑
│   │   │   ├── CategoryManage.vue # 分类管理
│   │   │   ├── ArticleReview.vue  # 文章审核
│   │   │   └── Statistics.vue     # 统计分析
│   │   ├── auth/           # 认证页面
│   │   │   ├── Login.vue   # 登录
│   │   │   └── Register.vue # 注册
│   │   └── Layout.vue      # 布局组件
│   ├── router/             # 路由配置
│   │   └── index.js
│   ├── store/              # 状态管理
│   │   ├── index.js
│   │   └── modules/
│   │       ├── user.js
│   │       └── article.js
│   ├── api/                # API接口
│   │   ├── auth.js
│   │   ├── article.js
│   │   ├── category.js
│   │   └── comment.js
│   ├── utils/              # 工具函数
│   │   ├── request.js      # axios封装
│   │   └── auth.js         # 认证工具
│   ├── App.vue             # 根组件
│   └── main.js             # 入口文件
├── index.html              # HTML模板
├── vite.config.js          # Vite配置
└── package.json            # 依赖配置
```

## 技术栈

- Vue 3
- Vue Router 4
- Pinia
- Element Plus
- Axios
- Vite

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

访问：http://localhost:3000

### 3. 构建生产版本

```bash
npm run build
```

## 功能模块

### 前台功能
- 首页文章列表（按分类展示）
- 文章详情页（内容、评论、点击量）
- 发表评论
- 分类浏览

### 后台管理功能

#### 用户功能
- 登录/注册
- 发布文章
- 编辑/删除自己的文章
- 查看文章统计（点击量、评论数）

#### 管理员功能
- 文章审核
- 分类管理（增删改查）
- 查看所有文章统计
- 删除评论

## 默认账号

- 管理员：admin / admin123
