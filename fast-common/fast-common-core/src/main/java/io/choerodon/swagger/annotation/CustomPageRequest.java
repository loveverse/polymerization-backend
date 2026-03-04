package io.choerodon.swagger.annotation;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 *
 * @author superlee
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CustomPageRequest {

    Parameters parameters() default @Parameters({
            @Parameter(name = "page", description = "页码", example = "0"),
            @Parameter(name = "size", description = "每页大小", example = "10"),
            @Parameter(name = "sort", description = "排序字段", example = "id,desc")
    });

}
