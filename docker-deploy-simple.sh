#!/bin/bash
# AML Scanner 简化 Docker 部署脚本

set -e

echo "🐳 AML Scanner Docker 部署"
echo "=========================="
echo ""

cd /home/n100/.openclaw/workspace/aml-scanner

# 检查 Docker
if ! command -v docker &> /dev/null; then
    echo "❌ Docker 未安装"
    exit 1
fi

echo "✅ Docker 已安装：$(docker --version)"
echo ""

# 停止旧容器
echo "🛑 停止旧服务..."
sudo docker compose down 2>/dev/null || true

# 构建镜像
echo "🔨 构建 Docker 镜像..."
sudo docker compose build

# 启动服务
echo "🚀 启动服务..."
sudo docker compose up -d

# 等待启动
echo ""
echo "⏳ 等待服务启动..."
sleep 10

# 检查状态
echo "📊 容器状态:"
sudo docker compose ps

echo ""
echo "✅ 部署完成！"
echo ""
echo "🌐 访问地址:"
echo "  前端：http://localhost:3002"
echo "  后端 API: http://localhost:8082"
echo ""
echo "📋 常用命令:"
echo "  查看日志：sudo docker compose logs -f"
echo "  停止服务：sudo docker compose down"
echo "  重启服务：sudo docker compose restart"
