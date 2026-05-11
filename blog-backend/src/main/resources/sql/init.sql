-- 创建数据库
CREATE DATABASE IF NOT EXISTS blog DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE blog;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `email` VARCHAR(100) NOT NULL UNIQUE COMMENT '邮箱',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `bio` TEXT DEFAULT NULL COMMENT '个人简介',
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：ADMIN/USER',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1正常',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    INDEX `idx_username` (`username`),
    INDEX `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 分类表
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称',
    `slug` VARCHAR(50) NOT NULL UNIQUE COMMENT '分类别名',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
    `sort` INT NOT NULL DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表';

-- 标签表
CREATE TABLE IF NOT EXISTS `tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '标签ID',
    `name` VARCHAR(50) NOT NULL UNIQUE COMMENT '标签名称',
    `slug` VARCHAR(50) NOT NULL UNIQUE COMMENT '标签别名',
    `color` VARCHAR(20) DEFAULT NULL COMMENT '标签颜色',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标签表';

-- 文章表
CREATE TABLE IF NOT EXISTS `article` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '文章ID',
    `title` VARCHAR(200) NOT NULL COMMENT '文章标题',
    `content` LONGTEXT NOT NULL COMMENT '文章内容',
    `summary` VARCHAR(500) DEFAULT NULL COMMENT '文章摘要',
    `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图片',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `user_id` BIGINT NOT NULL COMMENT '作者ID',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览量',
    `is_top` TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶：0否 1是',
    `is_recommend` TINYINT NOT NULL DEFAULT 0 COMMENT '是否推荐：0否 1是',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0草稿 1已发布',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '软删除标记',
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_is_top` (`is_top`),
    INDEX `idx_is_recommend` (`is_recommend`),
    INDEX `idx_create_time` (`create_time`),
    FULLTEXT INDEX `ft_title_content` (`title`, `summary`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章表';

-- 文章标签关联表
CREATE TABLE IF NOT EXISTS `article_tag` (
    `article_id` BIGINT NOT NULL COMMENT '文章ID',
    `tag_id` BIGINT NOT NULL COMMENT '标签ID',
    PRIMARY KEY (`article_id`, `tag_id`),
    INDEX `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文章标签关联表';

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '评论ID',
    `article_id` BIGINT NOT NULL COMMENT '文章ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0待审核 1已审核',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_article_id` (`article_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- 插入默认管理员账号 (密码: admin123)
INSERT INTO `user` (`username`, `password`, `email`, `nickname`, `role`, `status`)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@example.com', '管理员', 'ADMIN', 1);

-- 插入示例分类
INSERT INTO `category` (`name`, `slug`, `description`, `sort`) VALUES
('技术', 'tech', '技术相关文章', 1),
('生活', 'life', '生活感悟', 2),
('随笔', 'essay', '随笔杂谈', 3);

-- 插入示例标签
INSERT INTO `tag` (`name`, `slug`, `color`) VALUES
('Java', 'java', '#f60'),
('Spring Boot', 'spring-boot', '#6db33f'),
('Vue', 'vue', '#42b983'),
('Redis', 'redis', '#dc382d'),
('MySQL', 'mysql', '#00758f'),
('Docker', 'docker', '#2496ed'),
('微服务', 'microservice', '#FF6B6B'),
('DevOps', 'devops', '#00ADD8');

-- 插入示例文章
INSERT INTO `article` (`title`, `content`, `summary`, `cover_image`, `category_id`, `user_id`, `view_count`, `is_top`, `is_recommend`, `status`)
VALUES
('欢迎来到我的博客', '这是我的第一篇博客文章。欢迎大家来访！这是一个用Java和Vue构建的现代化博客系统。\n\n## 系统特性\n\n- 使用Spring Boot 3.x后端框架\n- 前端采用Vue 3 + TypeScript\n- Redis缓存加速\n- 阿里云OSS对象存储\n\n如果你对博客系统感兴趣，欢迎联系我！', '欢迎来到我的博客，这是一个用Java和Vue构建的现代化博客系统。', NULL, 1, 1, 100, 1, 1, 1),
('Spring Boot 3.0 新特性详解', 'Spring Boot 3.0 引入了许多令人兴奋的新特性，本文将详细介绍。\n\n## 主要新特性\n\n1. **Jakarta EE 9+**\n   完全迁移到Jakarta EE 9+，使用jakarta命名空间替代javax。\n\n2. **GraalVM原生镜像**\n   支持GraalVM原生镜像，启动时间大幅缩短，内存占用更低。\n\n3. **Observability**\n   内置对Micrometer的可观测性支持。', 'Spring Boot 3.0引入了Jakarta EE 9+、GraalVM原生镜像等新特性。', NULL, 1, 1, 50, 0, 1, 1),
('Vue 3 组合式API最佳实践', 'Vue 3的组合式API是近年来最大的更新。本文分享一些最佳实践。\n\n## 为什么选择组合式API\n\n- 更好的逻辑复用\n- 更灵活的代码组织\n- 更好的TypeScript支持\n\n## 核心概念\n\n1. `setup` 函数\n2. `ref` 和 `reactive`\n3. `computed` 计算属性\n4. `watch` 监听器', 'Vue 3组合式API提供了更好的逻辑复用和代码组织方式。', NULL, 1, 1, 30, 0, 0, 1);

-- 为文章添加标签
INSERT INTO `article_tag` (`article_id`, `tag_id`) VALUES
(1, 1), (1, 3),
(2, 1), (2, 2), (2, 7),
(3, 3), (3, 8);
