#!/bin/bash

echo "========================================="
echo "   个人博客系统 - Git 发布脚本"
echo "========================================="

# 检查是否有 git 仓库
if [ ! -d ".git" ]; then
    echo "正在初始化 Git 仓库..."
    git init
    echo ""
fi

# 添加所有文件
echo "正在添加文件..."
git add .
echo ""

# 提交
read -p "请输入提交信息: " commitMsg
if [ -z "$commitMsg" ]; then
    commitMsg="Initial commit"
fi

git commit -m "$commitMsg"
echo ""

# 检查是否已经配置远程仓库
gitRemote=$(git remote -v | head -1)
if [ -z "$gitRemote" ]; then
    echo "未配置远程仓库"
    read -p "请输入远程仓库地址 (例如: git@github.com:username/repo.git): " remoteUrl
    if [ -n "$remoteUrl" ]; then
        git remote add origin $remoteUrl
        git branch -M main
        echo ""
        echo "正在推送到远程仓库..."
        git push -u origin main
    fi
else
    echo "已配置远程仓库"
    git branch -M main
    echo "正在推送到远程仓库..."
    git push -u origin main
fi

echo ""
echo "完成！"
