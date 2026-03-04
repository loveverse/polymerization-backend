## 测试环境

- 使用电脑主机安装vm ware和vagrant，安装centos7和ubuntu版本
- 下载vagrant:`https://developer.hashicorp.com/vagrant/install?product_intent=vagrant` 下载社区版，AMD64(
  代表64位操作系统)
  ，I686(32位操作系统)，根据系统架构下载，查看系统命令 `wmic os get osarchitecture`
- 使用vm ware 需要下载 `vagrant-vmware-utility` 插件和 `vagrant plugin install vagrant-vmware-desktop` 支持。
- 下载系统镜像资源，官方镜像： `https://portal.cloud.hashicorp.com/vagrant/discover` ;
- 中科大镜像： `https://mirrors.tuna.tsinghua.edu.cn/`
- 因为使用的是vm ware，所以选择不同虚拟化技术，vmware对应的是 `VMwareFusion` 所以镜像链接使用
- `https://mirrors.ustc.edu.cn/centos-cloud/centos/7/vagrant/x86_64/images/CentOS-7-x86_64-Vagrant-2004_01.VMwareFusion.box`
- ubuntu镜像： `https://portal.cloud.hashicorp.com/vagrant/discover/generic/ubuntu2204`
- 1.将镜像下载到本地安装
- `vagrant box add [box名称] [本地镜像文件路径]`:路径不能有中文
- `vagrant box list`:查看是否安装成功
- 使用 `vagrant init centos7:box名字` 初始化
- 使用 Window + R cmd打开用户默认位置，使用 `vagrant init` 生成默认配置 `Vagrantfile`
- vagrant 在不同目录启动会创建多个独立的vm实例，Vagrant 的 box 是一个基础镜像模板，而每次 vagrant up 会根据这个模板创建一个独立的
  VirtualBox VM 实例
- private_network:只允许宿主机和虚拟机通信，外部设备无法访问(如同一局域网内的手机或其他电脑)。
- public_network:直接连接到宿主机的物理网络（局域网）,虚拟机可以被局域网内的其他设备访问
- 使用 `ipconfig` 查看 以太网适配器 `VMware Network Adapter VMnet1` 我的是 ` 192.168.36.1` 只要前面两段相同，后面两段随意填写固定ip
- 如果没有正确分配ip，可以看看系统服务 `VMware DHCP Service` 和 `VMware NAT Service` 是否启动
- 连接ssh后更换yum源
- `cp /etc/yum.repos.d/CentOS-Base.repo /etc/yum.repos.d/CentOS-Base.repo.bak`
- 更换阿里云： `curl -o /etc/yum.repos.d/CentOS-Base.repo http://mirrors.aliyun.com/repo/Centos-7.repo`
    - ```shell
  sudo yum clean all
  sudo yum makecache
  yum repolist
  yum install dnf
  sudo dnf -y install dnf-plugins-core
  设置存储库(使用阿里镜像源)
  dnf config-manager --add-repo https://mirrors.aliyun.com/docker-ce/linux/centos/docker-ce.repo
  设置dokcer服务开机自启，同时会立即启动
  systemctl enable --now docker
  创建目录
  mkdir -p /etc/docker
  sudo tee /etc/docker/daemon.json <<-'EOF'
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
  docker pull docker.1ms.run/nginx:latest nginx:latest
- ```

# 查看Spring Cloud Alibaba版本

https://github.com/alibaba/spring-cloud-alibaba/wiki/%E7%89%88%E6%9C%AC%E8%AF%B4%E6%98%8E

# 聚合多应用

## 网关（30010）

## oss存储（30011）

## 认证授权（30012）

## 壁纸网站（30013）

## docker安装nginx

1. `docker pull nginx:latest`:拉取最新版本nginx镜像
2. 在系统中创建挂载的配置文件 `mkdir -p /home/nginx/{conf,logs,html}`或`mkdir -p ~/nginx/{conf,logs,html}`,root用户~
   为root，普通用户一般为home

## ubuntu首次进入使用sudo passwd 设置root密码

## 生成文件注释

Editor -> File and Code Templates

```java
/**
 * @author ${USER}
 * @since ${DATE} ${TIME}
 */
```

## spring security

使用spring security+Redis实现身份认证和权限鉴定【你们项目中怎么使用spring security来实现认证和授权的?】

1. 客户端提交用户名和密码给登录接口
2. 登录接口获取得到用户名和密码，封装成 authentication 对象
   自定义登录接口:登录接口获取得到用户名和密码，封装成Authentication对象
   调用ProviderManager的方法进行认证，如果认证通过生成jwt
   把用户信息(登录用户信息和权限信息)存入redis中
3. 调用AuthenticationManager里面的authenticate()方法进行身份认证
4. 调用DaoAuthenticationProvider里面的authenticate()力法进行身份认证
5. 调用自定义UserDetailsService接口的实现类的loadUserByUsername()方法查询用户相关信息
   5.1 调用Mapper层根据用户名查询对应的用户信息及其权限信息
   5.2 把用户信息及其权限信息封装成UserDetails对象白定义类实现UserDetailsService接口:
   重写loadUserByUsername(), 在这个方法中去查询数据库，获取用户信息和用户权限信息
6. 返回UserDetails对象
7. 通过PasswordEncoder对比UserDetails对象和Authentication对象中的密码
8. 如果密码正确，把UserDetails对象里面的权限设置到authentication对象(用户信息和权限信息)
9. 返回authentication对象
10. 如果认证通过，使用userid生成一个jwt，把jwt令牌响应给前端，然后把登录成功的用户对象放到Redis，key是用户id，value是用户对象
11. 前端发送请求都携带Token
12. 定义正jwt认证过滤器，获取Token，解析Token，得到userid，根据userId查询Redis得到用户相关信息，把用户相关信息放到securityContext上下文对象中

关注点:2、5、12

# spring security 学习

https://www.cnblogs.com/lvlaotou/p/18114025#_caption_0

## nacos配置需要新建命名空间

properties 乱码 -> File Encodings

现在我需要做一个扫码点餐的sass多租户系统，请使用java 17、SpringBoot、SpringSecurity、oauth、MyBatis-Plus、MySQL5.7实现，
系统分为三个端：

- 平台管理端
    - 租户管理
        - 租户列表
        - 租户入驻管理
        - 租户套餐管理
        - 租户域名管理
        - 租户日志
    - 系统配置
        - 基础配置
        - 接口管理
        - 模板管理
        -
- 商家后台端
- 小程序端
  ，用于开通商户、创建多租户、字典、菜单，权限分配等，商家端：用户商户管理自己的员工、菜单权限、和小程序端。系统架构采用微服务、共享数据库和共享数据表的多租户设计。
  使用java
  springboot3.2.8 mysql8 oauth2实现，同时该系统要支持其他服务的扩展，比如后面需要增加壁纸服务，可以继续扩展，且要支持第三方单点登录，帮我设计微服务划分和数据库划分。服务不用拆的太多

你是一个资深架构师，请你帮我设计并实现一个扫码点餐的Sass多租户系统。 技术栈：Java17、SpringBoot2.7.18、SpringSecurity5.7.11、Oauth2、MyBatis-Plus、MySQL5.7、Mystruct等技术。 租户模式：共享数据库和共享数据表的租户体系。
系统设计：微服务DDD领域驱动模式和CQRS职责分离。 需要实现的内容：平台管理端、商家后台端和小程序端。
服务拆分：auth-service（通用鉴权服务）、platform-service（平台服务）、merchant-service（商家服务）等
上面是我想到的一些服务，如果还有其他你可以进行补充和优化。帮我实现一个企业版多租户的auth-service鉴权，要具体且完整的实现，且尽量不要很多冗余的dto，要考虑通用性，不要demo案例


你是一个资深架构师，请你使用Java17 SpringBoot3.2.8 MySQL8 OAuh2 SpringSecurity6.x JWT Spring Authorization Server 
实现一个企业级通用的鉴权服务auth-service，要支持多租户功能，并支持第三方单点登录,不要Demo案例,需要完整可运行的代码
你需要有自己的理解,并深度思考通用的代码,并进行优化
我目前目录结构为
- fast-common
  - fast-common-core
  - fast-common-dependencies
  - fast-common-mybatis
  - fast-common-redis
  - fast-common-security
- services
  - auth-service
## jenkins更换ip导致加载慢
manage jenkins > system 更换 location 即可

## 快速创建资源文件
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports