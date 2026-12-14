/*
 Navicat Premium Data Transfer

 Source Server         : localhost3306
 Source Server Type    : MySQL
 Source Server Version : 80100 (8.1.0)
 Source Host           : localhost:3306
 Source Schema         : personal_blog

 Target Server Type    : MySQL
 Target Server Version : 80100 (8.1.0)
 File Encoding         : 65001

 Date: 31/12/2025 10:47:31
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for article
-- ----------------------------
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文章ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文章标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文章内容',
  `summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '文章摘要',
  `author_id` bigint NOT NULL COMMENT '作者ID',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `view_count` int NOT NULL DEFAULT 0 COMMENT '点击量',
  `review_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'PENDING' COMMENT '审核状态：PENDING-待审核，APPROVED-已审核，REJECTED-已拒绝',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间（审核通过时间）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `img_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图片路径',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_author_id`(`author_id` ASC) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_review_status`(`review_status` ASC) USING BTREE,
  INDEX `idx_publish_time`(`publish_time` ASC) USING BTREE,
  INDEX `idx_view_count`(`view_count` ASC) USING BTREE,
  CONSTRAINT `fk_article_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_article_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文章表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of article
-- ----------------------------
INSERT INTO `article` VALUES (1, 'Spring Boot 入门教程', '# Spring Boot 入门教程\r\n\r\n## 什么是 Spring Boot\r\n\r\nSpring Boot 是一个基于 Spring 框架的快速开发框架，它简化了 Spring 应用的初始搭建以及开发过程。\r\n\r\n## 核心特性\r\n\r\n1. **自动配置**：根据项目依赖自动配置 Spring 应用\r\n2. **起步依赖**：简化 Maven/Gradle 配置\r\n3. **内嵌服务器**：无需部署 WAR 文件\r\n4. **生产就绪**：提供监控、健康检查等功能\r\n\r\n## 快速开始\r\n\r\n```java\r\n@SpringBootApplication\r\npublic class Application {\r\n    public static void main(String[] args) {\r\n        SpringApplication.run(Application.class, args);\r\n    }\r\n}\r\n```\r\n\r\n这就是一个最简单的 Spring Boot 应用！', '本文介绍 Spring Boot 的基本概念和快速入门方法，适合初学者阅读。', 1, 1, 5, 'APPROVED', '2025-12-14 21:15:31', '2025-12-14 21:15:31', '2025-12-26 10:44:46', '\r\nhttps://framework-01.oss-cn-chengdu.aliyuncs.com/backend_img/springboot.jpg');
INSERT INTO `article` VALUES (2, 'MySQL 索引优化实战', '# MySQL 索引优化实战\r\n\r\n## 索引的重要性\r\n\r\n索引是数据库性能优化的关键，合理使用索引可以大幅提升查询效率。\r\n\r\n## 索引类型\r\n\r\n1. **主键索引**：PRIMARY KEY\r\n2. **唯一索引**：UNIQUE KEY\r\n3. **普通索引**：KEY/INDEX\r\n4. **全文索引**：FULLTEXT\r\n\r\n## 优化建议\r\n\r\n- 为经常查询的字段添加索引\r\n- 避免在索引列上使用函数\r\n- 使用覆盖索引减少回表\r\n- 定期分析和优化索引\r\n\r\n## 实战案例\r\n\r\n```sql\r\n-- 创建联合索引\r\nCREATE INDEX idx_user_status_time ON user(status, create_time);\r\n\r\n-- 查看索引使用情况\r\nEXPLAIN SELECT * FROM user WHERE status = 1 ORDER BY create_time;\r\n```', '深入讲解 MySQL 索引的类型、原理和优化技巧，包含实战案例。', 2, 1, 1, 'APPROVED', '2025-12-14 21:15:31', '2025-12-14 21:15:31', '2025-12-19 11:02:47', '\r\nhttps://framework-01.oss-cn-chengdu.aliyuncs.com/backend_img/%E5%90%8E%E7%AB%AF%E5%9B%BE%E7%89%87/mysql.jpg');
INSERT INTO `article` VALUES (3, 'Vue 3 Composition API 详解', '# Vue 3 Composition API 详解\r\n\r\n## 为什么需要 Composition API\r\n\r\nVue 3 引入的 Composition API 解决了 Options API 在大型项目中的一些问题。\r\n\r\n## 核心概念\r\n\r\n### 1. setup 函数\r\n\r\n```javascript\r\nexport default {\r\n  setup() {\r\n    const count = ref(0)\r\n    const increment = () => count.value++\r\n    \r\n    return { count, increment }\r\n  }\r\n}\r\n```\r\n\r\n### 2. 响应式 API\r\n\r\n- `ref()` - 创建响应式引用\r\n- `reactive()` - 创建响应式对象\r\n- `computed()` - 计算属性\r\n- `watch()` - 侦听器\r\n\r\n### 3. 生命周期钩子\r\n\r\n- `onMounted()`\r\n- `onUpdated()`\r\n- `onUnmounted()`\r\n\r\n## 最佳实践\r\n\r\n使用 Composition API 可以更好地组织代码逻辑，提高代码复用性。', '详细介绍 Vue 3 Composition API 的使用方法和最佳实践。', 1, 1, 2, 'APPROVED', '2025-12-14 21:15:31', '2025-12-14 21:15:31', '2025-12-26 10:44:46', '\r\nhttps://framework-01.oss-cn-chengdu.aliyuncs.com/backend_img/%E5%90%8E%E7%AB%AF%E5%9B%BE%E7%89%87/vue3.png');
INSERT INTO `article` VALUES (4, '我的 2024 年度总结', '# 我的 2024 年度总结\r\n\r\n## 技术成长\r\n\r\n今年学习了很多新技术，包括：\r\n- Spring Boot 微服务架构\r\n- Vue 3 前端开发\r\n- Docker 容器化部署\r\n- Redis 缓存优化\r\n\r\n## 工作收获\r\n\r\n参与了多个项目的开发，积累了丰富的实战经验。\r\n\r\n## 生活感悟\r\n\r\n技术固然重要，但也要注意工作与生活的平衡。\r\n\r\n## 2025 展望\r\n\r\n- 深入学习云原生技术\r\n- 提升系统架构能力\r\n- 保持学习热情', '回顾 2024 年的技术成长和生活感悟，展望 2025 年的目标。', 2, 2, 1, 'APPROVED', '2025-12-14 21:15:31', '2025-12-14 21:15:31', '2025-12-26 10:44:46', NULL);
INSERT INTO `article` VALUES (5, 'Java 并发编程笔记', '# Java 并发编程笔记\r\n\r\n## 线程基础\r\n\r\n### 创建线程的方式\r\n\r\n1. 继承 Thread 类\r\n2. 实现 Runnable 接口\r\n3. 实现 Callable 接口\r\n4. 使用线程池\r\n\r\n## 线程安全\r\n\r\n### synchronized 关键字\r\n\r\n```java\r\npublic synchronized void increment() {\r\n    count++;\r\n}\r\n```\r\n\r\n### Lock 接口\r\n\r\n```java\r\nprivate final Lock lock = new ReentrantLock();\r\n\r\npublic void increment() {\r\n    lock.lock();\r\n    try {\r\n        count++;\r\n    } finally {\r\n        lock.unlock();\r\n    }\r\n}\r\n```\r\n\r\n## 线程池\r\n\r\n使用 ExecutorService 管理线程：\r\n\r\n```java\r\nExecutorService executor = Executors.newFixedThreadPool(10);\r\nexecutor.submit(() -> {\r\n    // 任务代码\r\n});\r\n```\r\n\r\n## 常见问题\r\n\r\n- 死锁\r\n- 活锁\r\n- 饥饿\r\n\r\n学习并发编程需要大量实践！', 'Java 并发编程的学习笔记，包含线程基础、线程安全和线程池等内容。', 3, 3, 145, 'APPROVED', '2025-12-14 21:15:31', '2025-12-14 21:15:31', '2025-12-19 11:02:31', '\r\nhttps://framework-01.oss-cn-chengdu.aliyuncs.com/backend_img/%E5%90%8E%E7%AB%AF%E5%9B%BE%E7%89%87/juc.jpg');
INSERT INTO `article` VALUES (6, 'Docker 容器化部署指南', '# Docker 容器化部署指南\r\n\r\n## Docker 简介\r\n\r\nDocker 是一个开源的容器化平台，可以将应用及其依赖打包成容器。\r\n\r\n## 核心概念\r\n\r\n- **镜像（Image）**：应用的只读模板\r\n- **容器（Container）**：镜像的运行实例\r\n- **仓库（Registry）**：存储镜像的地方\r\n\r\n## Dockerfile 示例\r\n\r\n```dockerfile\r\nFROM openjdk:11-jre-slim\r\nWORKDIR /app\r\nCOPY target/app.jar app.jar\r\nEXPOSE 8080\r\nENTRYPOINT [\"java\", \"-jar\", \"app.jar\"]\r\n```\r\n\r\n## 常用命令\r\n\r\n```bash\r\n# 构建镜像\r\ndocker build -t myapp:1.0 .\r\n\r\n# 运行容器\r\ndocker run -d -p 8080:8080 myapp:1.0\r\n\r\n# 查看容器\r\ndocker ps\r\n\r\n# 停止容器\r\ndocker stop <container_id>\r\n```\r\n\r\n## Docker Compose\r\n\r\n使用 docker-compose.yml 管理多容器应用。', '介绍 Docker 的基本概念和使用方法，包含实用的部署示例。', 1, 1, 198, 'APPROVED', '2025-12-14 21:15:31', '2025-12-14 21:15:31', '2025-12-19 11:02:14', '\r\nhttps://framework-01.oss-cn-chengdu.aliyuncs.com/backend_img/%E5%90%8E%E7%AB%AF%E5%9B%BE%E7%89%87/docker.jpg');
INSERT INTO `article` VALUES (7, 'Redis 缓存设计模式', '# Redis 缓存设计模式\r\n\r\n## 缓存穿透\r\n\r\n查询不存在的数据，导致每次都查询数据库。\r\n\r\n**解决方案：**\r\n- 布隆过滤器\r\n- 缓存空对象\r\n\r\n## 缓存击穿\r\n\r\n热点数据过期，大量请求直接打到数据库。\r\n\r\n**解决方案：**\r\n- 设置热点数据永不过期\r\n- 使用互斥锁\r\n\r\n## 缓存雪崩\r\n\r\n大量缓存同时过期。\r\n\r\n**解决方案：**\r\n- 设置随机过期时间\r\n- 使用多级缓存\r\n\r\n## 实战建议\r\n\r\n合理设计缓存策略，提升系统性能。', '详细介绍 Redis 缓存的常见问题和解决方案。', 2, 1, 1, 'APPROVED', '2025-12-14 23:31:55', '2025-12-14 21:15:31', '2025-12-26 10:44:46', '\r\nhttps://framework-01.oss-cn-chengdu.aliyuncs.com/backend_img/%E5%90%8E%E7%AB%AF%E5%9B%BE%E7%89%87/redis.jpg');
INSERT INTO `article` VALUES (9, '微服务架构设计', '# 微服务架构设计\r\n\r\n## 什么是微服务\r\n\r\n微服务是一种架构风格，将应用拆分成多个小型服务。\r\n\r\n## 核心组件\r\n\r\n- 服务注册与发现\r\n- 配置中心\r\n- API 网关\r\n- 负载均衡\r\n- 熔断降级\r\n\r\n## 技术选型\r\n\r\n- Spring Cloud\r\n- Dubbo\r\n- Kubernetes\r\n\r\n## 挑战\r\n\r\n- 服务拆分粒度\r\n- 分布式事务\r\n- 服务治理\r\n\r\n微服务架构需要团队有较强的技术能力。', '介绍微服务架构的设计原则和实践经验。', 4, 1, 5, 'APPROVED', '2025-12-19 11:14:35', '2025-12-14 21:15:31', '2025-12-26 10:44:46', '\r\nhttps://framework-01.oss-cn-chengdu.aliyuncs.com/backend_img/%E5%90%8E%E7%AB%AF%E5%9B%BE%E7%89%87/springcloud.jpg');
INSERT INTO `article` VALUES (10, '我的第er篇博客文章', '欢迎来到我的博客希望大家喜欢！', '这是我的第er篇博客文章，介绍一些技术内容。', 3, 1, 9, 'APPROVED', '2025-12-16 00:11:17', '2025-12-14 22:25:18', '2025-12-26 10:44:46', NULL);
INSERT INTO `article` VALUES (11, '这是管理员文章文章', '这是一篇管理员文章用于测试', '这是一篇管理员文章用于测试', 1, 6, 3, 'APPROVED', '2025-12-16 00:16:05', '2025-12-16 00:13:32', '2025-12-26 10:44:46', 'https://framework-01.oss-cn-chengdu.aliyuncs.com/blog/images/2b88cc6d-1530-40f8-9965-bcc34dd74382.jpg');
INSERT INTO `article` VALUES (12, '测试标题', '测试', '', 6, 3, 0, 'APPROVED', '2025-12-26 10:37:24', '2025-12-26 10:37:03', '2025-12-26 10:37:03', 'https://framework-01.oss-cn-chengdu.aliyuncs.com/blog/images/7533aef3-3e21-4434-9138-3fa408efce61.png');
INSERT INTO `article` VALUES (13, '测试2', '测试2', '测试', 3, 1, 1, 'APPROVED', '2025-12-26 10:40:49', '2025-12-26 10:40:07', '2025-12-26 10:44:46', 'https://framework-01.oss-cn-chengdu.aliyuncs.com/blog/images/ef33d67b-726f-4f99-8d69-ba81d7cb5deb.png');

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '分类描述',
  `sort_order` int NOT NULL DEFAULT 0 COMMENT '排序顺序，数字越小越靠前',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_name`(`name` ASC) USING BTREE,
  INDEX `idx_sort_order`(`sort_order` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文章分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '技术分享', '技术相关的文章', 1, '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `category` VALUES (2, '生活随笔', '生活感悟和随笔', 2, '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `category` VALUES (3, '学习笔记', '学习过程中的笔记', 3, '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `category` VALUES (4, '其他', '其他类型的文章', 99, '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `category` VALUES (6, '老友记', '朋友日常', 0, '2025-12-16 00:09:57', '2025-12-16 00:09:57');

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `article_id` bigint NOT NULL COMMENT '文章ID',
  `user_id` bigint NOT NULL COMMENT '评论者用户ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '评论者IP地址',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_article_id`(`article_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  CONSTRAINT `fk_comment_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment
-- ----------------------------
INSERT INTO `comment` VALUES (1, 1, 1, '写得很好，对初学者很有帮助！', '192.168.1.100', '2025-12-14 21:15:31');
INSERT INTO `comment` VALUES (2, 1, 2, '感谢分享，正在学习 Spring Boot', '192.168.1.101', '2025-12-14 21:15:31');
INSERT INTO `comment` VALUES (3, 1, 3, '代码示例很清晰，收藏了', '192.168.1.102', '2025-12-14 21:15:31');
INSERT INTO `comment` VALUES (4, 2, 3, 'MySQL 索引优化确实很重要', '192.168.1.103', '2025-12-14 21:15:31');
INSERT INTO `comment` VALUES (5, 2, 4, '实战案例很实用，学到了', '192.168.1.104', '2025-12-14 21:15:31');
INSERT INTO `comment` VALUES (6, 3, 2, 'Vue 3 的 Composition API 真的很强大', '192.168.1.105', '2025-12-14 21:15:31');
INSERT INTO `comment` VALUES (7, 3, 4, '期待更多 Vue 3 的教程', '192.168.1.106', '2025-12-14 21:15:31');
INSERT INTO `comment` VALUES (8, 4, 1, '加油！期待你的 2025', '192.168.1.107', '2025-12-14 21:15:31');
INSERT INTO `comment` VALUES (9, 5, 2, '并发编程确实需要多实践', '192.168.1.108', '2025-12-14 21:15:31');
INSERT INTO `comment` VALUES (10, 6, 4, 'Docker 真的很方便', '192.168.1.109', '2025-12-14 21:15:31');
INSERT INTO `comment` VALUES (11, 4, 1, '你好', '127.0.0.1', '2025-12-16 00:12:17');
INSERT INTO `comment` VALUES (12, 3, 3, 'vue3真好', '127.0.0.1', '2025-12-16 00:28:14');
INSERT INTO `comment` VALUES (14, 10, 3, '写的好', '127.0.0.1', '2025-12-25 22:43:01');
INSERT INTO `comment` VALUES (17, 9, 1, '你好', '127.0.0.1', '2025-12-26 09:38:46');

-- ----------------------------
-- Table structure for permission
-- ----------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `permission_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限名称',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限编码',
  `resource_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '资源类型',
  `action` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '权限描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_permission_code`(`permission_code` ASC) USING BTREE,
  INDEX `idx_resource_type`(`resource_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '权限表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of permission
-- ----------------------------
INSERT INTO `permission` VALUES (1, '创建文章', 'article:create', 'article', 'create', '用户可以创建文章', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (2, '查看文章', 'article:read', 'article', 'read', '用户可以查看文章', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (3, '编辑文章', 'article:update', 'article', 'update', '用户可以编辑自己的文章', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (4, '删除文章', 'article:delete', 'article', 'delete', '用户可以删除自己的文章', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (5, '审核文章', 'article:review', 'article', 'review', '管理员可以审核文章', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (6, '查看所有文章', 'article:read:all', 'article', 'read', '管理员可以查看所有文章', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (7, '创建分类', 'category:create', 'category', 'create', '管理员可以创建分类', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (8, '查看分类', 'category:read', 'category', 'read', '所有人可以查看分类', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (9, '编辑分类', 'category:update', 'category', 'update', '管理员可以编辑分类', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (10, '删除分类', 'category:delete', 'category', 'delete', '管理员可以删除分类', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (11, '创建评论', 'comment:create', 'comment', 'create', '所有人可以创建评论', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (12, '查看评论', 'comment:read', 'comment', 'read', '所有人可以查看评论', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (13, '删除评论', 'comment:delete', 'comment', 'delete', '管理员可以删除评论', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (14, '查看统计', 'statistics:read', 'statistics', 'read', '管理员可以查看统计数据', '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `permission` VALUES (15, '查看自己的统计', 'statistics:read:own', 'statistics', 'read', '用户可以查看自己的统计数据', '2025-12-14 21:15:31', '2025-12-14 21:15:31');

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色编码',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '角色描述',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_name`(`role_name` ASC) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`role_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, '管理员', 'ADMIN', '系统管理员，拥有所有权限', 1, '2025-12-14 21:15:31', '2025-12-14 21:15:31');
INSERT INTO `role` VALUES (2, '普通用户', 'USER', '普通用户，可以发布和管理自己的文章', 1, '2025-12-14 21:15:31', '2025-12-14 21:15:31');

-- ----------------------------
-- Table structure for role_permission
-- ----------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `permission_id` bigint NOT NULL COMMENT '权限ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_permission`(`role_id` ASC, `permission_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  INDEX `idx_permission_id`(`permission_id` ASC) USING BTREE,
  CONSTRAINT `fk_role_permission_permission` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_role_permission_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '角色权限关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role_permission
-- ----------------------------
INSERT INTO `role_permission` VALUES (1, 1, 1, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (2, 1, 2, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (3, 1, 3, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (4, 1, 4, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (5, 1, 5, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (6, 1, 6, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (7, 1, 7, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (8, 1, 8, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (9, 1, 9, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (10, 1, 10, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (11, 1, 11, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (12, 1, 12, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (13, 1, 13, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (14, 1, 14, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (15, 1, 15, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (16, 2, 1, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (17, 2, 4, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (18, 2, 2, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (19, 2, 3, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (20, 2, 8, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (21, 2, 11, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (22, 2, 12, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (23, 2, 15, '2025-12-14 21:15:31');
INSERT INTO `role_permission` VALUES (24, 2, 13, '2025-12-25 22:51:11');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '加密后的密码',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '邮箱',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  INDEX `idx_email`(`email` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '$2a$10$Y7wFCrrv8X1EXJrOS5jxFuudCX/SxSi6f5Vig0gIFPpfjYQDff4VS', 'admin@blog.com', '系统管理员', NULL, 1, '2025-12-14 21:15:31', '2025-12-14 21:24:51');
INSERT INTO `user` VALUES (2, 'zhangsan', '$2a$10$Y7wFCrrv8X1EXJrOS5jxFuudCX/SxSi6f5Vig0gIFPpfjYQDff4VS', 'zhangsan@example.com', '张三', NULL, 1, '2025-12-14 21:15:31', '2025-12-14 21:24:48');
INSERT INTO `user` VALUES (3, 'lisi', '$2a$10$Y7wFCrrv8X1EXJrOS5jxFuudCX/SxSi6f5Vig0gIFPpfjYQDff4VS', 'lisi@example.com', '李四', NULL, 1, '2025-12-14 21:15:31', '2025-12-14 21:24:46');
INSERT INTO `user` VALUES (4, 'wangwu', '$2a$10$Y7wFCrrv8X1EXJrOS5jxFuudCX/SxSi6f5Vig0gIFPpfjYQDff4VS', 'wangwu@example.com', '王五', NULL, 1, '2025-12-14 21:15:31', '2025-12-14 21:24:43');
INSERT INTO `user` VALUES (5, 'testuser', '$2a$10$Y7wFCrrv8X1EXJrOS5jxFuudCX/SxSi6f5Vig0gIFPpfjYQDff4VS', 'test@example.com', '测试用户', NULL, 1, '2025-12-14 21:24:27', '2025-12-14 21:24:27');
INSERT INTO `user` VALUES (6, 'demo', '$2a$10$gulwhCSi6.8aVETG5NGEE.wxDSKn.yjYs3c4kEzflqmreJLqajkJW', 'demo@example.com', 'demo', NULL, 1, '2025-12-26 10:35:57', '2025-12-26 10:35:57');

-- ----------------------------
-- Table structure for user_role
-- ----------------------------
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_role`(`user_id` ASC, `role_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_role_id`(`role_id` ASC) USING BTREE,
  CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_role
-- ----------------------------
INSERT INTO `user_role` VALUES (1, 1, 1, '2025-12-14 21:15:31');
INSERT INTO `user_role` VALUES (2, 2, 2, '2025-12-14 21:15:31');
INSERT INTO `user_role` VALUES (3, 3, 2, '2025-12-14 21:15:31');
INSERT INTO `user_role` VALUES (4, 4, 2, '2025-12-14 21:15:31');
INSERT INTO `user_role` VALUES (5, 5, 2, '2025-12-14 21:24:27');
INSERT INTO `user_role` VALUES (6, 6, 2, '2025-12-26 10:35:57');

SET FOREIGN_KEY_CHECKS = 1;
