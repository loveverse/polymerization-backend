# 常用 Docker 命令

## 容器操作

- **查看所有容器**：
  ```bash
  docker ps -a
  ```

- **以交互方式运行一个新容器**：
  ```bash
  docker run nginx -it bash
  ```

- **停止容器**：
  ```bash
  docker stop <容器名>
  ```

- **启动容器**：
  ```bash
  docker start <容器名>
  ```

- **重启容器**：
  ```bash
  docker restart <容器名>
  ```

- **查看容器资源占用情况**：
  ```bash
  docker stats <容器名>
  ```

- **查看容器日志**：
  ```bash
  docker logs <容器名>
  ```

- **删除指定容器**：
  ```bash
  docker rm <容器名>
  ```

- **强制删除指定容器**：
  ```bash
  docker rm -f <容器名>
  ```

- **后台启动容器**：
  ```bash
  docker run -d --name <容器名> nginx
  ```

- **后台启动容器并暴露端口**：
  ```bash
  docker run -d --name <容器名> -p 80:80 nginx
  ```

- **进入容器内部**：
  ```bash
  docker exec -it <容器名> /bin/bash
  ```

## 镜像操作

- **搜索镜像**：
  ```bash
  docker search <镜像名>
  ```

- **下载指定版本镜像**：
  ```bash
  docker pull <镜像名>:<版本号>
  ```

- **查看所有镜像**：
  ```bash
  docker images
  ```

- **删除指定 ID 的镜像**：
  ```bash
  docker rmi <镜像ID>
  ```

- **删除所有镜像**：
  ```bash
  docker rmi -f $(docker images -q)
  ```

- **提交容器变化打成一个新的镜像**：
  ```bash
  docker commit -m "update index.html" <容器名> <镜像名>:<版本号>
  ```

- **保存镜像为指定文件**：
  ```bash
  docker save -o <镜像文件名>.tar <镜像名>:<版本号>
  ```

- **删除多个镜像**：
  ```bash
  docker rmi <镜像ID1> <镜像ID2> <镜像ID3>
  ```

- **加载镜像**：
  ```bash
  docker load -i <镜像文件名>.tar
  ```

## Docker Hub 操作

- **登录 Docker Hub**：
  ```bash
  docker login
  ```

- **重新给镜像打标签**：
  ```bash
  docker tag <镜像名>:<版本号> <DockerHub用户名>/<镜像名>:<版本号>
  ```

- **推送镜像**：
  ```bash
  docker push <DockerHub用户名>/<镜像名>:<版本号>
  ```

## 数据卷操作

- **查看数据卷**：
  ```bash
  docker volume ls
  ```

- **查看数据卷详情**：
  ```bash
  docker volume inspect <数据卷名>
  ```

- **删除数据卷**：
  ```bash
  docker volume rm <数据卷名>
  ```

- **删除所有数据卷**：
  ```bash
  docker volume rm $(docker volume ls -q)
  ```

## 网络操作

- **查看网络**：
  ```bash
  docker network ls
  ```

- **创建网络**：
  ```bash
  docker network create <网络名>
  ```

- **查看网络详情**：
  ```bash
  docker network inspect <网络名>
  ```

- **删除网络**：
  ```bash
  docker network rm <网络名>
  ```
- **更新端口隐射**：
  ```shell
  docker update --publish-add 40000-45000:40000-45000 <容器名>
  ```