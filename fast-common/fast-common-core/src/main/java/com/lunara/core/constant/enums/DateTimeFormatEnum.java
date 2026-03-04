package com.lunara.core.constant.enums;

import com.lunara.core.util.BaseEnum;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author love
 * @since 2025/4/10
 */
@Getter
@RequiredArgsConstructor
public enum DateTimeFormatEnum implements BaseEnum {
    TIMESTAMP("timestamp", "时间戳格式"),
    YYYY_MM_DD("dd", "日期格式"),
    YYYY_MM_DD_HH_MM_SS("ss", "日期时间格式");

    private final String code;
    private final String desc;
}
