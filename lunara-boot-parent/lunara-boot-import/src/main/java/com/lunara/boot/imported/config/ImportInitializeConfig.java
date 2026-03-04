package com.lunara.boot.imported.config;

import com.lunara.core.message.MessageAccessor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * 初始化配置
 */
@Component
public class ImportInitializeConfig implements InitializingBean {

    @Override
    public void afterPropertiesSet() {
        // 加入消息文件
        MessageAccessor.addBasenames("classpath:messages/messages_import");
    }
}
