# 从夯到拉排名器 - Docker部署指南

本指南将帮助您使用Docker Compose一键部署"从夯到拉排名器"应用。

## 环境要求

- Docker 19.03+ 
- Docker Compose 1.25+

## 部署步骤

### 1. 克隆仓库

```bash
git clone <仓库地址>
cd rankHangToLa
```

### 2. 构建并启动应用

使用Docker Compose一键构建并启动所有服务：

```bash
docker-compose up -d --build
```

这将启动以下三个服务：
- MySQL数据库 (端口: 3306)
- 后端服务 (端口: 822)
- 前端服务 (端口: 80)

### 3. 访问应用

应用启动后，您可以通过以下地址访问：

```
http://localhost
```

## 服务说明

### 数据库服务 (db)
- MySQL 8.0
- 自动创建数据库 `rank_tool`
- 使用 `src/main/resources/sql/init.sql` 初始化表结构
- 数据持久化存储在 `db_data` 数据卷中

### 后端服务 (backend)
- Spring Boot 应用
- 端口: 822
- 连接到数据库服务
- 文件上传存储在 `upload_data` 数据卷中

### 前端服务 (frontend)
- Vue 3 + TypeScript 应用
- 端口: 80
- 使用 Nginx 提供静态文件服务
- API 请求代理到后端服务

## 环境变量

### 后端服务
- `SPRING_DATASOURCE_URL`: 数据库连接URL
- `SPRING_DATASOURCE_USERNAME`: 数据库用户名
- `SPRING_DATASOURCE_PASSWORD`: 数据库密码
- `FILE_UPLOAD_PATH`: 文件上传路径

### 数据库服务
- `MYSQL_ROOT_PASSWORD`: 数据库root密码
- `MYSQL_DATABASE`: 自动创建的数据库名称

## 数据卷

- `db_data`: 数据库数据持久化
- `upload_data`: 文件上传数据持久化

## 常见问题

### 1. 端口冲突

如果端口被占用，您可以修改 `docker-compose.yml` 文件中的端口映射：

```yaml
# 例如修改前端端口为 8080
frontend:
  ports:
    - "8080:80"
```

### 2. 服务启动失败

查看服务日志以了解失败原因：

```bash
docker-compose logs <服务名称>
# 例如：
docker-compose logs backend
```

### 3. 数据库初始化失败

确保 `src/main/resources/sql/init.sql` 文件存在且格式正确。

## 停止和重启服务

### 停止服务

```bash
docker-compose down
```

### 重启服务

```bash
docker-compose restart
```

### 查看服务状态

```bash
docker-compose ps
```

## 更新应用

1. 拉取最新代码
2. 重新构建并启动服务：

```bash
docker-compose up -d --build
```

## 许可证

MIT
