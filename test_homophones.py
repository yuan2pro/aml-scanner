#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
AML Scanner 同音字/形近字匹配测试脚本
用于测试增强后的匹配功能
"""

import requests
import json

# 服务地址
BASE_URL = "http://localhost:8080/api"

def test_homophones():
    """测试同音字匹配"""
    print("\n" + "="*60)
    print("测试同音字匹配")
    print("="*60)
    
    # 测试用例：张 -> 章、涨等同音字
    test_cases = [
        {"name": "张磊", "expected": ["张磊", "章磊", "涨磊"]},
        {"name": "李华", "expected": ["李华", "里华", "丽华"]},
        {"name": "王伟", "expected": ["王伟", "汪伟", "亡伟"]},
    ]
    
    for test in test_cases:
        print(f"\n输入：{test['name']}")
        payload = {
            "name": test["name"],
            "threshold": 0.5
        }
        
        try:
            response = requests.post(f"{BASE_URL}/blacklist/scan", json=payload)
            if response.status_code == 200:
                result = response.json()
                print(f"  匹配结果：{len(result.get('matches', []))} 条")
                for match in result.get('matches', [])[:5]:  # 显示前 5 条
                    print(f"    - {match['name']} (分数：{match['score']:.1f}, 类型：{match['matchType']})")
            else:
                print(f"  请求失败：{response.status_code}")
        except Exception as e:
            print(f"  错误：{e}")

def test_similar_chars():
    """测试形近字匹配"""
    print("\n" + "="*60)
    print("测试形近字匹配")
    print("="*60)
    
    # 测试用例：王 -> 玉、主等形近字
    test_cases = [
        {"name": "王芳", "expected": ["王芳", "玉芳", "主芳"]},
        {"name": "李明", "expected": ["李明", "季明"]},
        {"name": "张强", "expected": ["张强", "胀强", "帐强"]},
    ]
    
    for test in test_cases:
        print(f"\n输入：{test['name']}")
        payload = {
            "name": test["name"],
            "threshold": 0.5
        }
        
        try:
            response = requests.post(f"{BASE_URL}/blacklist/scan", json=payload)
            if response.status_code == 200:
                result = response.json()
                print(f"  匹配结果：{len(result.get('matches', []))} 条")
                for match in result.get('matches', [])[:5]:  # 显示前 5 条
                    print(f"    - {match['name']} (分数：{match['score']:.1f}, 类型：{match['matchType']})")
            else:
                print(f"  请求失败：{response.status_code}")
        except Exception as e:
            print(f"  错误：{e}")

def test_combined():
    """测试综合匹配（同音字 + 形近字 + 拼音）"""
    print("\n" + "="*60)
    print("测试综合匹配")
    print("="*60)
    
    test_cases = [
        {"name": "zhangwei", "desc": "拼音输入"},
        {"name": "张伟", "desc": "中文精确匹配"},
        {"name": "章伟", "desc": "同音字匹配"},
        {"name": "ZW", "desc": "首字母匹配"},
    ]
    
    for test in test_cases:
        print(f"\n输入：{test['name']} ({test['desc']})")
        payload = {
            "name": test["name"],
            "threshold": 0.5
        }
        
        try:
            response = requests.post(f"{BASE_URL}/blacklist/scan", json=payload)
            if response.status_code == 200:
                result = response.json()
                print(f"  匹配结果：{len(result.get('matches', []))} 条")
                for match in result.get('matches', [])[:5]:
                    print(f"    - {match['name']} (分数：{match['score']:.1f}, 类型：{match['matchType']})")
            else:
                print(f"  请求失败：{response.status_code}")
        except Exception as e:
            print(f"  错误：{e}")

def main():
    print("AML Scanner 同音字/形近字匹配功能测试")
    print("请确保服务已启动：http://localhost:8080")
    
    # 检查服务是否可用
    try:
        response = requests.get(f"{BASE_URL}/blacklist")
        print(f"✓ 服务连接成功")
    except Exception as e:
        print(f"✗ 服务连接失败：{e}")
        print("请先启动服务：cd backend && mvn spring-boot:run")
        return
    
    # 运行测试
    test_homophones()
    test_similar_chars()
    test_combined()
    
    print("\n" + "="*60)
    print("测试完成！")
    print("="*60)

if __name__ == "__main__":
    main()
