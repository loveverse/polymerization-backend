package com.lunara.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@EnableDiscoveryClient
@SpringBootApplication
@EnableResourceServer
@EnableWebSecurity
//@EnableTransactionManagement(proxyTargetClass = true)
@MapperScan(value = {"com.gitee.sunchenbin.mybatis.actable.dao.*", "com.lunara.auth.mapper"})
// 扫描Actable包，不手动指定包会找不到
@ComponentScan(basePackages = {"com.gitee.sunchenbin.mybatis.actable.manager.*", "com.lunara.auth.*"})
public class PlatformServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlatformServiceApplication.class, args);
    }

}
