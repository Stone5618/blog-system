#!/bin/bash

# 个人博客系统 - 部署验证脚本

echo "=========================================="
echo "  博客系统部署验证"
echo "=========================================="
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

check_service() {
    local service=$1
    local port=$2
    
    if systemctl is-active --quiet $service; then
        echo -e "${GREEN}✓${NC} $service 运行正常"
        return 0
    else
        echo -e "${RED}✗${NC} $service 未运行"
        return 1
    fi
}

check_port() {
    local port=$1
    local name=$2
    
    if netstat -tuln | grep -q ":$port "; then
        echo -e "${GREEN}✓${NC} 端口 $port ($name) 已监听"
        return 0
    else
        echo -e "${RED}✗${NC} 端口 $port ($name) 未监听"
        return 1
    fi
}

check_endpoint() {
    local url=$1
    local name=$2
    
    if curl -s -o /dev/null -w "%{http_code}" --max-time 5 $url | grep -qE "^(200|301|302|404)"; then
        echo -e "${GREEN}✓${NC} $name 可访问"
        return 0
    else
        echo -e "${YELLOW}⚠${NC} $name 暂时不可访问"
        return 1
    fi
}

echo "1. 检查系统服务"
echo "-----------------------------------"
check_service "mysql" || true
check_service "redis-server" || true
check_service "nginx" || true
check_service "blog-backend" || true
echo ""

echo "2. 检查端口监听"
echo "-----------------------------------"
check_port 3306 "MySQL" || true
check_port 6379 "Redis" || true
check_port 8080 "后端API" || true
check_port 80 "Nginx" || true
echo ""

echo "3. 检查端点访问"
echo "-----------------------------------"
check_endpoint "http://localhost/" "前端首页" || true
check_endpoint "http://localhost/api/health" "后端API" || true
echo ""

echo "4. 检查关键文件"
echo "-----------------------------------"
[ -d "/var/www/blog" ] && echo -e "${GREEN}✓${NC} 前端文件目录存在" || echo -e "${RED}✗${NC} 前端文件目录不存在"
[ -f "/opt/blog-backend/blog-backend-1.0.0.jar" ] && echo -e "${GREEN}✓${NC} 后端JAR文件存在" || echo -e "${RED}✗${NC} 后端JAR文件不存在"
[ -f "/etc/nginx/sites-enabled/blog" ] && echo -e "${GREEN}✓${NC} Nginx配置已启用" || echo -e "${RED}✗${NC} Nginx配置未启用"
echo ""

echo "5. 检查日志"
echo "-----------------------------------"
if [ -f "/var/log/blog/backend.log" ]; then
    echo -e "${GREEN}✓${NC} 后端日志存在"
else
    echo -e "${YELLOW}⚠${NC} 后端日志不存在 (使用 journalctl)"
fi

if [ -f "/var/log/nginx/blog_access.log" ]; then
    echo -e "${GREEN}✓${NC} Nginx访问日志存在"
else
    echo -e "${YELLOW}⚠${NC} Nginx访问日志不存在"
fi
echo ""

echo "6. 快速测试"
echo "-----------------------------------"
echo -n "前端响应: "
curl -s -o /dev/null -w "HTTP %{http_code}\n" --max-time 3 http://localhost/ || echo "失败"

echo -n "后端健康检查: "
curl -s http://localhost:8080/api/health 2>/dev/null || echo "无法连接"

echo ""
echo "=========================================="
echo -e "${BLUE}验证完成${NC}"
echo "=========================================="
echo ""
echo "详细日志查看:"
echo "  后端日志: sudo journalctl -u blog-backend -n 50 -f"
echo "  Nginx日志: sudo tail -f /var/log/nginx/blog_access.log"
echo "  MySQL日志: sudo tail -f /var/log/mysql/error.log"
echo ""
