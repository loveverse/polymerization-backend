package com.lunara.keyencrypt.core;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 加密配置属性
 *
 * @author shuangfei.zhu@hand-china.com 2020/06/12 17:07
 */
@Getter
@Setter
@Builder
@ConfigurationProperties(prefix = EncryptProperties.PREFIX)
public class EncryptProperties {
    static final String PREFIX = "lunara.key-encrypt";

    private String secretKey = "A5/vRTuHzZshct28bZSAiw==";
    private String cipherFormat = "=%s=";

}