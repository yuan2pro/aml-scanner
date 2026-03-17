#!/bin/bash

# AML Scanner API 测试脚本

BASE_URL="http://localhost:8080/api"

echo "🧪 AML Scanner API 测试"
echo "======================"
echo ""

# 1. 添加黑名单
echo "1️⃣  添加黑名单..."
curl -s -X POST "$BASE_URL/blacklist" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "张三",
    "nameEn": "Zhang San",
    "idType": "ID_CARD",
    "idNumber": "110101199001011234",
    "country": "中国",
    "riskLevel": 3,
    "remark": "涉嫌洗钱活动"
  }' | jq '.'
echo ""

# 2. 获取黑名单列表
echo "2️⃣  获取黑名单列表..."
curl -s "$BASE_URL/blacklist" | jq '.'
echo ""

# 3. 执行扫描
echo "3️⃣  执行扫描 (张三)..."
curl -s -X POST "$BASE_URL/blacklist/scan" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "张三",
    "threshold": 0.6
  }' | jq '.'
echo ""

# 4. 拼音扫描测试
echo "4️⃣  拼音扫描 (Zhang San)..."
curl -s -X POST "$BASE_URL/blacklist/scan" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Zhang San",
    "threshold": 0.6
  }' | jq '.'
echo ""

# 5. 获取统计
echo "5️⃣  获取统计信息..."
curl -s "$BASE_URL/blacklist/stats" | jq '.'
echo ""

echo "✅ 测试完成！"
