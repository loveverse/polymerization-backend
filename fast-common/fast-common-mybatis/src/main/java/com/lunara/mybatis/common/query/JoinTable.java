/**
 * Copyright 2016 www.extdo.com 
 */
package com.lunara.mybatis.common.query;


import jakarta.persistence.criteria.JoinType;

import java.lang.annotation.*;

/**
 * @author njq.niu@hand-china.com
 */
@Repeatable(JoinTables.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface JoinTable {
    
    String name();
    
    Class<?> target();

    
    JoinType type() default JoinType.INNER;
    
    JoinOn[] on() default {};

    boolean joinMultiLanguageTable() default false;
}
