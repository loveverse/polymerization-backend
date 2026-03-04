package com.lunara.boot.imported.infra.validator.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 自定义校验处理类注解
 *
 * @author shuangfei.zhu@hand-china.com 2018/12/06 20:22
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface ImportValidators {

    ImportValidator[] value();
}
