#!/bin/bash

# 开放指定端口
open_ports() {
    echo "开放端口 10086 和 51820..."

    # 使用 ufw 开放端口（Ubuntu系统）
    if command -v ufw &> /dev/null; then
        ufw allow 10086
        ufw allow 51820/udp
        ufw allow 7001
        ufw reload
        echo "已使用 ufw 开放端口"
    # 使用 firewall-cmd 开放端口（CentOS/RHEL系统）
    elif command -v firewall-cmd &> /dev/null; then
        firewall-cmd --permanent --add-port=10086/tcp
        firewall-cmd --permanent --add-port=51820/udp
        firewall-cmd --permanent --add-port=7001
        firewall-cmd --reload
        echo "已使用 firewalld 开放端口"
    # 使用 iptables 开放端口
    elif command -v iptables &> /dev/null; then
        iptables -A INPUT -p tcp --dport 10086 -j ACCEPT
        iptables -A INPUT -p udp --dport 51820 -j ACCEPT
        iptables -A INPUT -p tcp --dport 7001 -j ACCEPT
        # 保存 iptables 规则
        if command -v iptables-save &> /dev/null; then
            iptables-save > /etc/iptables/rules.v4 2>/dev/null || echo "iptables规则已应用，但未能保存"
        fi
        echo "已使用 iptables 开放端口"
    else
        echo "警告：未找到支持的防火墙工具，无法自动开放端口"
    fi

}



# 安装 nginx
install_nginx() {
    if nginx -v > /dev/null 2>&1; then
        echo "Nginx 已安装，跳过安装。"
        return
    fi

    echo "开始安装 Nginx..."
    apt-get update
    apt-get install -y nginx

    # 启动并设置开机自启
    systemctl enable nginx
    systemctl start nginx

    # 验证安装
    if nginx -v > /dev/null 2>&1; then
        echo "Nginx 安装成功: $(nginx -v 2>&1)"
    else
        echo "Nginx 安装失败" >&2
        exit 1
    fi
}

# 安装 WireGuard Dashboard
install_wireguard_dashboard() {
    echo "开始安装 WireGuard Dashboard..."

    # 更新包管理器并安装依赖
    apt-get update -y
    apt install wireguard-tools net-tools --no-install-recommends -y

    # 克隆 WGDashboard 仓库
    if [ ! -d "./WGDashboard" ]; then
        git clone https://github.com/WGDashboard/WGDashboard.git
    else
        echo "WGDashboard 目录已存在，跳过克隆。"
    fi

    # 进入目录并安装
    cd ./WGDashboard/src
    chmod +x ./wgd.sh
    ./wgd.sh install

    # 配置 IP 转发
    echo "net.ipv4.ip_forward=1" >> /etc/sysctl.conf
    sysctl -p /etc/sysctl.conf

    echo "WireGuard Dashboard 安装完成"
}

# 主程序入口
main() {
    echo "开始执行初始化脚本"
    install_nginx
    install_wireguard_dashboard

    echo "初始化脚本执行完成"
}

# 执行主程序
main "$1"