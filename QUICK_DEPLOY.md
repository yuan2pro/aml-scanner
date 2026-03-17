# 快速部署 - 复制粘贴即可

## 🚀 一键部署命令

```bash
# 1. 进入项目目录
cd /home/n100/.openclaw/workspace/aml-scanner

# 2. 使用 sudo 构建并启动（首次）
sudo docker-compose up -d --build

# 3. 查看部署状态
sudo docker-compose ps

# 4. 查看日志
sudo docker-compose logs -f
```

## 📱 访问地址

部署成功后访问：

- **前端界面**: http://localhost:3000
- **后端 API**: http://localhost:8080/api
- **健康检查**: http://localhost:8080/api/blacklist/stats

## 🛑 停止服务

```bash
sudo docker-compose down
```

## 🔄 重新部署

```bash
sudo docker-compose down
sudo docker-compose up -d --build --force-recreate
```

## 📊 查看资源使用

```bash
# 查看容器资源
sudo docker stats

# 查看日志
sudo docker-compose logs backend
sudo docker-compose logs frontend
```

## 💡 如果不想每次都用 sudo

```bash
# 添加用户到 docker 组
sudo usermod -aG docker $USER

# 重新登录或执行
newgrp docker

# 验证（不再需要 sudo）
docker ps
```

## ⚠️ 常见问题

### 端口被占用

如果 3000 或 8080 端口被占用，编辑 `docker-compose.yml` 修改端口映射：

```yaml
ports:
  - "8081:80"    # 前端改用 8081 端口
  - "8082:8080"  # 后端改用 8082 端口
```

### 内存不足

后端默认使用 256MB-512MB 内存，如需调整，编辑 `docker-compose.yml`：

```yaml
environment:
  - JAVA_OPTS=-Xms512m -Xmx1g  # 增加到 1GB
```

---

**部署完成后，打开浏览器访问 http://localhost:3000 即可开始使用！** 🎉
