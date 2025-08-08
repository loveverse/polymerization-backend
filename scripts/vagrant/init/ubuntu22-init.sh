#!/bin/bash

# 设置 root 密码
set_root_password() {
    # 检查当前 root 密码是否为 root
    if echo "root:root" | chpasswd --check 2>/dev/null; then
        echo "root 密码已为 root，跳过设置。"
        return 
    fi
    echo "root:$1" | chpasswd
    echo "已设置 root 密码为：$1"
}

# 修改 SSH 配置允许密码登录
enable_ssh_password_login() {
    if ! grep -q '^PasswordAuthentication yes' /etc/ssh/sshd_config; then
        echo "已启用 SSH 密码登录"
        # 启用密码认证
        sed -i 's/^#\?PasswordAuthentication no/PasswordAuthentication yes/' /etc/ssh/sshd_config
        # 允许root登录（如果需要）
        sed -i 's/^#\?PermitRootLogin .*/PermitRootLogin yes/' /etc/ssh/sshd_config
        systemctl restart sshd
        return 
    fi
    echo "已启用 SSH 密码登录，跳过修改。"
}

# 写入 wireGuard 配置文件
write_wireguard_config() {
    cat > /etc/wireguard/wg0.conf <<EOF
[Interface]
PrivateKey = uGcQEZWUd+S4tV7ngS4TCGnCZnZcDMF5/bzJlTtSNXQ=
Address = 192.168.155.10/24

[Peer]
PublicKey = Rj4hOL2DM+ezvFLZZwFSB+XuINEGLPRXGcyJBm/RbU8=
AllowedIPs = 192.168.155.0/24
Endpoint = 1.15.42.9:51820
PersistentKeepalive = 25
EOF
    chmod 600 /etc/wireguard/wg0.conf
    echo "已写入 wireGuard 配置到 /etc/wireguard/wg0.conf"
}

# 写入私钥
write_private_key() {
    echo 'uGcQEZWUd+S4tV7ngS4TCGnCZnZcDMF5/bzJlTtSNXQ=' > /etc/wireguard/server_privatekey
    chmod 600 /etc/wireguard/server_privatekey
    echo "已写入私钥到 /etc/wireguard/server_privatekey"
}

# 写入公钥
write_public_key() {
    echo 'cOIT7iSZTnfVRdgP/DCrI/UPfTTdOn46CrWm0TXkewM=' > /etc/wireguard/server_publickey
    chmod 600 /etc/wireguard/server_publickey
    echo "已写入公钥到 /etc/wireguard/server_publickey"
}

# 写入重启脚本
write_restart_sh() {
     cat > /etc/wireguard/restart.sh <<'EOF'
#!/bin/bash
CONFIG_FILE='/etc/wireguard/wg0.conf'
INTERFACE='wg0'
if [ ! -f "$CONFIG_FILE" ]; then
    echo "Error: Config $CONFIG_FILE not found." >&2
    exit 1
fi
echo "Stopping $INTERFACE..."
wg-quick down "$CONFIG_FILE" 2>/dev/null
sleep 1
echo "Starting $INTERFACE..."
if wg-quick up "$CONFIG_FILE"; then
    echo "WireGuard restarted."
    wg show "$INTERFACE"
else
    echo "Error: Failed to start." >&2
    exit 1
fi
EOF
    chmod +x /etc/wireguard/restart.sh
    echo "已写入重启脚本到 /etc/wireguard/restart.sh"
}

# 写入停止脚本
write_stop_sh() {
    cat > /etc/wireguard/stop.sh <<'EOF'
#!/bin/bash
wg-quick down /etc/wireguard/wg0.conf
EOF
    chmod +x /etc/wireguard/stop.sh
    echo "已写入停止脚本到 /etc/wireguard/stop.sh"
}

# 安装并初始化 wireGuard
install_wireguard() {
    if command -v wg &>/dev/null; then
        echo "wireGuard 已安装，跳过安装。"
        return
    fi
    apt-get update
    apt-get install -y wireguard
    echo "已安装 wireGuard"
    if [ ! -d /etc/wireguard ] || [ -z "$(ls -A /etc/wireguard 2>/dev/null)" ]; then
        mkdir -p /etc/wireguard
        echo "创建 /etc/wireguard 目录成功"
        write_wireguard_config
        write_private_key
        write_public_key
        write_restart_sh
        write_stop_sh
    else
        echo "/etc/wireguard 目录已存在，跳过创建"
    fi

}

# 配置 Docker 镜像加速
config_docker_mirror() {
    if [ ! -f /etc/docker/daemon.json ]; then
        echo "配置Docker镜像加速..."
        mkdir -p /etc/docker
        tee /etc/docker/daemon.json > /dev/null <<'EOF'
{
  "registry-mirrors": [
    "https://docker.m.daocloud.io",
    "https://noohub.ru",
    "https://huecker.io",
    "https://dockerhub.timeweb.cloud",
    "https://0c105db5188026850f80c001def654a0.mirror.swr.myhuaweicloud.com",
    "https://5tqw56kt.mirror.aliyuncs.com",
    "https://docker.1panel.live",
    "http://mirrors.ustc.edu.cn/",
    "http://mirror.azure.cn/",
    "https://hub.rat.dev/",
    "https://docker.ckyl.me/",
    "https://docker.chenby.cn",
    "https://docker.hpcloud.cloud",
    "https://docker.m.daocloud.io"
  ]
}
EOF
        systemctl daemon-reload
        systemctl restart docker
    else
        echo "/etc/docker/daemon.json 已存在，跳过配置。"
    fi
}

# 安装 docker
install_docker() {
    if command -v docker &>/dev/null; then
        echo "Docker 已安装，跳过安装。"
        return
    fi
    echo "开始安装 Docker..."
    apt-get update
    apt-get install -y ca-certificates curl gnupg lsb-release

    # 添加 Docker 官方 GPG 密钥
    install -m 0755 -d /etc/apt/keyrings
    curl -fsSL https://download.docker.com/linux/ubuntu/gpg | \
        gpg --dearmor -o /etc/apt/keyrings/docker.gpg
    chmod a+r /etc/apt/keyrings/docker.gpg

    # 添加 Docker 仓库
    echo \
      "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
      $(lsb_release -cs) stable" | tee /etc/apt/sources.list.d/docker.list > /dev/null

    apt-get update

    # 安装 Docker
    apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin


    # 启动并设置开机自启
    systemctl enable docker
    systemctl start docker


    # 验证安装
    if docker --version > /dev/null 2>&1; then
        echo "Docker 安装成功: $(docker --version)"
    else
        echo "Docker 安装失败" >&2
        exit 1
    fi
}


# 主程序入口
main() {
    echo "开始执行初始化脚本"
    set_root_password "$1"
    enable_ssh_password_login
    install_wireguard
    install_docker
    config_docker_mirror
    echo "初始化脚本执行完成"
}

# 执行主程序
main "$1"