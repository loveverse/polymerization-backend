## 常用命令
- 创建软链接：ln -s /var/lib/docker/volumes /root/volumes
- 解压压缩包到指定目录：tar -zxvf jdk-8u202-linux-x64.tar.gz -C /var/lib/docker/volumes/jenkins-home/_data/
- 查看内存占用：free -m
- 启用端口：ufw allow 10086/tcp
- 查看放行的端口：ss -tuln
- 重启防火墙：systemctl restart ufw
- 启用防火墙：ufw enable
- 列出所有可用命令：compgen -c
- 查看路由信息：ip route