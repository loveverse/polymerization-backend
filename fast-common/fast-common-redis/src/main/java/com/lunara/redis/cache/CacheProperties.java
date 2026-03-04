package com.lunara.redis.cache;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * CacheValue 配置
 *
 * @author bojiangzhou 2018/08/08
 */
@Setter
@Getter
@Component
@ConfigurationProperties(prefix = CacheProperties.PREFIX)
public class CacheProperties {

    public static final String PREFIX = "hzero.cache-value";

    /**
     * 启用 CacheValue 功能
     */
    private boolean enable = true;

}
