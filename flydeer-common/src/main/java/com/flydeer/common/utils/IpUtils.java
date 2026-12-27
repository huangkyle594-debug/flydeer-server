package com.flydeer.common.utils;

import com.flydeer.common.constants.HttpConstants;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

public class IpUtils {

    public static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR);
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(HttpConstants.FORWARDED_SEPARATOR)[0].trim();
        }
        return request.getRemoteAddr();
    }
}
