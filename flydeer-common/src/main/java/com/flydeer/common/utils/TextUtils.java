package com.flydeer.common.utils;

import com.flydeer.common.constants.HttpConstants;
import java.util.UUID;
import org.springframework.util.StringUtils;

public class TextUtils {

    private static final int HALF_DIVISOR = 2;

    public static String trimText(String text, int length) {
        if (!StringUtils.hasText(text)) {
            return randomText(length / HALF_DIVISOR);
        }
        String trimmed = text.trim();
        return trimmed.length() > length ? trimmed.substring(0, length) : trimmed;
    }

    public static String randomText(int length) {
        return UUID.randomUUID()
                .toString()
                .replace(HttpConstants.HYPHEN, HttpConstants.EMPTY)
                .substring(0, length);
    }
}
