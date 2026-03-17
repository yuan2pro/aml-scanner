# AML Scanner Docker 部署修复指南

## ⚠️ 当前问题

### 1. Lucene 依赖版本不可用
```
org.apache.lucene:lucene-analyzers-common:jar:9.4.1
```
该版本在 Maven Central 不存在。

**解决方案：**
- 使用 Lucene 9.3.0 或 9.2.0
- 或者暂时移除 Lucene 功能

### 2. Pinyin4j 依赖缺失
```
net.sourceforge.pinyin4j:pinyin4j:2.5.1
```

**解决方案：**
需要在 pom.xml 中添加：
```xml
<dependency>
    <groupId>com.belerweb</groupId>
    <artifactId>pinyin4j</artifactId>
    <version>2.5.1</version>
</dependency>
```

## 🔧 快速修复步骤

### 方案一：使用可用的 Lucene 版本

编辑 `backend/pom.xml`：
```xml
<properties>
    <lucene.version>9.3.0</lucene.version>
</properties>
```

### 方案二：暂时移除 Lucene 功能

1. 注释掉 pom.xml 中所有 Lucene 依赖
2. 注释掉代码中 Lucene 相关导入和使用
3. 重新构建

## 🐳 Docker 构建命令

```bash
cd /home/n100/.openclaw/workspace/aml-scanner

# 清理旧镜像
sudo docker compose down
sudo docker rmi aml-scanner-backend 2>/dev/null || true

# 重新构建
sudo docker compose build --no-cache

# 启动服务
sudo docker compose up -d

# 查看日志
sudo docker compose logs -f
```

## ✅ 验证部署

```bash
# 检查容器状态
sudo docker compose ps

# 测试 API
curl http://localhost:8082/api/blacklist/stats

# 访问前端
# http://localhost:3002
```

## 📝 当前状态

- ✅ Docker Compose 配置正确
- ✅ Dockerfile 配置正确
- ⚠️ Maven 依赖需要修复
- ⏳ 等待依赖修复后重新构建

## 📞 联系支持

如需帮助，请检查：
1. Maven 仓库连接：https://repo.maven.apache.org/maven2
2. Lucene 可用版本：https://search.maven.org/search?q=lucene
3. 项目依赖树：`mvn dependency:tree`

---

**最后更新：** 2026-03-14 18:43
