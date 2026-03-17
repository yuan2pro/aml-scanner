#!/bin/bash

# AML Scanner 快速启动脚本

echo "🛡️ 反洗钱名单扫描系统 - 快速启动"
echo "================================"

# 检查 Docker
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装，请先安装 Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose 未安装，请先安装"
    exit 1
fi

echo "✅ Docker 环境检查通过"

# 进入项目目录
cd "$(dirname "$0")"

# 构建并启动
echo "📦 开始构建镜像..."
docker-compose up -d --build

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ 启动成功！"
    echo ""
    echo "📱 前端访问：http://localhost:3000"
    echo "🔌 后端 API: http://localhost:8080/api"
    echo ""
    echo "📋 常用命令:"
    echo "  查看日志：docker-compose logs -f"
    echo "  停止服务：docker-compose down"
    echo "  重启服务：docker-compose restart"
else
    echo "❌ 启动失败，请检查错误信息"
    exit 1
fi
