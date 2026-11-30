package com.mycompany.fixit;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Shared UTF-8 field encoding for additive TCP commands. */
public final class Protocol {
    private Protocol() {}

    public static String enc(String value) {
        return value == null ? "" : URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public static String dec(String value) {
        return value == null || value.isEmpty() ? "" : URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
