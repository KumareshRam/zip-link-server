package io.ziplink.url_shortener.service;

/** Converts positive database IDs to and from compact Base62 short codes. */
final class ShortCode {
    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int RADIX = ALPHABET.length();

    private ShortCode() {
    }

    /**
     * Encodes a positive numeric ID using the URL-safe Base62 alphabet.
     *
     * @param value positive database ID
     * @return Base62 short code
     */
    static String encode(long value) {
        if (value <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
        StringBuilder code = new StringBuilder();
        while (value > 0) {
            code.append(ALPHABET.charAt((int) (value % RADIX)));
            value /= RADIX;
        }
        return code.reverse().toString();
    }

    /**
     * Decodes a Base62 short code to its numeric ID.
     *
     * @param code short code to decode
     * @return decoded positive ID
     */
    static long decode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Short code is empty");
        }
        long value = 0;
        try {
            for (int i = 0; i < code.length(); i++) {
                int digit = ALPHABET.indexOf(code.charAt(i));
                if (digit < 0) {
                    throw new IllegalArgumentException("Short code contains an invalid character");
                }
                value = Math.addExact(Math.multiplyExact(value, RADIX), digit);
            }
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Short code is too large", exception);
        }
        if (value <= 0) {
            throw new IllegalArgumentException("Short code is invalid");
        }
        return value;
    }
}
