# GitHub 推送指南

## 快速推送

### 方法一：使用脚本（推荐）

```bash
cd /workspace
chmod +x push.sh
./push.sh
```

按照提示输入：
1. 提交信息（直接回车使用默认信息）
2. 远程仓库地址（如果没有配置）

### 方法二：手动推送

```bash
# 1. 创建远程仓库（如果还没有）
# 在 GitHub 上创建一个新的仓库，获取仓库地址

# 2. 添加远程仓库
git remote add origin <你的GitHub仓库地址>
# 例如：git remote add origin git@github.com:username/blog-system.git

# 3. 推送代码
git branch -M main
git push -u origin main
```

## 常见问题

### 问题 1：SSH 密钥未配置

**解决方案**：

1. 生成 SSH 密钥：
```bash
ssh-keygen -t rsa -C "your_email@example.com"
```

2. 查看公钥：
```bash
cat ~/.ssh/id_rsa.pub
```

3. 在 GitHub 上添加公钥：
   - 进入 GitHub → Settings → SSH and GPG keys → New SSH key
   - 粘贴公钥内容

### 问题 2：远程仓库已存在

如果远程仓库已有内容，需要先拉取再推送：

```bash
git pull origin main --allow-unrelated-histories
git push -u origin main
```

### 问题 3：用户名/邮箱配置错误

```bash
git config user.name "你的GitHub用户名"
git config user.email "your_email@example.com"
```

## 仓库初始化

### 在 GitHub 上创建仓库

1. 登录 GitHub
2. 点击右上角 "+" → "New repository"
3. 填写仓库信息：
   - Repository name: `blog-system` 或其他名称
   - Description: 个人博客系统
   - 选择 Public 或 Private
   - **不要**勾选 "Initialize this repository with a README"
4. 点击 "Create repository"

### 获取仓库地址

创建完成后，GitHub 会显示仓库地址：

**SSH 格式**：
```
git@github.com:username/blog-system.git
```

**HTTPS 格式**：
```
https://github.com/username/blog-system.git
```

## 推送命令速查

```bash
# 检查状态
git status

# 查看远程仓库
git remote -v

# 添加远程仓库
git remote add origin git@github.com:username/blog-system.git

# 推送代码
git push -u origin master

# 如果使用 main 分支
git branch -M main
git push -u origin main
```

## 后续更新

### 提交代码
```bash
git add .
git commit -m "提交信息"
git push origin main
```

### 查看提交历史
```bash
git log
```

### 查看远程仓库
```bash
git remote show origin
```

## 分支管理（可选）

### 创建新分支
```bash
git checkout -b feature/new-feature
```

### 切换分支
```bash
git checkout main
```

### 合并分支
```bash
git checkout main
git merge feature/new-feature
```

### 删除分支
```bash
git branch -d feature/new-feature
```

## 最佳实践

1. **频繁提交**：每个功能完成后就提交
2. **清晰的提交信息**：描述做了什么，而不是怎么做
3. **推送前拉取**：每次推送前先 `git pull`
4. **分支开发**：新功能在分支开发，完成后再合并
5. **代码审查**：重要功能请他人审查后再合并

## 常见命令速查

| 操作 | 命令 |
|------|------|
| 初始化 | `git init` |
| 克隆 | `git clone <url>` |
| 添加 | `git add .` |
| 提交 | `git commit -m "message"` |
| 推送 | `git push` |
| 拉取 | `git pull` |
| 查看状态 | `git status` |
| 查看日志 | `git log` |
| 创建分支 | `git branch <name>` |
| 切换分支 | `git checkout <name>` |
| 合并分支 | `git merge <name>` |
| 删除分支 | `git branch -d <name>` |

---

**提示**：首次推送可能需要输入 GitHub 用户名和密码/Token。

**安全提醒**：请勿将敏感信息（如密码、API密钥）提交到 GitHub 仓库！
