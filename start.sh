#!/bin/bash

echo "========================================="
echo "   个人博客系统 - 启动脚本"
echo "========================================="

# 检查MySQL
echo ""
echo "[1/4] 检查MySQL服务..."
if command -v mysql &> /dev/null; then
    echo "✓ MySQL已安装"
else
    echo "✗ 请先安装并启动MySQL服务"
fi

# 检查Redis
echo ""
echo "[2/4] 检查Redis服务..."
if command -v redis-server &> /dev/null; then
    echo "✓ Redis已安装"
else
    echo "✗ 请先安装并启动Redis服务"
fi

# 启动后端
echo ""
echo "[3/4] 启动后端服务..."
cd blog-backend
if [ -f "pom.xml" ]; then
    echo "  后端依赖已就绪"
else
    echo "  请先配置pom.xml"
fi

# 启动前端
echo ""
echo "[4/4] 启动前端服务..."
cd ../blog-frontend
if [ -f "package.json" ]; then
    echo "  前端依赖已就绪"
else
    echo "  请先安装依赖: npm install"
fi

echo ""
echo "========================================="
echo "   启动说明"
echo "========================================="
echo ""
echo "1. 数据库初始化:"
echo "   mysql -u root -p < blog-backend/src/main/resources/sql/init.sql"
echo ""
echo "2. 启动后端 (在 blog-backend 目录):"
echo "   mvn spring-boot:run"
echo "   或运行 BlogApplication.java"
echo ""
echo "3. 启动前端 (在 blog-frontend 目录):"
echo "   npm run dev"
echo ""
echo "4. 访问地址:"
echo "   前端: http://localhost:5173"
echo "   后端API: http://localhost:8080/api"
echo ""
echo "========================================="
echo "   默认账号"
echo "========================================="
echo "   用户名: admin"
echo "   密码: admin123"
echo "========================================="
