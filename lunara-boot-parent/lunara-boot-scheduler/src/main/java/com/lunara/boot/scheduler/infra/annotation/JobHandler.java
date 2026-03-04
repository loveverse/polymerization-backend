package com.lunara.boot.scheduler.infra.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 任务执行类注解
 *
 * @author shuangfei.zhu@hand-china.com 2019/01/16 20:22
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface JobHandler {

    String value();
}