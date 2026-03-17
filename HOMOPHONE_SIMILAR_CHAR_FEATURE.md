# AML Scanner 增强功能 - 同音字和形近字匹配

## 📋 功能概述

AML Scanner 现已支持**同音字**和**形近字**智能匹配，大幅提升反洗钱名单扫描的准确性和覆盖率。

### 新增功能

1. **同音字匹配** - 识别发音相同但字形不同的汉字
   - 例如：张 ↔ 章、李 ↔ 里、王 ↔ 汪
   - 匹配分数：最高 85 分

2. **形近字匹配** - 识别字形相似但不同的汉字
   - 例如：王 ↔ 玉、张 ↔ 胀、李 ↔ 季
   - 匹配分数：最高 80 分

3. **综合匹配** - 同时支持多种匹配方式
   - 精确匹配（100 分）
   - 同音字匹配（85 分）
   - 形近字匹配（80 分）
   - 前缀匹配（80 分）
   - 拼音/首字母匹配（60-75 分）

## 🔧 技术实现

### 1. PinyinUtil 增强

**文件位置**: `backend/src/main/java/com/aml/scanner/util/PinyinUtil.java`

**新增方法**:

```java
// 获取汉字的同音字列表
public static List<String> getHomophones(String chineseChar)

// 获取字符串的所有同音字变体
public static Set<String> getHomophoneVariants(String chinese)

// 获取汉字的形近字列表
public static List<Character> getSimilarChars(char chineseChar)

// 获取字符串的所有形近字变体
public static Set<String> getSimilarCharVariants(String chinese)

// 判断两个字符是否为同音字
public static boolean areHomophones(char c1, char c2)

// 判断两个字符是否为形近字
public static boolean areSimilarChars(char c1, char c2)

// 计算相似度（考虑同音字和形近字）
public static double calculateSimilarity(String s1, String s2)
```

### 2. LuceneService 增强

**文件位置**: `backend/src/main/java/com/aml/scanner/lucene/LuceneService.java`

**修改内容**:

```java
// 在 scan() 方法中添加同音字查询
Set<String> homophoneVariants = PinyinUtil.getHomophoneVariants(name);
for (String variant : homophoneVariants) {
    if (!variant.equals(name)) {
        Query homoQuery = new TermQuery(new Term(FIELD_NAME, variant));
        clauses.add(new BooleanClause(homoQuery, BooleanClause.Occur.SHOULD));
    }
}

// 在 scan() 方法中添加形近字查询
Set<String> similarVariants = PinyinUtil.getSimilarCharVariants(name);
for (String variant : similarVariants) {
    if (!variant.equals(name)) {
        Query similarQuery = new TermQuery(new Term(FIELD_NAME, variant));
        clauses.add(new BooleanClause(similarQuery, BooleanClause.Occur.SHOULD));
    }
}
```

## 📊 匹配规则

### 同音字映射表

包含常见姓氏和名字的同音字，例如：

| 拼音 | 同音字列表 |
|------|-----------|
| zhang | 张、章、涨、掌、丈、仗、帐、杖、胀 |
| li | 李、里、理、力、立、利、丽、例、历、厉、励 |
| wang | 王、汪、亡、望、旺、忘、妄、网、往、枉 |
| liu | 刘、流、留、六、龙、柳、溜、榴、瘤、馏 |
| chen | 陈、晨、尘、沉、称、衬、趁、臣、辰、橙 |

### 形近字映射表

基于字形结构相似性，例如：

| 基础字 | 形近字列表 |
|--------|-----------|
| 王 | 玉、主、丰 |
| 张 | 弓、长、胀、帐、账、涨 |
| 李 | 木、子、季 |
| 刘 | 文、刀、浏 |
| 陈 | 阝、东、阵、冻 |

## 🎯 使用示例

### API 调用

```bash
# 测试同音字匹配
curl -X POST http://localhost:8080/api/blacklist/scan \
  -H "Content-Type: application/json" \
  -d '{
    "name": "章伟",
    "threshold": 0.5
  }'

# 返回结果会包含：张伟（同音字匹配，85 分）
```

### Python 测试脚本

```bash
# 运行测试脚本
python3 test_homophones.py
```

### 预期输出

```
============================================================
测试同音字匹配
============================================================

输入：张磊
  匹配结果：3 条
    - 张磊 (分数：100.0, 类型：精确匹配)
    - 章磊 (分数：85.0, 类型：同音字匹配)
    - 涨磊 (分数：85.0, 类型：同音字匹配)

============================================================
测试形近字匹配
============================================================

输入：王芳
  匹配结果：3 条
    - 王芳 (分数：100.0, 类型：精确匹配)
    - 玉芳 (分数：80.0, 类型：形近字匹配)
    - 主芳 (分数：80.0, 类型：形近字匹配)
```

## 📈 性能优化

### 组合爆炸控制

为避免同音字/形近字组合爆炸，实施了以下限制：

1. **单字符变体限制** - 每个汉字仅取前 3 个同音字/形近字
2. **单字符替换** - 每次仅替换一个字符，不进行多字符同时替换
3. **阈值过滤** - 低于阈值的匹配结果会被过滤

### 索引优化

1. ** StringField 精确匹配** - 中文姓名使用 StringField，不分词
2. **前缀查询优化** - 拼音和首字母使用前缀查询
3. **读写锁** - 使用 ReentrantReadWriteLock 保证并发安全

## 🔍 匹配类型说明

| 匹配类型 | 分数范围 | 说明 |
|---------|---------|------|
| 精确匹配 | 95-100 | 完全相同的姓名 |
| 高度相似 | 85-94 | 同音字匹配 |
| 中度相似 | 75-84 | 形近字匹配 |
| 低度相似 | 60-74 | 前缀匹配、拼音匹配 |
| 拼音/首字母 | <60 | 仅拼音或首字母匹配 |

## ⚙️ 配置参数

### 匹配阈值

在 `application.properties` 或 `application.yml` 中配置：

```properties
# 默认匹配阈值（0.0-1.0）
aml.scanner.match-threshold=0.6
```

### 索引路径

```properties
# Lucene 索引存储路径
aml.scanner.index-path=./data/lucene_index
```

## 🧪 测试建议

### 单元测试

```java
@Test
public void testHomophones() {
    assertTrue(PinyinUtil.areHomophones('张', '章'));
    assertTrue(PinyinUtil.areHomophones('李', '里'));
    assertFalse(PinyinUtil.areHomophones('张', '李'));
}

@Test
public void testSimilarChars() {
    assertTrue(PinyinUtil.areSimilarChars('王', '玉'));
    assertTrue(PinyinUtil.areSimilarChars('张', '胀'));
    assertFalse(PinyinUtil.areSimilarChars('王', '李'));
}
```

### 集成测试

1. 准备测试数据（包含同音字、形近字变体）
2. 运行 `test_homophones.py` 脚本
3. 验证匹配结果和分数

## 📝 注意事项

1. **性能影响** - 同音字和形近字匹配会增加查询复杂度，建议合理设置阈值
2. **误报控制** - 较低的阈值可能导致误报，建议生产环境使用 0.6 以上阈值
3. **索引重建** - 修改匹配逻辑后无需重建索引，但需要重启服务
4. **内存占用** - 同音字/形近字映射表会占用一定内存（约 1-2MB）

## 🚀 未来改进

1. **方言支持** - 增加粤语、闽南语等方言的同音字匹配
2. **自定义映射** - 允许用户自定义同音字/形近字映射
3. **机器学习** - 使用 ML 模型动态调整匹配分数
4. **模糊拼音** - 支持模糊拼音（z/zh, c/ch, s/sh）

## 📚 参考资料

- [TinyPinyin](https://github.com/biezhi/TinyPinyin) - 拼音转换库
- [Lucene 官方文档](https://lucene.apache.org/core/9_8_0/core/index.html)
- [FATF 建议](https://www.fatf-gafi.org/publications/fatfrecommendations/documents/fatf-recommendations.html)

---

*最后更新：2026-03-16*
*版本：1.1.0*
