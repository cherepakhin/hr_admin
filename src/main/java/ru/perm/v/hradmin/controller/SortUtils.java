package ru.perm.v.hradmin.controller;

import org.springframework.data.domain.Sort;

public final class SortUtils {

    private SortUtils() {
        throw new UnsupportedOperationException("This class should never be instantiated");
    }

    public static Sort by(Direction direction, String field) {
        if (direction == Direction.DESC) {
            return Sort.by(field).descending();
        }
        return Sort.by(field).ascending();
    }
}
