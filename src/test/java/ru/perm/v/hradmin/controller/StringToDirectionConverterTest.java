package ru.perm.v.hradmin.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StringToDirectionConverterTest {

    private final StringToDirectionConverter converter = new StringToDirectionConverter();

    @Test
    void convertWhenAscReturnsAsc() {

        assertEquals(Direction.ASC, converter.convert("asc"));
    }

    @Test
    void convertWhenDescReturnsDesc() {

        assertEquals(Direction.DESC, converter.convert("desc"));
    }

    @Test
    void convertWhenUpperAscReturnsAsc() {

        assertEquals(Direction.ASC, converter.convert("ASC"));
    }

    @Test
    void convertWhenUpperDescReturnsDesc() {

        assertEquals(Direction.DESC, converter.convert("DESC"));
    }

    @Test
    void convertWhenMixedCaseReturnsCorrect() {

        assertEquals(Direction.ASC, converter.convert("Asc"));
        assertEquals(Direction.DESC, converter.convert("Desc"));
    }

    @Test
    void convertWhenNullReturnsAsc() {

        assertEquals(Direction.ASC, converter.convert(null));
    }

    @Test
    void convertWhenEmptyReturnsAsc() {

        assertEquals(Direction.ASC, converter.convert(""));
    }

    @Test
    void convertWhenBlankReturnsAsc() {

        assertEquals(Direction.ASC, converter.convert("   "));
    }

    @Test
    void convertWhenInvalidThrows() {

        assertThrows(IllegalArgumentException.class, () -> converter.convert("invalid"));
    }

    @Test
    void convertWhenInvalidMessageContainsInput() {
        try {
            converter.convert("random");
            fail("Should throw");
        } catch (IllegalArgumentException e) {

            assertTrue(e.getMessage().contains("random"));
            assertTrue(e.getMessage().contains("Invalid direction"));
        }
    }
}
