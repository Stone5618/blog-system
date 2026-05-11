# 个人博客系统 - 部署指南

## 快速启动

### 使用 Docker Compose 一键部署

```bash
git clone <your-repo-url>
cd <your-project>
docker-compose up -d
```

访问地址：
- 前端应用：http://localhost:8080
- 后端 API：http://localhost:8080/api
- 管理后台：http://localhost:8080/admin

默认管理员账号：
- 用户名：admin
- 密码：admin123

### 开发环境部署

#### 前置要求

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.8+

#### 1. 初始化数据库

```bash
mysql -u root -p < blog-backend/src/main/resources/sql/init.sql
```

#### 2. 启动后端

```bash
cd blog-backend
mvn spring-boot:run
```

#### 3. 启动前端

```bash
cd blog-frontend
npm install
npm run dev
```

## 配置说明

### 后端配置

编辑 `blog-backend/src/main/resources/application.yml` 文件：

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
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    bucket-name: your-bucket-name
```

### 前端配置

编辑 `blog-frontend/src/.env` 文件：

```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_APP_TITLE=我的博客
```

## 生产环境部署

### 1. 构建前端

```bash
cd blog-frontend
npm run build
```

### 2. 构建后端

```bash
cd blog-backend
mvn clean package -DskipTests
```

### 3. 部署配置

推荐使用 Nginx 作为反向代理：

```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        root /path/to/dist;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

### 4. 使用 systemd 管理后端服务

```ini
[Unit]
Description=Blog Backend Service
After=network.target

[Service]
User=www-data
WorkingDirectory=/path/to/backend
ExecStart=/usr/bin/java -jar app.jar
Restart=always

[Install]
WantedBy=multi-user.target
```

## CI/CD 配置示例

### GitHub Actions

```yaml
name: Build and Deploy

on: [push]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      
      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
          
      - name: Build Backend
        run: cd blog-backend && mvn clean package -DskipTests
        
      - name: Set up Node.js
        uses: actions/setup-node@v4
        with:
          node-version: '20'
          
      - name: Build Frontend
        run: cd blog-frontend && npm install && npm run build
```

## 安全加固建议

1. 修改默认密码
2. 启用 HTTPS
3. 配置防火墙规则
4. 定期备份数据库
5. 配置日志监控
6. 使用环境变量管理敏感配置

## 常见问题

### 端口被占用

```bash
# Linux/Mac
lsof -i:8080

# Windows
netstat -ano | findstr :8080
```

### 数据库连接失败

检查 MySQL 是否运行：

```bash
systemctl status mysql
mysql -u root -p
```

### Redis 连接失败

检查 Redis 是否运行：

```bash
redis-cli ping
systemctl status redis
```
