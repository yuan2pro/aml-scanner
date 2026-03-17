# AML Scanner - 反洗钱名单扫描系统

基于 Lucene 的反洗钱黑名单扫描系统，支持中文、英文、拼音等多种匹配方式。

## 功能特性

- ✅ **多种匹配方式**：中文姓名、英文名、拼音、首字母、证件号
- ✅ **智能匹配**：精确匹配、前缀匹配、拼音匹配
- ✅ **批量扫描**：支持 Excel 导入批量扫描
- ✅ **结果导出**：扫描结果可导出为 Excel
- ✅ **移动端适配**：完美支持手机和平板访问
- ✅ **多语言支持**：中文、英文界面

## 技术栈

### 后端
- Java 17
- Spring Boot 3.2.0
- Lucene 9.8.0
- H2 Database

### 前端
- Vue 3
- Element Plus
- Vite
- XLSX (Excel 处理)

## 快速开始

### Docker 部署（推荐）

```bash
# 克隆项目
git clone <repository-url>
cd aml-scanner

# 启动服务
docker compose up -d

# 访问系统
# http://localhost:3002
```

### 本地开发

#### 后端
```bash
cd backend
mvn spring-boot:run
```

#### 前端
```bash
cd frontend
npm install
npm run dev
```

## 项目结构

```
aml-scanner/
├── backend/              # 后端代码
│   ├── src/
│   │   └── main/java/com/aml/scanner/
│   │       ├── controller/    # 控制器
│   │       ├── lucene/        # Lucene 搜索
│   │       ├── model/         # 数据模型
│   │       ├── repository/    # 数据访问
│   │       └── util/          # 工具类
│   └── pom.xml
├── frontend/             # 前端代码
│   ├── src/
│   │   └── views/       # 页面组件
│   └── package.json
├── docker-compose.yml    # Docker 编排
└── README.md
```

## API 接口

### 扫描接口
```
POST /api/blacklist/scan
Content-Type: application/json

{
  "name": "张三",
  "nameEn": "Zhang San",
  "idNumber": "110101199001011234",
  "threshold": 0.6
}
```

### 黑名单管理
```
GET    /api/blacklist          # 获取所有
POST   /api/blacklist          # 添加
PUT    /api/blacklist/{id}     # 更新
DELETE /api/blacklist/{id}     # 删除
```

## 匹配规则

| 输入类型 | 匹配字段 | 说明 |
|---------|---------|------|
| 中文姓名 | name | 精确匹配 |
| 拼音 | namePinyin | 前缀匹配 |
| 首字母 | nameInitials | 前缀匹配 |
| 英文名 | nameEn | 精确匹配 |
| 证件号 | idNumber | 精确匹配 |

## 移动端优化

- 响应式布局
- 触摸友好的按钮大小
- 优化的表单布局
- 卡片式数据展示

## 开发说明

### 添加新字段

1. 修改 `BlacklistEntry.java` 添加字段
2. 修改 `LuceneService.java` 添加索引
3. 修改前端组件显示字段

### 调整匹配算法

修改 `LuceneService.java` 中的 `scan()` 方法

## License

MIT
