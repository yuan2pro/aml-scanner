# 项目结构

```
aml-scanner/
├── backend/                          # 后端 Spring Boot 项目
│   ├── pom.xml                       # Maven 配置
│   └── src/main/java/com/aml/scanner/
│       ├── AmlScannerApplication.java    # 启动类
│       ├── config/
│       │   └── CorsConfig.java           # CORS 配置
│       ├── controller/
│       │   └── BlacklistController.java  # REST API 控制器
│       ├── lucene/
│       │   └── LuceneService.java        # Lucene 索引服务
│       ├── model/
│       │   ├── BlacklistEntry.java       # 黑名单实体
│       │   ├── ScanRequest.java          # 扫描请求 DTO
│       │   └── ScanResult.java           # 扫描结果 DTO
│       ├── repository/
│       │   └── BlacklistRepository.java  # 数据访问层
│       ├── util/
│       │   └── PinyinUtil.java           # 拼音工具类
│       └── resources/
│           └── application.yml           # 应用配置
│
├── frontend/                         # 前端 Vue 3 项目
│   ├── package.json                  # NPM 配置
│   ├── vite.config.js                # Vite 配置
│   ├── index.html                    # 入口 HTML
│   ├── nginx.conf                    # Nginx 配置
│   └── src/
│       ├── main.js                   # Vue 入口
│       ├── App.vue                   # 根组件
│       ├── api/
│       │   └── index.js              # API 请求封装
│       ├── router/
│       │   └── index.js              # 路由配置
│       └── views/
│           ├── Home.vue              # 首页
│           ├── BlacklistManage.vue   # 黑名单管理页
│           └── Scan.vue              # 扫描页
│
├── docker/
│   ├── Dockerfile.backend            # 后端 Docker 镜像
│   └── Dockerfile.frontend           # 前端 Docker 镜像
│
├── docker-compose.yml                # Docker Compose 配置
├── README.md                         # 项目说明
└── PROJECT_STRUCTURE.md              # 本文件
```

## 核心模块说明

### 1. LuceneService (核心搜索引擎)

- **索引管理**: 创建、更新、删除 Lucene 索引
- **实时同步**: 数据库变更后立即更新索引
- **多字段搜索**: 支持姓名、拼音、首字母、证件号等多字段
- **评分计算**: 基于 Lucene 的 TF-IDF 算法计算匹配度

### 2. PinyinUtil (拼音转换)

- **中文转拼音**: 将中文姓名转换为拼音
- **首字母提取**: 提取拼音首字母用于快速匹配
- **文本标准化**: 统一转小写、去空格

### 3. BlacklistController (REST API)

- **CRUD 操作**: 黑名单的增删改查
- **扫描接口**: 单次扫描、批量扫描
- **索引管理**: 重建索引、统计信息

### 4. 前端组件

- **Home.vue**: 快速扫描 + 系统统计
- **BlacklistManage.vue**: 黑名单列表 + 添加/编辑
- **Scan.vue**: 专业扫描页面 + 详细说明

## 数据流程

```
用户输入 → 前端验证 → API 请求 → 后端处理
                                    ↓
                            Lucene 索引搜索
                                    ↓
                            评分计算 + 排序
                                    ↓
                            返回匹配结果
```

## 匹配算法

1. **精确匹配**: 姓名字符串完全一致 (权重最高)
2. **拼音匹配**: 中文转拼音后匹配 (支持全拼)
3. **首字母匹配**: 拼音首字母缩写匹配
4. **英文匹配**: 英文名直接匹配
5. **证件号匹配**: 证件号码精确匹配

最终分数 = 各字段匹配分数的加权和
