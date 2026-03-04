package com.lunara.core.util;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * @author root
 * @since 2026/1/8 15:25
 */
public class EnumUtils {
    /**
     * 根据code获取枚举值
     */
    public static <T extends Enum<T> & BaseEnum> Optional<T> getByCode(String code, Class<T> enumClass) {
        return Arrays.stream(enumClass.getEnumConstants()).filter(enumItem -> enumItem.getCode().equals(code)).findFirst();
    }

    /**
     * 检查code是否存在于枚举中
     */
    public static <T extends Enum<T> & BaseEnum> boolean containsCode(String code, Class<T> enumClass) {
        return getByCode(code, enumClass).isPresent();
    }

    /**
     * 获取枚举描述
     */
    public static <T extends Enum<T> & BaseEnum> T getDescByCode(String code, Class<T> enumClass) {
        return getByCode(code, enumClass).orElse(null);
    }

    /**
     * 获取所有枚举项
     */
    public static <T extends Enum<T> & BaseEnum> List<T> getAllValues(Class<T> enumClass) {
        return Arrays.asList(enumClass.getEnumConstants());
    }
}
