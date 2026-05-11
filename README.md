# 个人博客系统

一个功能完整的个人博客系统，采用 **Java Spring Boot** 后端 + **Vue 3** 前端架构。

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2
- MyBatis-Plus
- MySQL 8
- Redis
- JWT 认证
- 阿里云 OSS

### 前端
- Vue 3 + TypeScript
- Vite
- Vue Router 4
- Pinia
- Element Plus
- Tailwind CSS

## 功能特性

- ✅ 用户注册/登录 (JWT认证)
- ✅ 文章发布/编辑/删除
- ✅ 分类管理
- ✅ 标签系统
- ✅ 评论功能
- ✅ 图片上传 (阿里云OSS)
- ✅ 全文搜索
- ✅ 访问统计
- ✅ 暗色/亮色主题
- ✅ 响应式设计
- ✅ 管理后台

## 项目结构

```
blog/
├── blog-backend/           # 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/com/blog/
│   │       │   ├── controller/   # 控制器
│   │       │   ├── service/      # 服务层
│   │       │   ├── mapper/        # 数据访问
│   │       │   ├── entity/       # 实体类
│   │       │   ├── dto/          # 数据传输对象
│   │       │   ├── vo/           # 视图对象
│   │       │   ├── config/       # 配置类
│   │       │   └── common/       # 公共类
│   │       └── resources/
│   │           ├── application.yml
│   │           └── sql/init.sql  # 数据库脚本
│   └── pom.xml
│
├── blog-frontend/          # 前端项目
│   ├── src/
│   │   ├── api/            # API接口
│   │   ├── components/     # 组件
│   │   ├── views/         # 页面
│   │   ├── router/        # 路由
│   │   ├── stores/        # 状态管理
│   │   └── styles/        # 样式
│   ├── package.json
│   └── vite.config.ts
│
├── .trae/documents/       # 项目文档
│   ├── prd.md            # 产品需求文档
│   └── architecture.md   # 技术架构文档
│
├── Dockerfile            # Dockerfile
├── docker-compose.yml  # Docker Compose
├── README.md          # 项目说明
├── DEPLOY.md        # 部署指南
└── ROADMAP.md       # 开发计划
```

## 快速开始

### 方式一：Docker Compose (推荐)

#### 一键启动

```bash
git clone <your-repo-url>
cd <your-project>
docker-compose up -d
```

访问地址：
- 应用主页: http://localhost:8080
- 管理后台: http://localhost:8080/admin

默认管理员账号：
- 用户名: admin
- 密码: admin123

### 方式二：本地开发

#### 1. 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8+
- Redis 6+
- Maven 3.8+

#### 2. 数据库初始化

```bash
mysql -u root -p < blog-backend/src/main/resources/sql/init.sql
```

#### 3. 配置后端

编辑 `blog-backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blog
    username: root
    password: your_password

  data:
    redis:
      host: localhost
      port: 6379

aliyun:
  oss:
    endpoint: oss-cn-hangzhou.aliyuncs.com
    access-key-id: your_access_key_id
    access-key-secret: your_access_key_secret
    bucket-name: your_bucket_name
```

#### 4. 启动后端

```bash
cd blog-backend
mvn spring-boot:run
```

#### 5. 启动前端

```bash
cd blog-frontend
npm install
npm run dev
```

#### 6. 访问系统

- 前端地址: http://localhost:5173
- 后端API: http://localhost:8080/api
- 管理后台: http://localhost:5173/admin

### 默认账号

- 用户名: admin
- 密码: admin123

## API 接口

### 认证接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/logout | 退出登录 |
| GET | /api/auth/userinfo | 获取用户信息 |

### 文章接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/articles | 文章列表 |
| GET | /api/articles/{id} | 文章详情 |
| POST | /api/articles | 创建文章 |
| PUT | /api/articles/{id} | 更新文章 |
| DELETE | /api/articles/{id} | 删除文章 |

### 分类接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/categories | 分类列表 |
| POST | /api/categories | 创建分类 |
| PUT | /api/categories/{id} | 更新分类 |
| DELETE | /api/categories/{id} | 删除分类 |

### 标签接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/tags | 标签列表 |
| POST | /api/tags | 创建标签 |
| PUT | /api/tags/{id} | 更新标签 |
| DELETE | /api/tags/{id} | 删除标签 |

### 评论接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/comments/article/{id} | 文章评论 |
| POST | /api/comments | 发表评论 |
| DELETE | /api/comments/{id} | 删除评论 |

## 部署

详细部署指南请参考 [DEPLOY.md](./DEPLOY.md)

### 前端部署

```bash
cd blog-frontend
npm run build
```

将 `dist` 目录部署到 Nginx 或 Vercel。

### 后端部署

```bash
cd blog-backend
mvn clean package -DskipTests
java -jar target/blog-backend-1.0.0.jar
```

## 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

## License

MIT

## 支持

如有问题，请提交 Issue。
