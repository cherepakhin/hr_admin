package ru.perm.v.hradmin.controller;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.*;

class SortUtilsTest {

    @Test
    void byWhenDescDirectionReturnsDescendingSort() {
        Sort result = SortUtils.by("desc", "name");

        assertEquals(Sort.by(Sort.Direction.DESC, "name"), result);
    }

    @Test
    void byWhenAscDirectionReturnsAscendingSort() {
        Sort result = SortUtils.by("asc", "name");

        assertEquals(Sort.by(Sort.Direction.ASC, "name"), result);
    }

    @Test
    void byWhenNullDirectionDefaultsToAscending() {
        Sort result = SortUtils.by(null, "id");

        assertEquals(Sort.by(Sort.Direction.ASC, "id"), result);
    }

    @Test
    void byWhenEmptyDirectionDefaultsToAscending() {
        Sort result = SortUtils.by("", "id");

        assertEquals(Sort.by(Sort.Direction.ASC, "id"), result);
    }

    @Test
    void byWhenIgnoreCaseReturnsDescending() {
        Sort result = SortUtils.by("DESC", "firstName");

        assertEquals(Sort.by(Sort.Direction.DESC, "firstName"), result);
    }

    @Test
    void byWhenUnknownDirectionDefaultsToAscending() {
        Sort result = SortUtils.by("random", "lastName");

        assertEquals(Sort.by(Sort.Direction.ASC, "lastName"), result);
    }

    @Test
    void byWhenDescDirectionHasDescendingOrdering() {
        Sort result = SortUtils.by("desc", "lastName");

        assertTrue(result.toString().contains("DESC"));
    }

    @Test
    void byWhenAscDirectionHasAscendingOrdering() {
        Sort result = SortUtils.by("asc", "lastName");

        assertTrue(result.toString().contains("ASC"));
    }
}
