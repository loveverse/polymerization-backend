package com.lunara.core.constant.enums;

import com.lunara.core.util.BaseEnum;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author root
 * @description 登录方式枚举
 * @since 2026/1/8 13:44
 */
@Getter
@RequiredArgsConstructor
public enum LoginTypeEnum implements BaseEnum {
    PWD("PWD", "账号密码登录"),
    SMS("SMS", "验证码登录");

    private final String code;
    private final String desc;
}
