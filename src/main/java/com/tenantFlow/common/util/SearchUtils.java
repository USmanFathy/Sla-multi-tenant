package com.tenantFlow.common.util;

import java.util.Locale;

public final class SearchUtils {

    private SearchUtils() {}

    public static String containsPattern(String search) {

        if (search == null || search.isBlank()) {
            return "%";
        }

        String keyword = search.strip()
                .toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");

        return "%" + keyword + "%";
    }
}