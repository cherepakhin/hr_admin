package ru.perm.v.hradmin.controller;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.*;

class SortUtilsTest {

    @Test
    void byWhenDescDirectionReturnsDescendingSort() {
        Sort result = SortUtils.by(Direction.DESC, "name");

        assertEquals(Sort.by(Sort.Direction.DESC, "name"), result);
    }

    @Test
    void byWhenAscDirectionReturnsAscendingSort() {
        Sort result = SortUtils.by(Direction.ASC, "name");

        assertEquals(Sort.by(Sort.Direction.ASC, "name"), result);
    }

    @Test
    void byWhenNullDirectionDefaultsToAscending() {
        Sort result = SortUtils.by(null, "id");

        assertEquals(Sort.by(Sort.Direction.ASC, "id"), result);
    }

    @Test
    void byWhenUnknownDirectionDefaultsToAscending() {
        Sort result = SortUtils.by(Direction.ASC, "lastName");

        assertEquals(Sort.by(Sort.Direction.ASC, "lastName"), result);
    }
}
