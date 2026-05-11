#!/bin/bash

# 个人博客系统 - 自动化部署脚本
# 作者: Blog System
# 版本: 1.0.0

set -e  # 遇到错误立即退出

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 打印带颜色的信息
print_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查命令是否存在
check_command() {
    if ! command -v $1 &> /dev/null; then
        print_error "$1 未安装"
        return 1
    fi
    return 0
}

# 显示帮助信息
show_help() {
    cat << EOF
个人博客系统 - 自动化部署脚本

用法: $0 [选项]

选项:
    -h, --help          显示帮助信息
    -f, --frontend      仅部署前端
    -b, --backend       仅部署后端
    -a, --all           部署全部 (默认)
    -d, --docker        使用 Docker 部署
    -m, --manual        手动部署
    -c, --check         检查环境
    -i, --init          初始化环境

示例:
    $0 --all --docker   # 使用 Docker 部署全部
    $0 --frontend       # 仅部署前端
    $0 --check          # 检查环境
    $0 --init           # 初始化部署环境

EOF
}

# 检查环境
check_environment() {
    print_info "检查部署环境..."
    
    local missing_packages=()
    
    # 检查必需的命令
    if ! check_command node; then
        missing_packages+=("nodejs")
    fi
    
    if ! check_command npm; then
        missing_packages+=("npm")
    fi
    
    if ! check_command java; then
        missing_packages+=("openjdk-17-jdk")
    fi
    
    if ! check_command mvn; then
        missing_packages+=("maven")
    fi
    
    if ! check_command mysql; then
        missing_packages+=("mysql-server")
    fi
    
    if ! check_command redis-server; then
        missing_packages+=("redis-server")
    fi
    
    if ! check_command docker; then
        print_warning "Docker 未安装 (可选)"
    fi
    
    if [ ${#missing_packages[@]} -eq 0 ]; then
        print_success "环境检查通过"
        return 0
    else
        print_warning "缺少以下依赖: ${missing_packages[*]}"
        print_info "请运行: sudo apt install ${missing_packages[*]}"
        return 1
    fi
}

# 初始化环境
init_environment() {
    print_info "初始化部署环境..."
    
    # 安装基础依赖
    print_info "安装基础工具..."
    sudo apt update
    sudo apt install -y curl wget git unzip
    
    # 安装 Node.js (如果未安装)
    if ! check_command node; then
        print_info "安装 Node.js..."
        curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
        sudo apt install -y nodejs
    fi
    
    # 安装 Java
    if ! check_command java; then
        print_info "安装 Java 17..."
        sudo apt install -y openjdk-17-jdk
    fi
    
    # 安装 Maven
    if ! check_command mvn; then
        print_info "安装 Maven..."
        sudo apt install -y maven
    fi
    
    # 安装 MySQL
    if ! check_command mysql; then
        print_info "安装 MySQL..."
        sudo apt install -y mysql-server
    fi
    
    # 安装 Redis
    if ! check_command redis-server; then
        print_info "安装 Redis..."
        sudo apt install -y redis-server
    fi
    
    # 安装 Docker (可选)
    if ! check_command docker; then
        print_info "安装 Docker (可选)..."
        curl -fsSL https://get.docker.com | sudo sh
        sudo usermod -aG docker $USER
    fi
    
    print_success "环境初始化完成"
}

# 部署前端
deploy_frontend() {
    print_info "部署前端应用..."
    
    cd blog-frontend
    
    # 安装依赖
    print_info "安装前端依赖..."
    npm install
    
    # 构建生产版本
    print_info "构建生产版本..."
    npm run build
    
    # 创建部署目录
    print_info "创建部署目录..."
    sudo mkdir -p /var/www/blog
    sudo cp -r dist/* /var/www/blog/
    sudo chown -R www-data:www-data /var/www/blog
    
    cd ..
    
    print_success "前端部署完成"
}

# 部署后端
deploy_backend() {
    print_info "部署后端服务..."
    
    cd blog-backend
    
    # 构建应用
    print_info "构建后端应用..."
    mvn clean package -DskipTests
    
    # 创建应用目录
    print_info "创建应用目录..."
    sudo mkdir -p /opt/blog-backend
    sudo cp target/blog-backend-1.0.0.jar /opt/blog-backend/
    sudo cp src/main/resources/application.yml /opt/blog-backend/
    sudo cp -r src/main/resources/sql /opt/blog-backend/
    
    # 创建 systemd 服务
    print_info "创建 systemd 服务..."
    sudo tee /etc/systemd/system/blog-backend.service > /dev/null <<EOF
[Unit]
Description=Blog Backend Service
After=network.target mysql.service redis.service

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/blog-backend
ExecStart=/usr/bin/java -jar /opt/blog-backend/blog-backend-1.0.0.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF
    
    # 重新加载 systemd
    sudo systemctl daemon-reload
    sudo systemctl enable blog-backend
    sudo systemctl start blog-backend
    
    cd ..
    
    print_success "后端部署完成"
}

# 配置 Nginx
configure_nginx() {
    print_info "配置 Nginx..."
    
    # 创建 Nginx 配置
    sudo tee /etc/nginx/sites-available/blog > /dev/null <<EOF
server {
    listen 80;
    server_name _;
    
    # 前端静态文件
    root /var/www/blog;
    index index.html;
    
    # Gzip 压缩
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css text/xml text/javascript application/javascript application/json application/xml;
    
    # 前端路由
    location / {
        try_files \$uri \$uri/ /index.html;
    }
    
    # API 反向代理
    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto \$scheme;
        
        # 超时设置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }
    
    # 静态资源缓存
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
    
    # 安全头
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;
}

# HTTPS 配置 (需要证书)
# server {
#     listen 443 ssl http2;
#     server_name your-domain.com;
#     
#     ssl_certificate /path/to/fullchain.pem;
#     ssl_certificate_key /path/to/privkey.pem;
#     
#     # 其他配置同上...
# }
# 
# server {
#     listen 80;
#     server_name your-domain.com;
#     return 301 https://\$server_name\$request_uri;
# }
EOF
    
    # 启用站点
    sudo ln -sf /etc/nginx/sites-available/blog /etc/nginx/sites-enabled/
    sudo rm -f /etc/nginx/sites-enabled/default
    
    # 测试配置
    sudo nginx -t
    
    # 重启 Nginx
    sudo systemctl restart nginx
    
    print_success "Nginx 配置完成"
}

# Docker 部署
docker_deploy() {
    print_info "使用 Docker 部署..."
    
    if ! check_command docker; then
        print_error "Docker 未安装"
        return 1
    fi
    
    # 使用 docker-compose 部署
    docker-compose up -d
    
    print_success "Docker 部署完成"
}

# 初始化数据库
init_database() {
    print_info "初始化数据库..."
    
    # 启动 MySQL
    sudo systemctl start mysql
    sudo systemctl enable mysql
    
    # 创建数据库
    sudo mysql -e "CREATE DATABASE IF NOT EXISTS blog CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    
    # 执行初始化脚本
    sudo mysql blog < blog-backend/src/main/resources/sql/init.sql
    
    print_success "数据库初始化完成"
}

# 主函数
main() {
    local deploy_mode="all"
    local deploy_method="manual"
    
    # 解析参数
    while [[ $# -gt 0 ]]; do
        case $1 in
            -h|--help)
                show_help
                exit 0
                ;;
            -c|--check)
                check_environment
                exit $?
                ;;
            -i|--init)
                init_environment
                exit $?
                ;;
            -f|--frontend)
                deploy_mode="frontend"
                ;;
            -b|--backend)
                deploy_mode="backend"
                ;;
            -a|--all)
                deploy_mode="all"
                ;;
            -d|--docker)
                deploy_method="docker"
                ;;
            -m|--manual)
                deploy_method="manual"
                ;;
            *)
                print_error "未知选项: $1"
                show_help
                exit 1
                ;;
        esac
        shift
    done
    
    # 检查环境
    if [ "$deploy_method" = "manual" ]; then
        check_environment || exit 1
    fi
    
    # 开始部署
    print_info "开始部署 (模式: $deploy_mode, 方法: $deploy_method)"
    
    case $deploy_method in
        docker)
            docker_deploy
            ;;
        manual)
            # 初始化数据库
            init_database
            
            # 部署后端
            if [ "$deploy_mode" = "backend" ] || [ "$deploy_mode" = "all" ]; then
                deploy_backend
            fi
            
            # 部署前端
            if [ "$deploy_mode" = "frontend" ] || [ "$deploy_mode" = "all" ]; then
                deploy_frontend
            fi
            
            # 配置 Nginx
            configure_nginx
            
            print_success "部署完成!"
            print_info "访问地址: http://localhost"
            ;;
    esac
}

# 运行主函数
main "$@"
