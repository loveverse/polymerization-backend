# 启用开机自启
systemctl enable wg-quick@wg0

# 立即启动服务
systemctl start wg-quick@wg0

# 停止服务
systemctl stop wg-quick@wg0
    
# 查看服务状态
systemctl status wg-quick@wg0

# 禁用开机自启
systemctl disable wg-quick@wg0

# 重新加载配置（需重启服务）
systemctl restart wg-quick@wg0


# 查看所有接口状态
wg

# 查看特定接口详细信息
wg show wg0
wg show wg0 private-key    # 显示私钥（谨慎）
wg show wg0 public-key     # 显示公钥
wg show wg0 preshared-keys # 显示预共享密钥
wg show wg0 endpoints      # 显示对端端点
wg show wg0 persistent-keepalive # 显示保活设置
wg show wg0 latest-handshakes    # 显示最后握手时间
wg show wg0 transfer       # 显示数据传输统计

# 实时监控（每秒刷新）
watch -n 1 wg

# 生成密钥对
wg genkey | tee privatekey | wg pubkey > publickey
wg genkey | tee privatekey | wg pubkey > publickey && cat privatekey publickey

# 生成预共享密钥
wg genpsk > presharedkey


# 启动接口（自动读取同名配置文件）
wg-quick up wg0

# 停止接口
wg-quick down wg0

# 重启接口
wg-quick down wg0 && wg-quick up wg0
