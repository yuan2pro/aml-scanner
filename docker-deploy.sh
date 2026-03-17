#!/bin/bash

# AML Scanner - Docker 一键部署脚本（带 sudo）

set -e

echo "🛡️ 反洗钱名单扫描系统 - Docker 部署"
echo "===================================="
echo ""

# 检查 Docker
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装"
    echo "请先安装 Docker: https://docs.docker.com/get-docker/"
    exit 1
fi

# 检查 docker-compose
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose 未安装"
    echo "请先安装 Docker Compose"
    exit 1
fi

echo "✅ Docker 环境检查通过"
echo ""

# 进入项目目录
cd "$(dirname "$0")"

# 选择部署模式
echo "请选择部署模式:"
echo "1) 首次部署（构建镜像）"
echo "2) 快速启动（使用已有镜像）"
echo "3) 重新部署（强制重建）"
echo "4) 停止服务"
echo "5) 查看日志"
echo ""
read -p "请输入选项 (1-5): " choice

case $choice in
    1)
        echo ""
        echo "📦 开始首次部署..."
        sudo docker-compose up -d --build
        ;;
    2)
        echo ""
        echo "🚀 快速启动..."
        sudo docker-compose up -d
        ;;
    3)
        echo ""
        echo "🔄 重新部署..."
        sudo docker-compose down
        sudo docker-compose up -d --build --force-recreate
        ;;
    4)
        echo ""
        echo "⏹️  停止服务..."
        sudo docker-compose down
        echo "✅ 服务已停止"
        exit 0
        ;;
    5)
        echo ""
        echo "📋 查看日志..."
        sudo docker-compose logs -f
        exit 0
        ;;
    *)
        echo "❌ 无效选项"
        exit 1
        ;;
esac

echo ""
echo "✅ 部署完成！"
echo ""
echo "📱 前端访问：http://localhost:3000"
echo "🔌 后端 API: http://localhost:8080/api"
echo "📊 健康检查：http://localhost:8080/api/blacklist/stats"
echo ""
echo "📋 常用命令:"
echo "  查看状态：sudo docker-compose ps"
echo "  查看日志：sudo docker-compose logs -f"
echo "  停止服务：sudo docker-compose down"
echo "  重启服务：sudo docker-compose restart"
echo ""
