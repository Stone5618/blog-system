# 个人博客系统 - 生产环境部署指南

## 📋 部署前准备

### 环境要求

| 组件 | 最低版本 | 推荐版本 |
|------|----------|----------|
| CPU | 1 Core | 2+ Cores |
| 内存 | 1 GB | 2+ GB |
| 磁盘 | 10 GB | 20+ GB |
| OS | Ubuntu 20.04 | Ubuntu 22.04 |

### 软件依赖

- **Java**: OpenJDK 17+
- **Maven**: 3.8+
- **Node.js**: 18+
- **MySQL**: 8.0+
- **Redis**: 6.0+
- **Nginx**: 1.18+
- **Git**: 2.0+

## 🚀 部署方式

### 方式一：一键部署（推荐）

```bash
# 克隆项目
git clone <your-repo-url>
cd blog-system

# 运行一键部署脚本
chmod +x deploy/deploy-oneshot.sh
sudo ./deploy/deploy-oneshot.sh
```

脚本会自动完成：
- ✅ 安装所有依赖
- ✅ 配置数据库
- ✅ 部署后端服务
- ✅ 部署前端应用
- ✅ 配置 Nginx
- ✅ 配置防火墙

### 方式二：分步部署

#### 1. 环境准备

```bash
# 更新系统
sudo apt update && sudo apt upgrade -y

# 安装基础依赖
sudo apt install -y curl wget git unzip

# 安装 Java 17
sudo apt install -y openjdk-17-jdk
java -version

# 安装 Maven
sudo apt install -y maven
mvn -version

# 安装 Node.js
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt install -y nodejs
node -v && npm -v

# 安装 MySQL
sudo apt install -y mysql-server
sudo systemctl start mysql
sudo systemctl enable mysql

# 安装 Redis
sudo apt install -y redis-server
sudo systemctl start redis-server
sudo systemctl enable redis-server

# 安装 Nginx
sudo apt install -y nginx
sudo systemctl start nginx
sudo systemctl enable nginx
```

#### 2. 数据库配置

```bash
# 登录 MySQL
sudo mysql

# 创建数据库和用户
CREATE DATABASE blog CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'bloguser'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON blog.* TO 'bloguser'@'localhost';
FLUSH PRIVILEGES;
EXIT;

# 导入初始化数据
mysql -u bloguser -p blog < blog-backend/src/main/resources/sql/init.sql
```

#### 3. 后端部署

```bash
cd blog-backend

# 修改配置文件
cp src/main/resources/application.yml src/main/resources/application-prod.yml
# 编辑 application-prod.yml 配置数据库、Redis 等

# 构建项目
mvn clean package -DskipTests

# 创建部署目录
sudo mkdir -p /opt/blog-backend
sudo cp target/blog-backend-1.0.0.jar /opt/blog-backend/
sudo cp src/main/resources/application-prod.yml /opt/blog-backend/

# 创建 systemd 服务
sudo cp deploy/blog-backend.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable blog-backend
sudo systemctl start blog-backend

# 检查状态
sudo systemctl status blog-backend
```

#### 4. 前端部署

```bash
cd blog-frontend

# 创建生产环境配置
cat > .env.production <<EOF
VITE_API_BASE_URL=http://your-domain.com/api
VITE_APP_TITLE=我的博客
EOF

# 安装依赖并构建
npm install
npm run build

# 部署静态文件
sudo mkdir -p /var/www/blog
sudo cp -r dist/* /var/www/blog/
sudo chown -R www-data:www-data /var/www/blog
```

#### 5. Nginx 配置

```bash
# 复制配置
sudo cp deploy/nginx.conf /etc/nginx/sites-available/blog
sudo ln -sf /etc/nginx/sites-available/blog /etc/nginx/sites-enabled/
sudo rm -f /etc/nginx/sites-enabled/default

# 测试并重载
sudo nginx -t
sudo systemctl reload nginx
```

### 方式三：Docker 部署（推荐生产环境）

```bash
# 安装 Docker
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER

# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f
```

## 🔧 配置说明

### 环境变量配置

复制 `.env.example` 为 `.env` 并配置：

```bash
cp .env.example .env
nano .env
```

主要配置项：

```env
# 数据库
DB_HOST=localhost
DB_PASSWORD=your_secure_password

# Redis
REDIS_HOST=localhost

# JWT (生产环境必须修改!)
JWT_SECRET=your-256-bit-secret-key

# 阿里云 OSS
OSS_ACCESS_KEY_ID=your_access_key
OSS_ACCESS_KEY_SECRET=your_secret_key
```

### 后端配置

编辑 `application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/blog
    username: bloguser
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
```

### 前端配置

编辑 `.env.production`：

```env
VITE_API_BASE_URL=http://your-domain.com/api
```

## 🌐 域名配置

### DNS 设置

在域名服务商添加 DNS 记录：

| 记录类型 | 主机记录 | 记录值 |
|----------|----------|--------|
| A | @ | 服务器 IP |
| A | www | 服务器 IP |

### SSL 证书（Let's Encrypt 免费）

```bash
# 安装 Certbot
sudo apt install -y certbot python3-certbot-nginx

# 获取证书
sudo certbot --nginx -d your-domain.com -d www.your-domain.com

# 自动续期
sudo systemctl enable certbot.timer
```

## 📊 服务管理

### 后端服务

```bash
# 启动
sudo systemctl start blog-backend

# 停止
sudo systemctl stop blog-backend

# 重启
sudo systemctl restart blog-backend

# 查看状态
sudo systemctl status blog-backend

# 查看日志
sudo journalctl -u blog-backend -f
```

### Nginx 服务

```bash
# 重载配置
sudo systemctl reload nginx

# 重启
sudo systemctl restart nginx

# 查看状态
sudo systemctl status nginx

# 查看日志
sudo tail -f /var/log/nginx/blog_access.log
```

## 🔒 安全加固

### 1. 配置防火墙

```bash
sudo ufw allow 22/tcp    # SSH
sudo ufw allow 80/tcp    # HTTP
sudo ufw allow 443/tcp   # HTTPS
sudo ufw enable
```

### 2. 修改默认端口

编辑 `/opt/blog-backend/blog-backend-1.0.0.jar` 启动命令：

```bash
# 修改端口
java -jar blog-backend.jar --server.port=8081
```

### 3. 禁用数据库远程访问

编辑 MySQL 配置 `/etc/mysql/mysql.conf.d/mysqld.cnf`：

```ini
bind-address = 127.0.0.1
```

### 4. 启用自动安全更新

```bash
sudo apt install -y unattended-upgrades
sudo dpkg-reconfigure unattended-upgrades
```

## 📈 性能优化

### 1. JVM 调优

编辑 systemd 服务 `/etc/systemd/system/blog-backend.service`：

```ini
Environment="JAVA_OPTS=-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+HeapDumpOnOutOfMemoryError"
```

### 2. MySQL 优化

```bash
mysql -u root -p

# 优化参数
SET GLOBAL max_connections = 200;
SET GLOBAL innodb_buffer_pool_size = 512M;
SET GLOBAL query_cache_size = 64M;
```

### 3. Redis 持久化

编辑 `/etc/redis/redis.conf`：

```conf
appendonly yes
appendfsync everysec
maxmemory 512mb
maxmemory-policy allkeys-lru
```

## 🛠️ 故障排查

### 后端无法启动

```bash
# 检查端口占用
sudo lsof -i :8080

# 检查日志
sudo journalctl -u blog-backend -n 50

# 检查配置
java -jar blog-backend.jar --spring.config.location=/opt/blog-backend/application-prod.yml
```

### 数据库连接失败

```bash
# 检查 MySQL 状态
sudo systemctl status mysql

# 测试连接
mysql -u bloguser -p -h localhost blog

# 检查用户权限
SHOW GRANTS FOR 'bloguser'@'localhost';
```

### Nginx 502 错误

```bash
# 检查后端是否运行
curl http://localhost:8080/api/health

# 检查 Nginx 日志
sudo tail -f /var/log/nginx/blog_error.log

# 检查代理配置
curl -I http://127.0.0.1:8080
```

### 前端无法访问

```bash
# 检查静态文件权限
ls -la /var/www/blog/

# 检查 Nginx 配置
sudo nginx -t

# 查看 Nginx 日志
sudo tail -f /var/log/nginx/blog_access.log
```

## 📞 监控与维护

### 1. 设置日志轮转

编辑 `/etc/logrotate.d/blog`：

```
/var/log/blog/*.log {
    daily
    missingok
    rotate 14
    compress
    delaycompress
    notifempty
    create 0640 www-data adm
    sharedscripts
    postrotate
        systemctl reload blog-backend > /dev/null 2>&1 || true
    endscript
}
```

### 2. 自动化备份

创建备份脚本 `backup.sh`：

```bash
#!/bin/bash
DATE=$(date +%Y%m%d)

# 数据库备份
mysqldump -u bloguser -p blog | gzip > /backup/blog_db_$DATE.sql.gz

# 备份文件
tar -czf /backup/blog_uploads_$DATE.tar.gz /var/www/blog/uploads

# 保留最近30天
find /backup -name "*.gz" -mtime +30 -delete
```

### 3. 添加定时任务

```bash
crontab -e

# 每天凌晨2点备份
0 2 * * * /opt/blog-system/backup.sh

# 每周日凌晨4点重启服务
0 4 * * 0 systemctl restart blog-backend
```

## ✅ 部署检查清单

- [ ] 服务器环境准备完成
- [ ] 域名 DNS 解析生效
- [ ] SSL 证书配置完成
- [ ] 数据库初始化成功
- [ ] 后端服务正常运行
- [ ] 前端静态文件部署成功
- [ ] Nginx 反向代理配置正确
- [ ] 防火墙规则配置完成
- [ ] 监控和备份已设置
- [ ] 安全加固完成

## 🚀 首次访问

部署完成后，访问：

- **前台**: http://your-domain.com
- **后台**: http://your-domain.com/admin

默认账号：
- 用户名: `admin`
- 密码: `admin123`

**重要**: 首次登录后请立即修改密码！

## 📞 技术支持

如有问题，请检查：
1. 服务状态: `systemctl status blog-backend nginx mysql redis`
2. 日志文件: `/var/log/blog/`
3. 配置文件: `/opt/blog-backend/`

---

**部署完成! 🎉**

如果遇到问题，请参考故障排查部分或提交 Issue。
