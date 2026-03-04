package com.lunara.boot.file;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lunara.boot.file.config.FileInitializeConfig;
import com.lunara.boot.file.feign.FileRemoteService;
import com.lunara.boot.file.properties.BootFileConfigProperties;
import com.lunara.boot.file.properties.OnlyOfficeConfigProperties;
import com.lunara.boot.file.service.OnlyOfficeCacheService;
import com.lunara.boot.file.service.OnlyOfficeService;
import com.lunara.redis.RedisHelper;
import feign.codec.Encoder;
import feign.form.spring.SpringFormEncoder;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 自动装配
 *
 * @author xianzhi.chen@hand-china.com 2019年1月31日上午9:55:49
 */
@Configuration
@EnableFeignClients(basePackageClasses = FileRemoteService.class)
@EnableConfigurationProperties({BootFileConfigProperties.class, OnlyOfficeConfigProperties.class})
public class FileAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(Encoder.class)
    public Encoder feignFormEncoder(ObjectFactory<HttpMessageConverters> messageConverters) {
        return new SpringFormEncoder(new SpringEncoder(messageConverters));
    }

    @Bean
    public FileClient fileClient(FileRemoteService fileRemoteService) {
        return new FileClient(fileRemoteService);
    }

    @Bean
    public OnlyOfficeService onlyOfficeService(OnlyOfficeConfigProperties onlyOfficeConfig, ObjectMapper objectMapper) {
        return new OnlyOfficeService(onlyOfficeConfig, objectMapper);
    }

    @Bean
    public OnlyOfficeClient onlyOfficeClient(FileClient fileClient, OnlyOfficeService onlyOfficeService, OnlyOfficeConfigProperties onlyOfficeConfig, ObjectMapper objectMapper, OnlyOfficeCacheService onlyOfficeCacheService) {
        return new OnlyOfficeClient(fileClient, onlyOfficeService, onlyOfficeConfig, objectMapper, onlyOfficeCacheService);
    }

    @Bean
    public FileInitializeConfig fileInitializeConfig() {
        return new FileInitializeConfig();
    }

    @Bean
    public OnlyOfficeCacheService onlyOfficeCacheService(RedisHelper redisHelper, OnlyOfficeConfigProperties onlyOfficeConfig) {
        return new OnlyOfficeCacheService(redisHelper, onlyOfficeConfig);
    }
}
