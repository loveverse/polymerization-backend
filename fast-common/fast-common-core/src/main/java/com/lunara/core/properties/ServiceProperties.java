package com.lunara.core.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Service 属性配置
 *
 * @author bojiangzhou 2019/07/27
 */
@Setter
@Getter
@Component
@RefreshScope
@ConfigurationProperties(prefix = ServiceProperties.PREFIX, ignoreInvalidFields = true)
public class ServiceProperties {

    public static final String PREFIX = "lunara.service";

    private Map<String, Service> service = new HashMap<>();

    @Setter
    @Getter
    public static class Service {
        /**
         * service simple code
         */
        private String name;
        /**
         * service id
         */
        private String code;
        /**
         * service path
         */
        private String path;
        /**
         * service port
         */
        private int port;
        /**
         * service redis database
         */
        private int redisDb;

    }

}
