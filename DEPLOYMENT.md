# 部署指南

## 📋 部署前准备

### 系统要求

- Java 17+
- Node.js 18+
- Maven 3.8+
- Docker 20+ (可选)
- 内存：至少 2GB
- 磁盘：至少 10GB

## 🚀 部署方式

### 方式一：Docker 部署（推荐）

#### 1. 一键启动

```bash
cd aml-scanner
./start.sh
```

#### 2. 手动 Docker 部署

```bash
# 构建镜像
docker-compose build

# 启动服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

#### 3. 数据持久化

Docker 会自动创建 `aml-data` 卷来持久化数据：
- Lucene 索引
- H2 数据库文件

### 方式二：本地部署

#### 1. 后端部署

```bash
cd backend

# 编译
mvn clean package -DskipTests

# 运行
java -jar target/aml-scanner-1.0.0.jar

# 或作为服务运行
nohup java -jar target/aml-scanner-1.0.0.jar > app.log 2>&1 &
```

#### 2. 前端部署

```bash
cd frontend

# 安装依赖
npm install

# 生产构建
npm run build

# 使用 Nginx 部署
# 将 dist 目录内容复制到 Nginx 的 html 目录
cp -r dist/* /usr/share/nginx/html/
```

## 🔧 生产环境配置

### 1. 数据库配置（使用 MySQL）

修改 `backend/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/aml_scanner?useSSL=false&serverTimezone=UTC
    username: aml_user
    password: your_password
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
```

### 2. 安全配置

#### 添加认证

```yaml
# application.yml
security:
  jwt:
    secret: your-secret-key
    expiration: 86400000  # 24 小时
```

#### 配置 CORS

```java
// CorsConfig.java
config.addAllowedOriginPattern("https://your-domain.com");
config.setAllowCredentials(true);
```

### 3. Nginx 配置

```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    # 强制 HTTPS
    return 301 https://$server_name$request_uri;
}

server {
    listen 443 ssl http2;
    server_name your-domain.com;
    
    ssl_certificate /path/to/cert.pem;
    ssl_certificate_key /path/to/key.pem;
    
    root /var/www/aml-scanner;
    index index.html;
    
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
    
    # Gzip 压缩
    gzip on;
    gzip_types text/plain text/css application/json application/javascript;
}
```

### 4. 系统服务配置（Systemd）

创建 `/etc/systemd/system/aml-scanner.service`:

```ini
[Unit]
Description=AML Scanner Service
After=network.target

[Service]
Type=simple
User=aml
WorkingDirectory=/opt/aml-scanner
ExecStart=/usr/bin/java -jar aml-scanner-1.0.0.jar
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

启用服务:

```bash
sudo systemctl enable aml-scanner
sudo systemctl start aml-scanner
sudo systemctl status aml-scanner
```

## 📊 性能优化

### 1. JVM 优化

```bash
java -Xms512m -Xmx2g \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -jar aml-scanner-1.0.0.jar
```

### 2. Lucene 优化

```yaml
aml:
  scanner:
    # 增加 RAM 缓冲区
    ram-buffer-size-mb: 256
    # 合并策略
    merge-factor: 10
```

### 3. 数据库优化

```sql
-- 添加索引
CREATE INDEX idx_name ON blacklist_entries(name);
CREATE INDEX idx_pinyin ON blacklist_entries(name_pinyin);
CREATE INDEX idx_active ON blacklist_entries(active);
```

## 🔍 监控与日志

### 1. 健康检查端点

```bash
curl http://localhost:8080/api/blacklist/stats
```

### 2. 日志配置

```yaml
logging:
  level:
    root: INFO
    com.aml.scanner: DEBUG
  file:
    name: /var/log/aml-scanner/app.log
  logback:
    rollingpolicy:
      max-file-size: 100MB
      max-history: 30
```

### 3. Prometheus 监控（可选）

添加依赖:

```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

访问指标：`http://localhost:8080/actuator/prometheus`

## 🛡️ 安全建议

1. **修改默认密码**: 数据库、管理员账户
2. **启用 HTTPS**: 使用 Let's Encrypt 免费证书
3. **配置防火墙**: 只开放必要端口
4. **定期备份**: 数据库和索引文件
5. **日志审计**: 记录所有扫描操作
6. **限流保护**: 防止 API 滥用

## 📝 故障排查

### 常见问题

#### 1. 端口被占用

```bash
# 查看端口占用
lsof -i :8080
lsof -i :3000

# 杀死进程
kill -9 <PID>
```

#### 2. 内存不足

```bash
# 查看内存使用
free -h

# 调整 JVM 参数
java -Xms256m -Xmx512m -jar ...
```

#### 3. 索引损坏

```bash
# 删除索引目录
rm -rf ./data/lucene_index

# 重启应用，会自动重建
# 或通过 API 重建
curl -X POST http://localhost:8080/api/blacklist/rebuild-index
```

## 📞 技术支持

如遇到问题，请提供以下信息:

1. 操作系统版本
2. Java/Node.js 版本
3. 错误日志
4. 复现步骤

---

**祝部署顺利！** 🎉
