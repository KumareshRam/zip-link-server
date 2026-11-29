package io.ziplink.url_shortener.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShortCodeTest {
    @Test
    void encodesAndDecodesPositiveIds() {
        for (long id : new long[]{1, 61, 62, 3_844, Long.MAX_VALUE}) {
            assertEquals(id, ShortCode.decode(ShortCode.encode(id)));
        }
    }

    @Test
    void rejectsNonPositiveIds() {
        assertThrows(IllegalArgumentException.class, () -> ShortCode.encode(0));
        assertThrows(IllegalArgumentException.class, () -> ShortCode.encode(-1));
    }

    @Test
    void rejectsInvalidOrOverflowingCodes() {
        assertThrows(IllegalArgumentException.class, () -> ShortCode.decode(null));
        assertThrows(IllegalArgumentException.class, () -> ShortCode.decode(" "));
        assertThrows(IllegalArgumentException.class, () -> ShortCode.decode("!"));
        assertThrows(IllegalArgumentException.class, () -> ShortCode.decode("0"));
        assertThrows(IllegalArgumentException.class, () -> ShortCode.decode("z".repeat(20)));
    }
}
