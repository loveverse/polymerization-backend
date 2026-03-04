package com.lunara.excel.entity;

import lombok.Data;
import lombok.Getter;

/**
 * description
 *
 * @author shuangfei.zhu@hand-china.com 2020/02/04 10:48
 */
@Data
public class Column {

    /**
     * 字符串
     */
    public static final String STRING = "String";
    /**
     * 整数
     */
    public static final String LONG = "Long";
    /**
     * 浮点数
     */
    public static final String DECIMAL = "Decimal";
    /**
     * 日期
     */
    public static final String DATE = "Date";
    /**
     * 序列
     */
    public static final String SEQUENCE = "Sequence";

    private String name;
    private Integer index;
    private String format;
    private String columnType;
}
