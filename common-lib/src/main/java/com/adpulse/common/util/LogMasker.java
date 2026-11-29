package com.adpulse.common.util;

/**
 * Helpers for keeping personal data out of logs.
 */
public final class LogMasker {

    private LogMasker() {
    }

    /** gajendra.ingle@gmail.com -> g***@gmail.com */
    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "<empty>";
        }
        int at = email.indexOf('@');
        if (at <= 1) {
            return "***" + (at >= 0 ? email.substring(at) : "");
        }
        return email.charAt(0) + "***" + email.substring(at);
    }
}
