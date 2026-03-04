package com.lunara.core.constant.enums;

import com.lunara.core.util.BaseEnum;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author root
 * @description 字典类型枚举
 * @since 2026/1/8 11:31
 */
@Getter
@RequiredArgsConstructor
public enum DictTypeEnum implements BaseEnum {
    SYSTEM("0", "系统内置（不可修改）"),
    BIZ("1", "业务类");

    private final String code;
    private final String desc;
}
