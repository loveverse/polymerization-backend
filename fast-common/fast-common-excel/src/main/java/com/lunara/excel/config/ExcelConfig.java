package com.lunara.excel.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * excel配置类
 *
 * @author shuangfei.zhu@hand-china.com 2020/2/03 11:43
 */
@Data
@Component
@ConfigurationProperties(prefix = ExcelConfig.PREFIX)
public class ExcelConfig {

    private ExcelConfig() {
    }

    static final String PREFIX = "lunara.excel";

    /**
     * 缓存大小
     */
    private Integer cacheSize = 100;

    /**
     * 缓存大小 (字节)
     */
    private Integer bufferSize = 1024;

}
