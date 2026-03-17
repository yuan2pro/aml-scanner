# AML Scanner 部署状态

## ✅ 已完成

- ✅ Docker Compose 配置
- ✅ Dockerfile 配置（前端 + 后端）
- ✅ 部署脚本创建
- ✅ Lucene 依赖已移除（版本兼容性问题）

## ⚠️ 待修复

### Pinyin4j 依赖问题

**错误信息：**
```
cannot find symbol: class HanyuPinyinFormat
location: package net.sourceforge.pinyin4j.format
```

**原因：**
pinyin4j 2.5.0/2.5.1 版本在 Maven Central 不可用或下载失败。

**解决方案：**

### 方案一：使用替代库（推荐）

使用 `pinyin4j` 的替代库 `com.github.promeg:pinyin4j:2.5.0`

编辑 `backend/pom.xml`：
```xml
<dependency>
    <groupId>com.github.promeg</groupId>
    <artifactId>pinyin4j</artifactId>
    <version>2.5.0</version>
</dependency>
```

### 方案二：暂时移除拼音功能

1. 注释掉 pom.xml 中的 pinyin4j 依赖
2. 注释掉代码中 PinyinUtil 相关引用
3. 重新构建

### 方案三：本地安装依赖

```bash
# 下载 pinyin4j-2.5.0.jar
wget https://sourceforge.net/projects/pinyin4j/files/pinyin4j-2.5.0.jar

# 安装到本地 Maven 仓库
mvn install:install-file \
  -Dfile=pinyin4j-2.5.0.jar \
  -DgroupId=com.belerweb \
  -DartifactId=pinyin4j \
  -Dversion=2.5.1 \
  -Dpackaging=jar
```

## 🐳 Docker 构建命令

```bash
cd /home/n100/.openclaw/workspace/aml-scanner

# 清理
sudo docker compose down
sudo docker rmi aml-scanner-backend 2>/dev/null || true

# 构建
sudo docker compose build

# 启动
sudo docker compose up -d

# 查看日志
sudo docker compose logs -f
```

## 📊 当前状态

| 组件 | 状态 | 说明 |
|------|------|------|
| Docker Compose | ✅ 就绪 | 配置正确 |
| Backend Dockerfile | ✅ 就绪 | 配置正确 |
| Frontend Dockerfile | ✅ 就绪 | 配置正确 |
| Maven 构建 | ⚠️ 失败 | pinyin4j 依赖问题 |
| 网络问题 | ✅ 已解决 | Maven 下载正常 |

## 📝 下一步

1. 修复 pinyin4j 依赖（使用方案一推荐）
2. 重新构建 Docker 镜像
3. 启动服务验证
4. 测试 API 和前端

## 🔗 相关资源

- [pinyin4j GitHub](https://github.com/promeg/pinyin4j)
- [Maven Central](https://search.maven.org/search?q=pinyin4j)
- [Docker Compose 文档](https://docs.docker.com/compose/)

---

**最后更新：** 2026-03-14 18:55
**状态：** 等待 pinyin4j 依赖修复
