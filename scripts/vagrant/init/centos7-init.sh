#!/bin/bash

# 设置 root 密码
set_root_password() {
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
    else
        echo "已启用 SSH 密码登录，跳过修改。"
    fi
}

# 配置阿里云 YUM 源
set_aliyun_yum_repo() {
    if ! grep -q 'mirrors.aliyun.com' /etc/yum.repos.d/CentOS-Base.repo; then
        echo "替换为阿里云YUM源..."
        sudo cp /etc/yum.repos.d/CentOS-Base.repo /etc/yum.repos.d/CentOS-Base.repo.bak
        sudo curl -o /etc/yum.repos.d/CentOS-Base.repo http://mirrors.aliyun.com/repo/Centos-7.repo
        sudo yum clean all
        sudo yum makecache
    else
        echo "YUM源已为阿里云，跳过替换。"
    fi
}

# 安装 DNF
install_dnf() {
    if ! command -v dnf &>/dev/null; then
        echo "安装DNF..."
        sudo yum install -y dnf
        sudo dnf -y install dnf-plugins-core
    else
        echo "DNF 已安装，跳过。"
    fi
}

# 配置 Docker 仓库
config_docker_repo() {
    if [ ! -f /etc/yum.repos.d/docker-ce.repo ]; then
        echo "配置Docker阿里云源..."
        sudo dnf config-manager --add-repo https://mirrors.aliyun.com/docker-ce/linux/centos/docker-ce.repo
    else
        echo "Docker 仓库已配置，跳过。"
    fi
}

# 安装 Docker
install_docker() {
    if ! command -v docker &>/dev/null; then
        echo "安装Docker..."
        sudo dnf install -y docker-ce docker-ce-cli containerd.io
        sudo systemctl enable --now docker
    else
        echo "Docker 已安装，跳过。"
    fi
}

# 配置 Docker 镜像加速
config_docker_mirror() {
    if [ ! -f /etc/docker/daemon.json ]; then
        echo "配置Docker镜像加速..."
        sudo mkdir -p /etc/docker
        sudo tee /etc/docker/daemon.json > /dev/null <<'EOF'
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
        sudo systemctl daemon-reload
        sudo systemctl restart docker
    else
        echo "/etc/docker/daemon.json 已存在，跳过配置。"
    fi
}

# 执行初始化
main() {
  	echo "开始执行初始化脚本"
    set_root_password "$1"
    enable_ssh_password_login
    set_aliyun_yum_repo
    install_dnf
    config_docker_repo
    install_docker
    config_docker_mirror
    echo "初始化脚本执行完成"
}

main "$1"
