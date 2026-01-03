# 商城管理系统Nginx简单部署指南

## 1. 配置文件说明

已创建基础Nginx配置文件 `nginx.conf`，包含以下核心功能：
- 监听80端口
- 提供前端静态资源服务
- API请求反向代理到后端服务
- 解决单页应用(SPA)路由问题
- 基本的错误页面配置

## 2. 部署步骤

### 2.1 准备工作
1. 确保已安装Nginx（版本1.18+）
2. 确保后端服务运行在 `http://localhost:8081`
3. 确保前端构建文件已放置在 `/opt/mall/frontend/dist` 目录

### 2.2 部署Nginx配置

#### 2.2.1 复制配置文件
```bash
# 复制配置文件到Nginx配置目录
sudo cp nginx.conf /etc/nginx/nginx.conf
```

#### 2.2.2 创建前端目录
```bash
# 创建前端静态资源目录
sudo mkdir -p /opt/mall/frontend/dist

# 复制前端构建文件到该目录
# 假设前端构建文件在当前目录的frontend/dist下
sudo cp -r frontend/dist/* /opt/mall/frontend/dist/
```

#### 2.2.3 测试配置
```bash
# 测试Nginx配置是否正确
sudo nginx -t
```

#### 2.2.4 启动/重启Nginx
```bash
# 启动Nginx服务
sudo systemctl start nginx

# 或重启Nginx服务
sudo systemctl restart nginx
```

## 3. 验证部署

### 3.1 访问前端页面
在浏览器中访问：`http://localhost`
- 应该能看到商城管理系统的首页
- 测试页面导航和基本功能

### 3.2 验证API连接
- 在浏览器中打开开发者工具（F12）
- 检查网络请求
- 确认API请求（如`/api/products`）能正常返回数据

### 3.3 检查Nginx状态
```bash
# 检查Nginx服务状态
sudo systemctl status nginx

# 查看Nginx日志
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

## 4. 注意事项

1. **端口占用**：确保80端口未被其他服务占用
2. **后端地址**：如果后端服务运行在不同地址或端口，请修改配置文件中的 `proxy_pass` 地址
3. **静态资源路径**：确保前端构建文件路径与配置文件中的 `root` 配置一致
4. **权限问题**：确保Nginx用户（通常是`nginx`）对前端资源目录有读取权限

## 5. 常用命令

```bash
# 查看Nginx版本
nginx -v

# 停止Nginx服务
sudo systemctl stop nginx

# 重新加载Nginx配置（不重启服务）
sudo nginx -s reload
```

## 6. 简单故障排查

### 6.1 页面无法访问
- 检查Nginx是否运行：`sudo systemctl status nginx`
- 检查80端口是否开放：`sudo netstat -tuln | grep 80`
- 查看错误日志：`sudo tail -f /var/log/nginx/error.log`

### 6.2 API请求失败
- 检查后端服务是否运行：`curl http://localhost:8081/api/products`
- 检查Nginx反向代理配置是否正确
- 查看访问日志：`sudo tail -f /var/log/nginx/access.log`

---

**配置文件路径**：`/etc/nginx/nginx.conf`
**前端资源路径**：`/opt/mall/frontend/dist`
**后端API地址**：`http://localhost:8081/api/`