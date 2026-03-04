package com.lunara.redis.handler;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * description
 *
 * @author shuangfei.zhu@hand-china.com 2019/10/23 16:13
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface QueueHandler {

    String value();
}
