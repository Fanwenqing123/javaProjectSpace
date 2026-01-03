# 商城管理系统Nginx部署方案

## 1. 服务器环境配置要求

### 1.1 操作系统要求
- **推荐系统**：CentOS 7/8、Ubuntu 20.04/22.04 LTS
- **最低配置**：2核CPU、4GB内存、50GB磁盘空间
- **网络要求**：公网IP地址，开放80/443端口

### 1.2 软件环境要求
- **Java**：JDK 17（与后端Spring Boot版本兼容）
- **Nginx**：1.20+（推荐使用稳定版）
- **数据库**：MySQL 8.0+（已在后端配置）

### 1.3 防火墙配置
```bash
# CentOS防火墙配置
sudo firewall-cmd --permanent --add-service=http
sudo firewall-cmd --permanent --add-service=https
sudo firewall-cmd --reload

# Ubuntu防火墙配置
sudo ufw allow 'Nginx Full'
sudo ufw enable
```

## 2. Nginx安装与版本规范

### 2.1 CentOS安装Nginx
```bash
# 添加Nginx官方仓库
sudo rpm -Uvh http://nginx.org/packages/centos/$(rpm -E %{centos_ver})/x86_64/RPMS/nginx-1.22.1-1.el$(rpm -E %{centos_ver}).ngx.x86_64.rpm

# 安装Nginx
sudo yum install -y nginx

# 启动Nginx并设置开机自启
sudo systemctl start nginx
sudo systemctl enable nginx
```

### 2.2 Ubuntu安装Nginx
```bash
# 更新软件包列表
sudo apt update

# 安装Nginx
sudo apt install -y nginx=1.22.1-1~$(lsb_release -cs)

# 启动Nginx并设置开机自启
sudo systemctl start nginx
sudo systemctl enable nginx
```

### 2.3 版本验证
```bash
nginx -v
# 预期输出：nginx version: nginx/1.22.1
```

## 3. 项目部署结构

```
/opt/
├── mall/                      # 项目根目录
│   ├── backend/              # 后端应用目录
│   │   ├── mall-backend-1.0.0.jar  # 后端jar包
│   │   └── application.properties   # 后端配置文件
│   └── frontend/             # 前端应用目录
│       ├── dist/             # 前端构建文件
│       │   ├── index.html
│       │   ├── css/
│       │   └── js/
│       └── nginx.conf        # Nginx配置文件
```

## 4. Nginx配置方案

### 4.1 基础配置文件
创建Nginx配置文件 `/etc/nginx/conf.d/mall.conf`：

```nginx
# 商城管理系统Nginx配置
server {
    listen 80;
    server_name your-domain.com www.your-domain.com;
    charset utf-8;
    root /opt/mall/frontend/dist;
    index index.html;

    # 静态资源配置
    location / {
        try_files $uri $uri/ /index.html;
        expires 30d;
        add_header Cache-Control "public, no-transform";
    }

    # 静态资源缓存策略
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 30d;
        add_header Cache-Control "public, no-transform";
        access_log off;
    }

    # API反向代理配置
    location /api/ {
        proxy_pass http://localhost:8081/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # WebSocket支持（如需要）
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        
        # 超时设置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    # Gzip压缩配置
    gzip on;
    gzip_min_length 1k;
    gzip_buffers 4 16k;
    gzip_http_version 1.1;
    gzip_comp_level 5;
    gzip_types text/plain text/css application/json application/javascript text/xml application/xml application/xml+rss text/javascript;
    gzip_vary on;
    gzip_proxied any;
    gzip_disable "MSIE [1-6]\.";

    # 安全防护设置
    add_header X-Content-Type-Options nosniff;
    add_header X-Frame-Options SAMEORIGIN;
    add_header X-XSS-Protection "1; mode=block";
    add_header Referrer-Policy strict-origin-when-cross-origin;
    add_header Content-Security-Policy "default-src 'self'; script-src 'self' 'unsafe-inline' 'unsafe-eval'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self'";

    # 访问日志配置
    access_log /var/log/nginx/mall-access.log main;
    error_log /var/log/nginx/mall-error.log warn;

    # 错误页面配置
    error_page 404 /404.html;
    error_page 500 502 503 504 /50x.html;
    location = /50x.html {
        root /usr/share/nginx/html;
    }
}
```

### 4.2 SSL证书配置（HTTPS）

#### 4.2.1 使用Let's Encrypt证书
```bash
# 安装Certbot
sudo apt install -y certbot python3-certbot-nginx  # Ubuntu
sudo yum install -y certbot python3-certbot-nginx  # CentOS

# 获取证书
sudo certbot --nginx -d your-domain.com -d www.your-domain.com
```

#### 4.2.2 手动配置SSL
修改Nginx配置文件 `/etc/nginx/conf.d/mall.conf`：

```nginx
# HTTPS配置
server {
    listen 443 ssl http2;
    server_name your-domain.com www.your-domain.com;
    charset utf-8;
    root /opt/mall/frontend/dist;
    index index.html;

    # SSL证书配置
    ssl_certificate /etc/letsencrypt/live/your-domain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/your-domain.com/privkey.pem;
    ssl_trusted_certificate /etc/letsencrypt/live/your-domain.com/chain.pem;

    # SSL优化配置
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers 'ECDHE-ECDSA-AES128-GCM-SHA256:ECDHE-RSA-AES128-GCM-SHA256:ECDHE-ECDSA-AES256-GCM-SHA384:ECDHE-RSA-AES256-GCM-SHA384:ECDHE-ECDSA-CHACHA20-POLY1305:ECDHE-RSA-CHACHA20-POLY1305:DHE-RSA-AES128-GCM-SHA256:DHE-RSA-AES256-GCM-SHA384';
    ssl_prefer_server_ciphers off;
    ssl_session_cache shared:SSL:10m;
    ssl_session_timeout 1d;
    ssl_session_tickets off;
    ssl_stapling on;
    ssl_stapling_verify on;

    # 其他配置与HTTP版本相同
    # ...
}

# HTTP重定向到HTTPS
server {
    listen 80;
    server_name your-domain.com www.your-domain.com;
    return 301 https://$server_name$request_uri;
}
```

### 4.3 负载均衡配置（可选）

如果需要部署多个后端实例，可以配置负载均衡：

```nginx
# 负载均衡配置
upstream mall_backend {
    server localhost:8081 weight=1;
    server localhost:8082 weight=1;
    server localhost:8083 weight=1;
    
    # 健康检查配置
    check interval=3000 rise=2 fall=3 timeout=1000 type=http;
    check_http_send "HEAD /api/products HTTP/1.0\r\nHost: localhost\r\n\r\n";
    check_http_expect_alive http_2xx http_3xx;
}

# API反向代理使用负载均衡
location /api/ {
    proxy_pass http://mall_backend/api/;
    # 其他代理配置...
}
```

## 5. 部署步骤文档

### 5.1 准备工作
1. 确保服务器已安装所需软件（Java、Nginx、MySQL）
2. 确保服务器开放了80/443端口
3. 准备好域名（如使用HTTPS）

### 5.2 后端部署
```bash
# 创建后端应用目录
sudo mkdir -p /opt/mall/backend

# 复制后端jar包到服务器
scp target/mall-backend-1.0.0.jar user@your-server:/opt/mall/backend/

# 创建后端配置文件
sudo vi /opt/mall/backend/application.properties
```

application.properties内容示例：
```properties
# 服务器配置
server.port=8081
server.servlet.context-path=/

# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/mall?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=your-password

# MyBatis配置
mybatis.mapper-locations=classpath:mapper/*.xml
mybatis.type-aliases-package=com.example.mallbackend.entity

# 跨域配置
spring.web.cors.allow-origins=*
spring.web.cors.allow-methods=GET,POST,PUT,DELETE,OPTIONS
spring.web.cors.allow-headers=*
```

### 5.3 前端部署
```bash
# 创建前端应用目录
sudo mkdir -p /opt/mall/frontend

# 构建前端项目（在本地执行）
npm run build

# 复制前端构建文件到服务器
scp -r dist/* user@your-server:/opt/mall/frontend/dist/
```

### 5.4 Nginx配置部署
```bash
# 复制Nginx配置文件到服务器
scp nginx.conf user@your-server:/etc/nginx/conf.d/mall.conf

# 测试Nginx配置
nginx -t

# 重新加载Nginx配置
nginx -s reload
```

### 5.5 启动后端服务
```bash
# 使用systemd管理后端服务
 sudo vi /etc/systemd/system/mall-backend.service
```

mall-backend.service内容：
```ini
[Unit]
Description=Mall Backend Service
After=syslog.target network.target

[Service]
Type=simple
User=root
WorkingDirectory=/opt/mall/backend
ExecStart=/usr/bin/java -jar mall-backend-1.0.0.jar
Restart=on-failure
RestartSec=10s

[Install]
WantedBy=multi-user.target
```

启动后端服务：
```bash
sudo systemctl daemon-reload
sudo systemctl start mall-backend
sudo systemctl enable mall-backend
```

## 6. 验证测试方法

### 6.1 后端服务验证
```bash
# 检查后端服务状态
sudo systemctl status mall-backend

# 测试API接口
curl -X GET http://localhost:8081/api/products
```

### 6.2 前端页面验证
1. 在浏览器中访问：`http://your-domain.com` 或 `https://your-domain.com`
2. 检查页面是否正常加载
3. 测试各项功能是否正常（如商品列表、添加商品等）

### 6.3 Nginx配置验证
```bash
# 检查Nginx状态
sudo systemctl status nginx

# 查看Nginx日志
sudo tail -f /var/log/nginx/mall-access.log
sudo tail -f /var/log/nginx/mall-error.log
```

## 7. 常见问题排查指南

### 7.1 后端服务无法启动
- 检查Java版本是否兼容：`java -version`
- 检查数据库连接配置是否正确
- 查看后端日志：`sudo journalctl -u mall-backend -f`

### 7.2 前端页面无法访问
- 检查Nginx是否运行：`sudo systemctl status nginx`
- 检查Nginx配置是否正确：`nginx -t`
- 检查防火墙设置是否开放80/443端口
- 查看Nginx错误日志：`sudo tail -f /var/log/nginx/mall-error.log`

### 7.3 API接口调用失败
- 检查后端服务是否运行：`sudo systemctl status mall-backend`
- 检查Nginx反向代理配置是否正确
- 检查跨域配置是否正确
- 查看浏览器控制台的网络请求和错误信息

### 7.4 HTTPS证书问题
- 检查证书文件路径是否正确
- 检查证书是否过期：`openssl x509 -in /etc/letsencrypt/live/your-domain.com/fullchain.pem -text -noout | grep Not`
- 确保域名解析正确

### 7.5 性能问题
- 检查服务器资源使用情况：`top` 或 `htop`
- 检查Nginx配置中的缓存和压缩设置
- 考虑使用负载均衡扩展后端服务

## 8. 维护与监控

### 8.1 日志管理
- 定期清理Nginx日志：`sudo logrotate /etc/logrotate.d/nginx`
- 配置日志轮转策略

### 8.2 性能监控
- 使用Nginx自带的status模块监控：
  ```nginx
  location /nginx_status {
      stub_status on;
      access_log off;
      allow 127.0.0.1;
      deny all;
  }
  ```
- 访问 `http://localhost/nginx_status` 查看监控信息

### 8.3 自动备份
配置定期备份脚本，备份数据库和重要配置文件：

```bash
#!/bin/bash
# 数据库备份脚本
date=$(date +%Y%m%d_%H%M%S)
mysqldump -u root -p'your-password' mall > /opt/mall/backup/mall_db_$date.sql

# 压缩备份文件
gzip /opt/mall/backup/mall_db_$date.sql

# 删除7天前的备份文件
find /opt/mall/backup -name "*.gz" -mtime +7 -delete
```

## 9. 附录

### 9.1 Nginx常用命令
```bash
# 启动Nginx
sudo systemctl start nginx

# 停止Nginx
sudo systemctl stop nginx

# 重启Nginx
sudo systemctl restart nginx

# 重新加载配置
sudo nginx -s reload

# 测试配置
sudo nginx -t

# 查看Nginx版本
sudo nginx -v
```

### 9.2 后端服务常用命令
```bash
# 启动后端服务
sudo systemctl start mall-backend

# 停止后端服务
sudo systemctl stop mall-backend

# 重启后端服务
sudo systemctl restart mall-backend

# 查看后端日志
sudo journalctl -u mall-backend -f
```

### 9.3 紧急恢复方案
1. 如果Nginx出现问题，可临时停止Nginx并直接访问后端服务
2. 如果后端服务出现问题，可恢复最近的备份
3. 如果数据库出现问题，可恢复最近的数据库备份

---

**文档版本**：1.0
**创建日期**：2025-12-30
**更新日期**：2025-12-30