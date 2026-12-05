package com.networkally.recruiter.enums;

import java.util.function.Function;

final class Labels {

    private Labels() {
    }

    static <E extends Enum<E>> E match(E[] values, Function<E, String> label, String value, String message) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        String normalized = trimmed.replace('-', '_').replace(' ', '_');
        for (E item : values) {
            if (label.apply(item).equalsIgnoreCase(trimmed) || item.name().equalsIgnoreCase(normalized)) {
                return item;
            }
        }
        throw new IllegalArgumentException(message);
    }
}
