#!/bin/bash

# AML Scanner - 本地运行脚本（无需 Docker）

set -e

echo "🛡️ 反洗钱名单扫描系统 - 本地部署"
echo "=================================="
echo ""

cd "$(dirname "$0")"

# 检查 Java
if ! command -v java &> /dev/null; then
    echo "❌ Java 未安装"
    exit 1
fi

JAVA_VER=$(java -version 2>&1 | head -1)
echo "✅ Java: $JAVA_VER"

# 检查 Node
if ! command -v node &> /dev/null; then
    echo "❌ Node.js 未安装"
    exit 1
fi

NODE_VER=$(node -v)
echo "✅ Node.js: $NODE_VER"

# 检查 Maven
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven 未安装"
    exit 1
fi

echo ""
echo "📦 步骤 1/3: 编译后端..."
cd backend
mvn clean package -DskipTests -q
echo "✅ 后端编译完成"

echo ""
echo "📦 步骤 2/3: 安装前端依赖..."
cd ../frontend
npm install --silent
echo "✅ 前端依赖安装完成"

echo ""
echo "📦 步骤 3/3: 构建前端..."
npm run build --silent
echo "✅ 前端构建完成"

echo ""
echo "✅ 部署准备完成！"
echo ""
echo "🚀 启动服务:"
echo ""
echo "  终端 1 - 启动后端:"
echo "  cd /home/n100/.openclaw/workspace/aml-scanner/backend"
echo "  java -jar target/aml-scanner-1.0.0.jar"
echo ""
echo "  终端 2 - 启动前端:"
echo "  cd /home/n100/.openclaw/workspace/aml-scanner/frontend"
echo "  npm run dev"
echo ""
echo "📱 访问地址:"
echo "  前端：http://localhost:3000"
echo "  后端：http://localhost:8080/api"
echo ""
