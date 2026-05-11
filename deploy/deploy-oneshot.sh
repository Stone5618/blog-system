#!/bin/bash

# =============================================
# 个人博客系统 - 一键部署脚本 (无需 Docker)
# =============================================

set -e

# 颜色输出
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

log_info() { echo -e "${BLUE}[INFO]${NC} $1"; }
log_success() { echo -e "${GREEN}[SUCCESS]${NC} $1"; }
log_warning() { echo -e "${YELLOW}[WARNING]${NC} $1"; }
log_error() { echo -e "${RED}[ERROR]${NC} $1"; exit 1; }

# 项目目录
PROJECT_DIR="/opt/blog-system"
FRONTEND_DIR="$PROJECT_DIR/frontend"
BACKEND_DIR="$PROJECT_DIR/backend"

echo "=========================================="
echo "  个人博客系统 - 一键部署"
echo "=========================================="
echo ""

# 1. 检查 root 权限
log_info "检查权限..."
if [ "$EUID" -ne 0 ]; then 
    log_error "请使用 root 权限运行此脚本"
fi

# 2. 安装依赖
log_info "安装系统依赖..."
apt update
apt install -y openjdk-17-jdk maven mysql-server redis-server nginx curl wget git

# 3. 创建项目目录
log_info "创建项目目录..."
mkdir -p $PROJECT_DIR
mkdir -p /var/www/blog
mkdir -p /var/log/blog

# 4. 部署后端
log_info "部署后端服务..."

# 复制后端代码
cp -r blog-backend $BACKEND_DIR

# 构建后端
cd $BACKEND_DIR
mvn clean package -DskipTests

# 复制 JAR 文件
cp target/blog-backend-1.0.0.jar $PROJECT_DIR/blog-backend.jar

# 创建 systemd 服务
cat > /etc/systemd/system/blog-backend.service <<EOF
[Unit]
Description=Blog Backend Service
After=network.target mysql.service redis.service

[Service]
Type=simple
User=root
WorkingDirectory=$PROJECT_DIR
ExecStart=/usr/bin/java -jar $PROJECT_DIR/blog-backend.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

# 5. 初始化数据库
log_info "初始化数据库..."
systemctl start mysql
systemctl enable mysql

mysql -e "CREATE DATABASE IF NOT EXISTS blog CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql blog < $BACKEND_DIR/src/main/resources/sql/init.sql

# 6. 部署前端
log_info "部署前端服务..."

# 安装前端依赖并构建
cd blog-frontend
npm install
npm run build

# 复制前端文件
cp -r dist/* /var/www/blog/

# 7. 配置 Nginx
log_info "配置 Nginx..."
cp deploy/nginx.conf /etc/nginx/sites-available/blog
ln -sf /etc/nginx/sites-available/blog /etc/nginx/sites-enabled/blog
rm -f /etc/nginx/sites-enabled/default
nginx -t && systemctl restart nginx

# 8. 启动服务
log_info "启动服务..."
systemctl daemon-reload
systemctl enable blog-backend
systemctl start blog-backend
systemctl enable nginx
systemctl restart nginx

# 9. 配置防火墙
log_info "配置防火墙..."
ufw allow 22/tcp
ufw allow 80/tcp
ufw allow 443/tcp
ufw --force enable

echo ""
echo "=========================================="
log_success "部署完成!"
echo "=========================================="
echo ""
echo "访问地址:"
echo "  前端: http://$(hostname -I | awk '{print $1}')"
echo "  后端: http://$(hostname -I | awk '{print $1}'):8080"
echo ""
echo "管理后台: http://$(hostname -I | awk '{print $1}'):8080/admin"
echo ""
echo "默认账号:"
echo "  用户名: admin"
echo "  密码: admin123"
echo ""
echo "服务管理命令:"
echo "  后端状态: systemctl status blog-backend"
echo "  后端日志: journalctl -u blog-backend -f"
echo "  Nginx状态: systemctl status nginx"
echo ""
