package com.networkally.recruiter.util;

import java.util.Locale;

public final class Text {

    private Text() {
    }

    public static String requireUser(String headerUserId, String queryUserId) {
        if (headerUserId != null && !headerUserId.isBlank()) {
            return headerUserId.trim();
        }
        if (queryUserId != null && !queryUserId.isBlank()) {
            return queryUserId.trim();
        }
        throw new IllegalArgumentException("Logged-in user is required");
    }

    public static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String requireText(String value, String message) {
        String trimmed = blankToNull(value);
        if (trimmed == null) {
            throw new IllegalArgumentException(message);
        }
        return trimmed;
    }

    public static String email(String value) {
        String trimmed = blankToNull(value);
        return trimmed == null ? null : trimmed.toLowerCase(Locale.ROOT);
    }
}
