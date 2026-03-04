package com.lunara.iam.autoconfigure;

import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 启用 HZero Iam 服务扫描
 *
 * @author bojiangzhou 2018/10/25
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(IamAutoConfiguration.class)
public @interface EnableHZeroIam {

}
