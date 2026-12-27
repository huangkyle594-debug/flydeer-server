package com.flydeer.common.utils;

import com.flydeer.common.constants.CryptoConstants;
import com.flydeer.common.constants.ErrorMessages;
import com.flydeer.common.constants.PhoneConstants;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import org.springframework.util.StringUtils;

public class PhoneNumberUtils {

    private PhoneNumberUtils() {}

    public static String maskPhone(String phone) {
        if (!StringUtils.hasText(phone) || phone.length() < PhoneConstants.MIN_LENGTH_FOR_MASK) {
            return null;
        }
        return phone.substring(0, PhoneConstants.MASK_PREFIX_LENGTH)
                + PhoneConstants.MASK
                + phone.substring(phone.length() - PhoneConstants.MASK_SUFFIX_LENGTH);
    }

    /**
     * SHA-256 hex (lowercase) of {@code phone + salt}.
     */
    public static String hashPhone(String phone, String salt) {
        if (!StringUtils.hasText(salt)) {
            throw new IllegalStateException(ErrorMessages.PHONE_HASH_SALT_BLANK);
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(CryptoConstants.SHA_256);
            byte[] hash = digest.digest((phone + salt).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(ErrorMessages.SHA256_UNAVAILABLE, e);
        }
    }
}
