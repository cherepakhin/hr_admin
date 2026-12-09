package ru.perm.v.hradmin.controller;

import org.springframework.data.domain.Sort;

public final class SortUtils {

    private SortUtils() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    public static Sort by(String direction, String field) {
        if ("desc".equalsIgnoreCase(direction)) {
            return Sort.by(field).descending();
        }
        return Sort.by(field).ascending();
    }
}
