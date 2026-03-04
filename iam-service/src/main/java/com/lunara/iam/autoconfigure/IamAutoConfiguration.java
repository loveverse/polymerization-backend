package com.lunara.iam.autoconfigure;

import com.lunara.core.jackson.annotation.EnableObjectMapper;
import com.lunara.core.util.CommonExecutor;
import io.choerodon.resource.annoation.EnableChoerodonResourceServer;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * IAM 自动化配置
 *
 * @author bojiangzhou 2018/10/25
 */
@ComponentScan(value = {
    "com.lunara.iam.api",
    "com.lunara.iam.app",
    "com.lunara.iam.config",
    "com.lunara.iam.domain",
    "com.lunara.iam.infra",
})
// FIXME 未解决
@EnableFeignClients({"com.lunara.iam", /*"com.lunara.boot.imported"*/})
@EnableAsync
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
@Configuration
@EnableChoerodonResourceServer
@EnableObjectMapper
public class IamAutoConfiguration {

    @Bean
    @Qualifier("LdapExecutor")
    public ThreadPoolExecutor ldapExecutor() {
        int coreSize = CommonExecutor.getCpuProcessors();
        return CommonExecutor.buildThreadFirstExecutor(2, coreSize * 4, 10, TimeUnit.MINUTES, 1 << 15, "LdapExecutor");
    }

    /**
     * 通用线程池
     */
    @Bean(name = "IamCommonAsyncTaskExecutor")
    @Qualifier("IamCommonAsyncTaskExecutor")
    public ThreadPoolExecutor iamCommonAsyncTaskExecutor() {
        return CommonExecutor.buildThreadFirstExecutor("IamExecutor");
    }

}
