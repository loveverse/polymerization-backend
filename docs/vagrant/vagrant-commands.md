# 常用 Vagrant 命令

## 实用命令

- **清理无效的虚拟机状态记录**：
  ```bash
  vagrant global-status --prune
  ```

> 注意：删除 box 前需要先执行 destroy 销毁相关虚拟机，再执行 remove 移除 box

## 版本与 Box 管理

- **查看 Vagrant 版本**：
  ```bash
  vagrant --version
  ```

- **查看 Box 列表**：
  ```bash
  vagrant box list
  ```

- **添加 Box**：
  ```bash
  vagrant box add [boxname] [url]
  ```

- **移除 Box**：
  ```bash
  vagrant box remove [boxname]
  ```

- **更新 Box**：
  ```bash
  vagrant box update
  ```

- **打包 Box**：
  ```bash
  vagrant box repackage [name|id] --output [name]
  ```

## 虚拟机初始化与配置

- **初始化，生成 Vagrantfile**：
  ```bash
  vagrant init [name [url]]
  ```

- **校验 Vagrantfile**：
  ```bash
  vagrant validate
  ```

## 虚拟机生命周期管理

- **启动虚拟机**：
  ```bash
  vagrant up [name|id]
  ```

- **关闭虚拟机**：
  ```bash
  vagrant halt [name|id]
  ```

- **重启虚拟机**：
  ```bash
  vagrant reload [name|id]
  ```

- **重新加载配置**：
  ```bash
  vagrant reload --provision
  ```

- **挂起虚拟机**：
  ```bash
  vagrant suspend [name|id]
  ```

- **唤醒挂起的虚拟机**：
  ```bash
  vagrant resume [name|id]
  ```

- **销毁虚拟机**：
  ```bash
  vagrant destroy [name|id]
  ```

## 状态与信息查看

- **查看虚拟机状态**：
  ```bash
  vagrant status [name|id]
  ```

- **查看所有虚拟机状态**：
  ```bash
  vagrant global-status
  ```

- **查看端口映射**：
  ```bash
  vagrant port [name|id]
  ```

## SSH 连接

- **进入虚拟机**：
  ```bash
  vagrant ssh [name|id]
  ```

- **查看 SSH 配置**：
  ```bash
  vagrant ssh-config [name|id]
  ```

## 快照管理

- **查看快照列表**：
  ```bash
  vagrant snapshot list
  ```

- **状态入栈**：
  ```bash
  vagrant snapshot push
  ```

- **状态弹栈**：
  ```bash
  vagrant snapshot pop
  ```

- **保存快照**：
  ```bash
  vagrant snapshot save [vm-name] [NAME]
  ```

- **恢复指定快照**：
  ```bash
  vagrant snapshot restore [vm-name] [NAME]
  ```

- **删除快照**：
  ```bash
  vagrant snapshot delete [vm-name] [NAME]
  ```


