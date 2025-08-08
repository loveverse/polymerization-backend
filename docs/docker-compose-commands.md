# 常用 Docker Compose 命令

## 注意事项
- 旧版命令：docker-compose 
- 新版命令：docker compose 

## 启动服务
- **启动所有服务并在后台运行**：
  ```bash
  docker compose up -d
  ```

- **启动所有服务并在前台运行**：
  ```bash
  docker compose up
  ```

## 停止服务
- **停止所有服务**：
  ```bash
  docker compose stop
  ```

- **停止指定服务**：
  ```bash
  docker compose stop <service_name>
  ```

## 重启服务
- **重启所有服务**：
  ```bash
  docker compose restart
  ```

- **重启指定服务**：
  ```bash
  docker compose restart <service_name>
  ```

## 删除服务容器
- **停止并删除所有服务容器以及其关联的卷**：
  ```bash
  docker compose down -v
  ```

## 查看日志
- **查看所有服务日志**：
  ```bash
  docker compose logs
  ```

- **跟踪日志输出**：
  ```bash
  docker compose logs -f
  ```

- **查看指定服务的日志**：
  ```bash
  docker compose logs <service_name>
  ```

## 查看服务状态
- **查看所有服务的状态**：
  ```bash
  docker compose ps
  ```

## 执行命令
- **在指定服务的容器中执行命令**：
  ```bash
  docker compose exec <service_name> <command>
  ```
