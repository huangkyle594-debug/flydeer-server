package com.flydeer.common.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ErrorCodesTest {

    @Test
    void codesAreUniqueFiveDigitValuesExceptSuccess() throws Exception {
        Map<Integer, String> seen = new HashMap<>();
        for (Field field : ErrorCodes.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) || field.getType() != int.class) {
                continue;
            }
            int value = field.getInt(null);
            if (value != ErrorCodes.SUCCESS) {
                assertThat(value).as(field.getName()).isBetween(10000, 99999);
            }
            String previous = seen.put(value, field.getName());
            assertThat(previous)
                    .as("duplicate code %s for %s and %s", value, previous, field.getName())
                    .isNull();
        }
        assertThat(seen).isNotEmpty();
    }
}
