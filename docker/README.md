# Docker 部署指南

## ⚠️ 权限问题

当前用户未加入 docker 组，有两种解决方案：

### 方案一：使用 sudo（推荐临时使用）

```bash
cd /home/n100/.openclaw/workspace/aml-scanner

# 构建并启动
sudo docker-compose up -d --build

# 查看日志
sudo docker-compose logs -f

# 停止服务
sudo docker-compose down
```

### 方案二：添加用户到 docker 组（推荐长期使用）

```bash
# 添加当前用户到 docker 组
sudo usermod -aG docker $USER

# 重新登录或执行
newgrp docker

# 验证
docker ps
```

## 🚀 部署步骤

### 1. 构建镜像

```bash
cd /home/n100/.openclaw/workspace/aml-scanner

# 使用 sudo
sudo docker-compose build

# 或添加 docker 组后
docker-compose build
```

### 2. 启动服务

```bash
# 后台启动
sudo docker-compose up -d

# 查看运行状态
sudo docker-compose ps
```

### 3. 查看日志

```bash
# 查看所有日志
sudo docker-compose logs -f

# 查看后端日志
sudo docker-compose logs -f backend

# 查看前端日志
sudo docker-compose logs -f frontend
```

### 4. 访问服务

- **前端**: http://localhost:3000
- **后端 API**: http://localhost:8080/api
- **健康检查**: http://localhost:8080/api/blacklist/stats

### 5. 停止服务

```bash
sudo docker-compose down

# 完全清理（包括数据卷）
sudo docker-compose down -v
```

## 📦 镜像信息

| 服务 | 镜像 | 端口 | 说明 |
|------|------|------|------|
| backend | aml-scanner-backend | 8080 | Spring Boot + Lucene |
| frontend | aml-scanner-frontend | 3000:80 | Nginx + Vue 3 |

## 💾 数据持久化

数据保存在 Docker volume `aml-scanner_aml-data` 中：

- Lucene 索引文件
- H2 数据库文件

```bash
# 查看数据卷
sudo docker volume ls

# 查看数据卷详情
sudo docker volume inspect aml-scanner_aml-data
```

## 🔧 常用命令

```bash
# 重启服务
sudo docker-compose restart

# 重启单个服务
sudo docker-compose restart backend

# 进入容器
sudo docker-compose exec backend sh
sudo docker-compose exec frontend sh

# 重新构建并启动
sudo docker-compose up -d --build --force-recreate

# 清理未使用的镜像
sudo docker image prune -a
```

## 🛠️ 故障排查

### 端口被占用

```bash
# 查看端口占用
sudo lsof -i :3000
sudo lsof -i :8080

# 停止占用端口的服务或使用不同端口
```

### 修改端口

编辑 `docker-compose.yml`：

```yaml
services:
  frontend:
    ports:
      - "8080:80"    # 改为其他端口
  backend:
    ports:
      - "8081:8080"  # 改为其他端口
```

### 内存不足

编辑 `docker/Dockerfile.backend`，调整 JVM 参数：

```dockerfile
ENV JAVA_OPTS="-Xms256m -Xmx512m"
```

然后重新构建：

```bash
sudo docker-compose up -d --build
```

## 📊 生产环境建议

1. **使用外部数据库**: 修改为 MySQL/PostgreSQL
2. **配置 HTTPS**: 在 Nginx 中配置 SSL 证书
3. **限制资源**: 在 docker-compose.yml 中添加资源限制
4. **日志轮转**: 配置 Docker 日志轮转策略
5. **健康检查**: 启用健康检查端点监控

---

**部署成功后，访问 http://localhost:3000 开始使用！** 🎉
