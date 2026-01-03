# 购物商城管理系统 - 部署与启动解决方案

## 1. 系统环境要求与前提条件

### 1.1 硬件要求
- **开发/测试环境**：CPU ≥ 2核，内存 ≥ 4GB，磁盘空间 ≥ 50GB
- **生产环境**：CPU ≥ 4核，内存 ≥ 8GB，磁盘空间 ≥ 100GB

### 1.2 软件要求
| 组件 | 版本 | 用途 |
|------|------|------|
| JDK | 17+ | 后端Java应用运行环境 |
| Node.js | 16.14.0+ | 前端Vue.js应用构建环境 |
| npm | 7.24.0+ | 前端依赖管理 |
| MySQL | 8.0.33+ | 关系型数据库 |
| Maven | 3.8.6+ | Java项目构建工具 |
| Nginx | 1.20.0+ | 前端静态资源服务与反向代理 |
| Git | 2.30.0+ | 版本控制工具 |

### 1.3 网络要求
- 确保服务器之间网络连通，无防火墙限制
- 前端服务器：开放80/443端口
- 后端服务器：开放8080端口
- 数据库服务器：开放3306端口

### 1.4 安全要求
- 所有服务器应安装最新安全补丁
- 数据库应配置强密码策略
- 生产环境应启用HTTPS
- 定期备份数据库和关键配置文件

## 2. 详细部署步骤与配置

### 2.1 代码获取
```bash
# 克隆代码仓库
git clone <仓库地址>
cd Shopping Mall Management System
```

### 2.2 后端部署

#### 2.2.1 依赖安装
```bash
cd backend
# 安装Maven依赖
mvn clean install -DskipTests
```

#### 2.2.2 配置文件修改
编辑 `backend/src/main/resources/application.properties`：
```properties
# 数据库连接配置
spring.datasource.url=jdbc:mysql://localhost:3306/shopping_mall?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=your-password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# 服务器端口配置
server.port=8080

# MyBatis配置
mybatis.mapper-locations=classpath:mapper/*.xml
mybatis.type-aliases-package=com.example.mallbackend.entity
```

#### 2.2.3 构建与运行
```bash
# 构建JAR包
mvn clean package -DskipTests

# 运行应用（方式一：直接运行）
java -jar target/mallbackend-0.0.1-SNAPSHOT.jar

# 运行应用（方式二：后台运行）
nohup java -jar target/mallbackend-0.0.1-SNAPSHOT.jar > backend.log 2>&1 &
```

### 2.3 前端部署

#### 2.3.1 依赖安装
```bash
cd frontend
# 安装npm依赖
npm install
```

#### 2.3.2 配置文件修改
编辑 `frontend/.env.production`：
```env
# API基础URL
VUE_APP_API_BASE_URL=http://backend-server:8080/api
```

#### 2.3.3 构建与部署
```bash
# 构建生产版本
npm run build

# 部署到Nginx（假设Nginx配置目录为/etc/nginx/conf.d/）
cp -r dist/* /usr/share/nginx/html/
```

#### 2.3.4 Nginx配置
创建 `shopping-mall.conf`：
```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /usr/share/nginx/html;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    # API反向代理
    location /api {
        proxy_pass http://backend-server:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

## 3. 网络配置与安全考量

### 3.1 网络架构
- **前端**：Nginx作为静态资源服务器和反向代理
- **后端**：Spring Boot应用运行在Tomcat容器中
- **数据库**：独立的MySQL服务器，仅允许后端服务器访问

### 3.2 防火墙配置
```bash
# 允许HTTP/HTTPS访问
sudo ufw allow 80
sudo ufw allow 443

# 允许后端API访问
sudo ufw allow 8080/tcp

# 允许数据库访问（仅允许后端服务器）
sudo ufw allow from backend-server-ip to any port 3306
```

### 3.3 安全配置
- **HTTPS配置**：在Nginx中启用SSL证书
- **CORS配置**：在后端Spring Boot中配置跨域资源共享
- **API安全**：实现接口签名验证和请求限流
- **数据加密**：敏感数据加密存储

## 4. 数据库设置与初始化

### 4.1 数据库创建
```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS shopping_mall CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建用户并授权
CREATE USER 'shopping_mall'@'%' IDENTIFIED BY 'your-password';
GRANT ALL PRIVILEGES ON shopping_mall.* TO 'shopping_mall'@'%';
FLUSH PRIVILEGES;
```

### 4.2 数据初始化
```bash
# 执行初始化SQL脚本
mysql -u shopping_mall -p shopping_mall < complete_db_init.sql
```

### 4.3 数据库配置优化
```sql
-- 配置InnoDB缓冲池大小（建议为服务器内存的50-70%）
SET GLOBAL innodb_buffer_pool_size = 4G;

-- 配置查询缓存
SET GLOBAL query_cache_size = 64M;
SET GLOBAL query_cache_type = ON;

-- 配置最大连接数
SET GLOBAL max_connections = 200;
```

## 5. 应用启动顺序与命令

### 5.1 启动顺序
1. 启动数据库服务
2. 启动后端应用
3. 启动Nginx服务

### 5.2 启动命令

#### 5.2.1 数据库启动
```bash
# Linux
 sudo systemctl start mysql

# Windows
 net start MySQL80
```

#### 5.2.2 后端应用启动
```bash
cd backend
nohup java -jar target/mallbackend-0.0.1-SNAPSHOT.jar > backend.log 2>&1 &
```

#### 5.2.3 Nginx启动
```bash
# Linux
sudo systemctl start nginx

# 验证Nginx状态
sudo systemctl status nginx
```

### 5.3 停止命令

#### 5.3.1 后端应用停止
```bash
# 查找进程ID
ps -ef | grep java
# 终止进程
kill -9 <process-id>
```

#### 5.3.2 Nginx停止
```bash
sudo systemctl stop nginx
```

## 6. 部署与启动验证步骤

### 6.1 数据库验证
```bash
# 验证数据库连接
mysql -u shopping_mall -p -e "SELECT DATABASE();"

# 验证表结构
mysql -u shopping_mall -p -e "USE shopping_mall; SHOW TABLES;"

# 验证数据
mysql -u shopping_mall -p -e "USE shopping_mall; SELECT COUNT(*) FROM user; SELECT COUNT(*) FROM product;"
```

### 6.2 后端验证
```bash
# 验证服务是否运行
curl -I http://localhost:8080/api/user/login

# 测试登录接口
curl -X POST -H "Content-Type: application/json" -d '{"username":"user1","password":"123456"}' http://localhost:8080/api/user/login
```

### 6.3 前端验证
- 访问前端地址：http://your-domain.com
- 验证页面加载正常
- 验证登录功能
- 验证商品浏览功能
- 验证购物车功能

### 6.4 端到端验证
1. 用户登录系统
2. 浏览商品列表
3. 将商品添加到购物车
4. 验证购物车中商品是否正确
5. 验证管理员功能（如果是管理员账号）

## 7. 常见问题排查指南

### 7.1 数据库连接失败
**症状**：后端启动失败，日志显示数据库连接错误
**排查步骤**：
1. 检查MySQL服务是否运行
2. 检查数据库连接配置（URL、用户名、密码）
3. 检查数据库用户权限
4. 检查防火墙设置

### 7.2 前端页面无法加载
**症状**：访问前端地址显示404或空白页面
**排查步骤**：
1. 检查Nginx服务是否运行
2. 检查Nginx配置文件
3. 检查前端静态文件是否正确部署
4. 检查浏览器控制台错误信息

### 7.3 购物车添加失败
**症状**：点击"添加到购物车"显示失败提示
**排查步骤**：
1. 检查用户是否已登录
2. 检查商品是否存在且库存充足
3. 检查浏览器控制台网络请求
4. 检查后端日志中的错误信息
5. 验证数据库中user_id和product_id是否存在

### 7.4 500服务器错误
**症状**：API请求返回500错误
**排查步骤**：
1. 检查后端日志中的详细错误信息
2. 验证数据库连接状态
3. 检查SQL语句是否正确
4. 检查外键约束是否满足

## 8. 扩展与性能优化建议

### 8.1 水平扩展
- **前端**：使用Nginx负载均衡，部署多个前端实例
- **后端**：使用Spring Cloud或Kubernetes实现微服务架构
- **数据库**：实现主从复制，读写分离

### 8.2 性能优化

#### 8.2.1 数据库优化
- 创建适当的索引
- 优化SQL查询语句
- 定期清理无用数据
- 配置合理的连接池大小

#### 8.2.2 后端优化
- 使用缓存（如Redis）存储热点数据
- 实现异步处理（如消息队列）
- 优化代码结构，减少不必要的计算
- 使用连接池管理数据库连接

#### 8.2.3 前端优化
- 压缩静态资源
- 实现懒加载
- 使用CDN加速静态资源
- 减少HTTP请求次数

### 8.3 监控与告警
- 使用Prometheus监控系统性能
- 使用Grafana可视化监控数据
- 配置告警规则，及时发现问题

## 9. 监控与维护流程

### 9.1 日常监控
- 监控服务器CPU、内存、磁盘使用率
- 监控数据库连接数、查询响应时间
- 监控应用日志，及时发现错误

### 9.2 定期维护
- 每周备份数据库
- 每月更新系统和应用补丁
- 每季度进行性能评估和优化
- 每年进行安全审计

### 9.3 日志管理
- 配置日志轮换策略
- 使用ELK Stack集中管理日志
- 定期清理过期日志

## 10. 部署失败回滚策略

### 10.1 数据库回滚
```bash
# 使用备份恢复数据库
mysql -u shopping_mall -p shopping_mall < backup.sql
```

### 10.2 后端回滚
```bash
# 停止当前运行的应用
kill -9 <process-id>

# 部署之前的版本
java -jar target/previous-version.jar > backend.log 2>&1 &
```

### 10.3 前端回滚
```bash
# 停止Nginx
sudo systemctl stop nginx

# 恢复之前的静态资源
rm -rf /usr/share/nginx/html/*
cp -r previous-dist/* /usr/share/nginx/html/

# 重启Nginx
sudo systemctl start nginx
```

### 10.4 回滚验证
- 验证数据库数据是否恢复
- 验证后端服务是否正常运行
- 验证前端页面是否正常加载
- 验证核心功能是否正常工作

## 11. 联系方式

如有部署或运行问题，请联系：
- 技术支持：tech-support@example.com
- 紧急联系方式：138-0000-0000

---

**文档版本**：v1.0  
**发布日期**：2025-12-31  
**最后更新**：2025-12-31