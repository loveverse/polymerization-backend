package com.lunara.boot.platform.code.autoconfigure;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@ConfigurationProperties(prefix = "hzero.code-rule")
public class CodeRuleProperties {
    private long encryptKey = 6618784731978442149L;

    public CodeRuleProperties setEncryptKey(long encryptKey) {
        this.encryptKey = encryptKey;
        return this;
    }
}
