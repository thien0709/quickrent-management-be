package com.bxt.quickrent_management_be.common.utils;

import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;

import java.util.Arrays;
import java.util.stream.Collectors;

public final class EnumUtils {

    private EnumUtils() {
    }

    public static <E extends Enum<E>> E parseOrThrow(Class<E> enumClass, String value, ErrorCode errorCode) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(errorCode,
                    String.format("Giá trị %s không được để trống", enumClass.getSimpleName()));
        }
        try {
            return Enum.valueOf(enumClass, value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            String allowed = Arrays.stream(enumClass.getEnumConstants())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            throw new BusinessException(errorCode,
                    String.format("Giá trị '%s' không hợp lệ cho %s. Giá trị hợp lệ: [%s]",
                            value, enumClass.getSimpleName(), allowed));
        }
    }
}
