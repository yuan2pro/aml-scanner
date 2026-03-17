#!/bin/bash

# AML Scanner 本地开发启动脚本

echo "🛡️ 反洗钱名单扫描系统 - 本地开发模式"
echo "===================================="

cd "$(dirname "$0")"

# 启动后端
echo "🚀 启动后端服务..."
cd backend
mvn spring-boot:run &
BACKEND_PID=$!
cd ..

sleep 5

# 启动前端
echo "🎨 启动前端服务..."
cd frontend
npm install
npm run dev &
FRONTEND_PID=$!
cd ..

echo ""
echo "✅ 开发环境启动成功！"
echo ""
echo "📱 前端：http://localhost:3000"
echo "🔌 后端：http://localhost:8080/api"
echo ""
echo "按 Ctrl+C 停止所有服务"

# 等待中断信号
trap "kill $BACKEND_PID $FRONTEND_PID 2>/dev/null; echo ''; echo '👋 服务已停止'; exit" INT

wait
