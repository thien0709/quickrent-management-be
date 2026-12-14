package com.bxt.quickrent_management_be.common.utils;

public final class PaginationUtils {

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 50;

    private PaginationUtils() {
    }

    public static int sanitizePage(int page) {
        return Math.max(DEFAULT_PAGE, page);
    }

    public static int sanitizeSize(int size) {
        if (size <= 0) {
            return DEFAULT_SIZE;
        }
        return Math.min(size, MAX_SIZE);
    }
}
