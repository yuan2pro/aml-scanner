#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
批量添加黑名单测试数据
"""

import requests
import random
import json

# API 地址
API_URL = "http://localhost:8082/api/blacklist"

# 中国常见姓氏
CHINESE_SURNAMES = [
    "赵", "钱", "孙", "李", "周", "吴", "郑", "王", "冯", "陈",
    "褚", "卫", "蒋", "沈", "韩", "杨", "朱", "秦", "尤", "许",
    "何", "吕", "施", "张", "孔", "曹", "严", "华", "金", "魏",
    "陶", "姜", "戚", "谢", "邹", "喻", "柏", "水", "窦", "章",
    "云", "苏", "潘", "葛", "奚", "范", "彭", "郎", "鲁", "韦",
    "昌", "马", "苗", "凤", "花", "方", "俞", "任", "袁", "柳",
    "酆", "鲍", "史", "唐", "费", "廉", "岑", "薛", "雷", "贺",
    "倪", "汤", "滕", "殷", "罗", "毕", "郝", "邬", "安", "常",
    "乐", "于", "时", "傅", "皮", "卞", "齐", "康", "伍", "余",
    "元", "卜", "顾", "孟", "平", "黄", "和", "穆", "萧", "尹"
]

# 中国常见名字
CHINESE_NAMES = [
    "伟", "芳", "娜", "秀英", "敏", "静", "丽", "强", "磊", "军",
    "洋", "勇", "艳", "杰", "娟", "涛", "明", "超", "秀兰", "霞",
    "平", "刚", "桂英", "华", "梅", "鑫", "玲", "飞", "桂兰", "英",
    "兰", "燕", "萍", "波", "芬", "建华", "建国", "建军", "红", "建",
    "志强", "永", "丽娟", "鹏", "帅", "倩", "宇", "欣", "建明", "阳",
    "桂芳", "秀珍", "婷", "玉梅", "海", "建强", "浩", "建伟", "俊", "杰"
]

# 外国名字
FOREIGN_NAMES = [
    "John", "Michael", "David", "James", "Robert", "William", "Joseph", "Thomas",
    "Christopher", "Daniel", "Matthew", "Anthony", "Donald", "Mark", "Paul", "Steven",
    "Andrew", "Kenneth", "Joshua", "Kevin", "Brian", "George", "Edward", "Ronald",
    "Timothy", "Jason", "Jeffrey", "Ryan", "Jacob", "Gary", "Nicholas", "Eric",
    "Jonathan", "Stephen", "Larry", "Justin", "Scott", "Brandon", "Benjamin", "Samuel",
    "Frank", "Gregory", "Raymond", "Alexander", "Patrick", "Jack", "Dennis", "Jerry",
    "Tyler", "Aaron", "Jose", "Adam", "Nathan", "Henry", "Douglas", "Zachary",
    "Peter", "Kyle", "Walter", "Ethan", "Jeremy", "Harold", "Keith", "Christian",
    "Roger", "Noah", "Gerald", "Carl", "Terry", "Sean", "Austin", "Arthur",
    "Lawrence", "Jesse", "Dylan", "Bryan", "Joe", "Jordan", "Billy", "Bruce",
    "Albert", "Willie", "Gabriel", "Alan", "Juan", "Logan", "Wayne", "Roy",
    "Ralph", "Randy", "Eugene", "Vincent", "Russell", "Louis", "Philip", "Bobby"
]

# 外国姓氏
FOREIGN_SURNAMES = [
    "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis",
    "Rodriguez", "Martinez", "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson",
    "Thomas", "Taylor", "Moore", "Jackson", "Martin", "Lee", "Perez", "Thompson",
    "White", "Harris", "Sanchez", "Clark", "Ramirez", "Lewis", "Robinson", "Walker",
    "Young", "Allen", "King", "Wright", "Scott", "Torres", "Nguyen", "Hill", "Flores",
    "Green", "Adams", "Nelson", "Baker", "Hall", "Rivera", "Campbell", "Mitchell",
    "Carter", "Roberts", "Gomez", "Phillips", "Evans", "Turner", "Diaz", "Parker",
    "Cruz", "Edwards", "Collins", "Reyes", "Stewart", "Morris", "Morales", "Murphy",
    "Cook", "Rogers", "Gutierrez", "Ortiz", "Morgan", "Cooper", "Peterson", "Bailey",
    "Reed", "Kelly", "Howard", "Ramos", "Kim", "Cox", "Ward", "Richardson", "Watson",
    "Brooks", "Chavez", "Wood", "James", "Bennett", "Gray", "Mendoza", "Ruiz"
]

# 证件类型
ID_TYPES = ["ID_CARD", "PASSPORT", "MILITARY", "OTHER"]

# 国家列表
COUNTRIES = [
    "中国", "美国", "英国", "法国", "德国", "日本", "韩国", "俄罗斯",
    "加拿大", "澳大利亚", "意大利", "西班牙", "巴西", "印度", "墨西哥",
    "荷兰", "瑞士", "瑞典", "挪威", "丹麦", "芬兰", "比利时", "奥地利",
    "葡萄牙", "希腊", "波兰", "捷克", "匈牙利", "罗马尼亚", "保加利亚",
    "土耳其", "以色列", "沙特阿拉伯", "阿联酋", "伊朗", "伊拉克", "巴基斯坦",
    "泰国", "越南", "马来西亚", "新加坡", "印度尼西亚", "菲律宾", "新西兰"
]

# 风险备注
REMARKS_HIGH = [
    "涉嫌洗钱案件", "电信诈骗涉案人员", "贩毒案件涉案人员", "恐怖分子",
    "国际刑警组织红色通缉令", "金融诈骗", "贪污腐败", "走私犯罪",
    "黑社会性质组织", "危害国家安全", "网络犯罪", "非法传销",
    "侵犯公民个人信息", "制售假币", "偷税漏税", "非法集资"
]

REMARKS_MEDIUM = [
    "可疑交易", "跨境资金异常", "观察名单", "高风险客户",
    "关联交易异常", "资金来源不明", "频繁大额交易", "涉嫌赌博",
    "涉嫌地下钱庄", "异常开户", "多头借贷", "信用卡套现"
]

REMARKS_LOW = [
    "低风险观察名单", "一般关注", "历史违规记录", "信用不良",
    "轻微违规", "需定期回访", "信息待核实", "关联风险"
]

def generate_chinese_name():
    """生成中文名字"""
    surname = random.choice(CHINESE_SURNAMES)
    name = random.choice(CHINESE_NAMES)
    # 50% 概率双字名
    if random.random() < 0.5:
        name += random.choice(CHINESE_NAMES)
    return surname + name

def generate_id_number(id_type):
    """生成证件号码"""
    if id_type == "ID_CARD":
        # 生成模拟身份证号
        province = random.choice([
            "110", "120", "130", "140", "150", "210", "220", "230",
            "310", "320", "330", "340", "350", "360", "370", "410",
            "420", "430", "440", "450", "460", "500", "510", "520",
            "530", "540", "610", "620", "630", "640", "650"
        ])
        year = random.randint(1950, 2005)
        month = random.randint(1, 12)
        day = random.randint(1, 28)
        seq = random.randint(100, 999)
        return f"{province}{year:04d}{month:02d}{day:02d}{seq}"
    elif id_type == "PASSPORT":
        # 生成模拟护照号
        prefix = random.choice(["E", "G", "S", "K", "D", "F", "M", "A"])
        return f"{prefix}{random.randint(1000000, 99999999)}"
    elif id_type == "MILITARY":
        # 生成模拟军官证号
        return f"军{random.randint(100000, 999999)}"
    else:
        return f"OTH{random.randint(10000000, 99999999)}"

def generate_foreign_name():
    """生成外国名字"""
    first_name = random.choice(FOREIGN_NAMES)
    last_name = random.choice(FOREIGN_SURNAMES)
    return f"{first_name} {last_name}"

def add_blacklist_entry(name, name_en, id_type, id_number, country, risk_level, remark, active=True):
    """添加黑名单条目"""
    data = {
        "name": name,
        "nameEn": name_en,
        "idType": id_type,
        "idNumber": id_number,
        "country": country,
        "riskLevel": risk_level,
        "remark": remark,
        "active": active
    }
    
    try:
        response = requests.post(API_URL, json=data, timeout=5)
        return response.status_code == 200
    except Exception as e:
        print(f"添加失败：{e}")
        return False

def main():
    print("开始批量添加黑名单测试数据...")
    print(f"API 地址：{API_URL}")
    print("-" * 60)
    
    success_count = 0
    fail_count = 0
    
    # 生成 1000 条中国籍人员数据
    print("\n【1/3】生成中国籍人员黑名单数据 (1000 条)...")
    for i in range(1000):
        name = generate_chinese_name()
        id_type = random.choices(ID_TYPES, weights=[60, 25, 10, 5])[0]
        id_number = generate_id_number(id_type)
        country = "中国"
        risk_level = random.choices([1, 2, 3], weights=[30, 40, 30])[0]
        
        if risk_level == 3:
            remark = random.choice(REMARKS_HIGH)
        elif risk_level == 2:
            remark = random.choice(REMARKS_MEDIUM)
        else:
            remark = random.choice(REMARKS_LOW)
        
        if add_blacklist_entry(name, "", id_type, id_number, country, risk_level, remark):
            success_count += 1
        else:
            fail_count += 1
        
        if (i + 1) % 100 == 0:
            print(f"  已添加：{i + 1}/1000 条")
    
    # 生成 300 条外国籍人员数据
    print("\n【2/3】生成外国籍人员黑名单数据 (300 条)...")
    for i in range(300):
        name_en = generate_foreign_name()
        id_type = random.choices(["PASSPORT", "OTHER"], weights=[80, 20])[0]
        id_number = generate_id_number(id_type)
        country = random.choice(COUNTRIES[1:])  # 排除中国
        risk_level = random.choices([1, 2, 3], weights=[20, 40, 40])[0]
        
        if risk_level == 3:
            remark = random.choice(REMARKS_HIGH)
        elif risk_level == 2:
            remark = random.choice(REMARKS_MEDIUM)
        else:
            remark = random.choice(REMARKS_LOW)
        
        if add_blacklist_entry("", name_en, id_type, id_number, country, risk_level, remark):
            success_count += 1
        else:
            fail_count += 1
        
        if (i + 1) % 50 == 0:
            print(f"  已添加：{i + 1}/300 条")
    
    # 生成 100 条高风险重点关注人员
    print("\n【3/3】生成高风险重点关注人员 (100 条)...")
    for i in range(100):
        if random.random() < 0.7:
            name = generate_chinese_name()
            name_en = ""
        else:
            name = ""
            name_en = generate_foreign_name()
        
        id_type = random.choices(ID_TYPES, weights=[50, 35, 10, 5])[0]
        id_number = generate_id_number(id_type)
        country = random.choice(COUNTRIES)
        risk_level = 3  # 全部高风险
        remark = random.choice(REMARKS_HIGH)
        active = random.choices([True, False], weights=[80, 20])[0]  # 20% 禁用
        
        if add_blacklist_entry(name, name_en, id_type, id_number, country, risk_level, remark, active):
            success_count += 1
        else:
            fail_count += 1
        
        if (i + 1) % 20 == 0:
            print(f"  已添加：{i + 1}/100 条")
    
    print("\n" + "=" * 60)
    print(f"✅ 批量添加完成！")
    print(f"   成功：{success_count} 条")
    print(f"   失败：{fail_count} 条")
    print("=" * 60)

if __name__ == "__main__":
    main()
