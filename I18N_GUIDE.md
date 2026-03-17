# 多语言支持指南 / I18n Support Guide

## 当前状态

✅ 已完成：
- i18n 基础配置
- 简体中文、英文、繁体中文翻译
- 语言切换器

📝 待完成：
- 所有页面的文本替换为 i18n key
- Scan.vue 批量扫描页面多语言
- BlacklistManage.vue 黑名单管理页面多语言

## 使用方法

### 1. 切换语言

点击右上角语言选择器，选择：
- 🇨🇳 简体中文
- 🇺🇸 English  
- 🇹🇼 繁體中文

### 2. 添加新的翻译

编辑 `src/i18n.js`，添加对应的翻译 key。

### 3. 在组件中使用

```vue
<template>
  <div>
    <h1>{{ $t('home.title') }}</h1>
    <el-button>{{ $t('common.submit') }}</el-button>
  </div>
</template>
```

## 翻译文件结构

```javascript
{
  zh: {
    common: { ... },      // 通用词汇
    nav: { ... },         // 导航菜单
    home: { ... },        // 首页
    blacklist: { ... },   // 黑名单管理
    batchScan: { ... },   // 批量扫描
    validation: { ... }   // 表单验证
  },
  en: { ... },            // 英文
  'zh-TW': { ... }        // 繁体中文
}
```

## 下一步

1. 替换所有页面的硬编码文本
2. 添加缺失的翻译 key
3. 测试所有页面的多语言显示
4. 优化翻译质量

## 贡献翻译

欢迎提交 PR 改进翻译质量！
