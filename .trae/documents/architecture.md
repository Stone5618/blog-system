# 个人博客系统 - 技术架构文档

## 1. 技术栈总览

| 层级 | 技术选型 | 说明 |
|------|----------|------|
| **前端** | Vue 3 + TypeScript | 现代化前端框架 |
| **UI框架** | Element Plus | Vue 3 组件库 |
| **状态管理** | Pinia | Vue 3 官方推荐 |
| **路由** | Vue Router 4 | 前端路由 |
| **构建工具** | Vite | 快速构建 |
| **后端** | Spring Boot 3.x | Java 后端框架 |
| **数据库** | MySQL 8.x | 关系型数据库 |
| **缓存** | Redis | 数据缓存 |
| **ORM** | MyBatis-Plus | 数据库访问 |
| **存储** | 阿里云 OSS | 对象存储 |
| **安全** | JWT | 身份认证 |

## 2. 系统架构图

```
┌─────────────────────────────────────────────────────────┐
│                      前端 (Vue 3)                        │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────────┐ │
│  │  页面   │  │  组件   │  │  状态   │  │   路由      │ │
│  └────┬────┘  └────┬────┘  └────┬────┘  └──────┬──────┘ │
└───────┼────────────┼────────────┼───────────────┼────────┘
        │            │            │               │
        └────────────┴────────────┴───────────────┘
                              │
                    HTTP/HTTPS API
                              │
┌─────────────────────────────┴───────────────────────────┐
│                     后端 (Spring Boot)                  │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────┐ │
│  │  Controller │  │   Service   │  │    Repository   │ │
│  └──────┬──────┘  └──────┬──────┘  └────────┬────────┘ │
└─────────┼─────────────────┼─────────────────┼──────────┘
          │                 │                 │
    ┌─────┴─────┐     ┌─────┴─────┐     ┌─────┴─────┐
    │   阿里云   │     │   Redis   │     │   MySQL   │
    │    OSS    │     │   缓存     │     │   数据库   │
    └───────────┘     └───────────┘     └───────────┘
```

## 3. 项目结构

### 3.1 后端结构 (blog-backend)
```
blog-backend/
├── src/main/java/com/blog/
│   ├── BlogApplication.java          # 启动类
│   ├── config/                       # 配置类
│   │   ├── CorsConfig.java          # 跨域配置
│   │   ├── RedisConfig.java         # Redis配置
│   │   └── SecurityConfig.java      # 安全配置
│   ├── controller/                   # 控制器
│   │   ├── UserController.java      # 用户接口
│   │   ├── ArticleController.java    # 文章接口
│   │   ├── CategoryController.java  # 分类接口
│   │   ├── TagController.java       # 标签接口
│   │   ├── CommentController.java   # 评论接口
│   │   └── FileController.java       # 文件接口
│   ├── service/                      # 服务层
│   │   └── impl/
│   ├── mapper/                       # 数据访问层
│   ├── entity/                      # 实体类
│   ├── dto/                          # 数据传输对象
│   ├── common/                       # 公共类
│   │   ├── Result.java              # 统一返回
│   │   └── Constants.java           # 常量
│   └── util/                         # 工具类
├── src/main/resources/
│   ├── application.yml              # 主配置
│   └── mapper/                      # MyBatis映射
└── pom.xml
```

### 3.2 前端结构 (blog-frontend)
```
blog-frontend/
├── src/
│   ├── api/                         # API接口
│   ├── components/                  # 公共组件
│   ├── views/                       # 页面
│   │   ├── home/                   # 首页
│   │   ├── article/                # 文章页
│   │   ├── category/               # 分类页
│   │   ├── tag/                    # 标签页
│   │   ├── about/                  # 关于页
│   │   └── admin/                  # 管理后台
│   ├── router/                     # 路由配置
│   ├── store/                      # 状态管理
│   ├── utils/                      # 工具函数
│   ├── styles/                     # 样式文件
│   ├── App.vue
│   └── main.ts
├── public/
├── index.html
└── package.json
```

## 4. 数据库设计

### 4.1 用户表 (user)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名 |
| password | VARCHAR(100) | 密码 |
| email | VARCHAR(100) | 邮箱 |
| avatar | VARCHAR(255) | 头像 |
| nickname | VARCHAR(50) | 昵称 |
| bio | TEXT | 个人简介 |
| role | VARCHAR(20) | 角色 |
| status | TINYINT | 状态 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### 4.2 文章表 (article)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| title | VARCHAR(200) | 标题 |
| content | LONGTEXT | 内容 |
| summary | VARCHAR(500) | 摘要 |
| cover_image | VARCHAR(255) | 封面图 |
| category_id | BIGINT | 分类ID |
| user_id | BIGINT | 作者ID |
| view_count | INT | 浏览量 |
| is_top | TINYINT | 是否置顶 |
| is_recommend | TINYINT | 是否推荐 |
| status | TINYINT | 状态 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### 4.3 分类表 (category)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(50) | 名称 |
| slug | VARCHAR(50) | 别名 |
| description | VARCHAR(200) | 描述 |
| sort | INT | 排序 |
| create_time | DATETIME | 创建时间 |

### 4.4 标签表 (tag)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| name | VARCHAR(50) | 名称 |
| slug | VARCHAR(50) | 别名 |
| color | VARCHAR(20) | 颜色 |
| create_time | DATETIME | 创建时间 |

### 4.5 文章标签关联表 (article_tag)
| 字段 | 类型 | 说明 |
|------|------|------|
| article_id | BIGINT | 文章ID |
| tag_id | BIGINT | 标签ID |

### 4.6 评论表 (comment)
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| article_id | BIGINT | 文章ID |
| user_id | BIGINT | 评论用户 |
| parent_id | BIGINT | 父评论 |
| content | TEXT | 内容 |
| status | TINYINT | 状态 |
| create_time | DATETIME | 创建时间 |

## 5. API 接口设计

### 5.1 认证接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/logout | 退出登录 |
| GET | /api/auth/userinfo | 获取用户信息 |

### 5.2 文章接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/articles | 文章列表 |
| GET | /api/articles/{id} | 文章详情 |
| POST | /api/articles | 创建文章 |
| PUT | /api/articles/{id} | 更新文章 |
| DELETE | /api/articles/{id} | 删除文章 |
| GET | /api/articles/search | 搜索文章 |

### 5.3 分类接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/categories | 分类列表 |
| POST | /api/categories | 创建分类 |
| PUT | /api/categories/{id} | 更新分类 |
| DELETE | /api/categories/{id} | 删除分类 |

### 5.4 标签接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/tags | 标签列表 |
| POST | /api/tags | 创建标签 |
| PUT | /api/tags/{id} | 更新标签 |
| DELETE | /api/tags/{id} | 删除标签 |

### 5.5 评论接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/comments/article/{id} | 文章评论 |
| POST | /api/comments | 发表评论 |
| DELETE | /api/comments/{id} | 删除评论 |

### 5.6 文件接口
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/upload | 上传文件 |
| DELETE | /api/files/{key} | 删除文件 |

## 6. Redis 缓存设计

| 缓存Key | 过期时间 | 说明 |
|---------|----------|------|
| article:list:{page} | 10分钟 | 文章列表 |
| article:{id} | 30分钟 | 文章详情 |
| category:all | 1小时 | 全部分类 |
| tag:all | 1小时 | 全部标签 |
| article:view:{id} | - | 文章浏览量 |

## 7. 部署架构

```
                    ┌─────────────┐
                    │   Nginx     │
                    │  (反向代理)  │
                    └──────┬──────┘
                           │
              ┌────────────┼────────────┐
              │            │            │
        ┌─────┴─────┐ ┌────┴────┐ ┌─────┴─────┐
        │   前端静态  │ │  后端API  │ │   MySQL   │
        │   资源      │ │  服务      │ │  数据库   │
        └───────────┘ └─────────┘ └───────────┘
              │            │
              │      ┌─────┴─────┐
              │      │   Redis   │
              │      │   缓存     │
              │      └───────────┘
              │
        ┌─────┴─────┐
        │   阿里云   │
        │    OSS    │
        └───────────┘
```

## 8. 环境变量配置

### 后端 (application.yml)
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blog
    username: root
    password: your_password

  redis:
    host: localhost
    port: 6379
    password: your_redis_password

  aliyun:
    oss:
      endpoint: oss-cn-hangzhou.aliyuncs.com
      access-key-id: your_access_key
      access-key-secret: your_access_secret
      bucket-name: your_bucket_name

jwt:
  secret: your_jwt_secret
  expiration: 86400000
```

### 前端 (.env)
```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_APP_TITLE=我的博客
```
