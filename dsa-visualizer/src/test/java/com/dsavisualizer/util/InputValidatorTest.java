package com.dsavisualizer.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InputValidatorTest {

    @Test
    void parsesValidValuesIncludingBoundariesAndSpaces() {
        assertEquals(42, InputValidator.parseValue("42"));
        assertEquals(-999, InputValidator.parseValue("-999"));
        assertEquals(999, InputValidator.parseValue("  999  "));
        assertEquals(0, InputValidator.parseValue("0"));
    }

    @Test
    void rejectsBlankNullAndNonNumericValues() {
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseValue(null));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseValue(""));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseValue("   "));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseValue("abc"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseValue("4.5"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseValue("99999999999"));
    }

    @Test
    void rejectsValuesOutsideRange() {
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseValue("1000"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseValue("-1000"));
    }

    @Test
    void indexMustBeNonNegativeWholeNumber() {
        assertEquals(0, InputValidator.parseIndex("0"));
        assertEquals(7, InputValidator.parseIndex(" 7 "));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseIndex("-1"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseIndex("x"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseIndex(""));
    }

    @Test
    void capacityMustBeBetweenOneAndTen() {
        assertEquals(1, InputValidator.parseCapacity("1"));
        assertEquals(10, InputValidator.parseCapacity("10"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseCapacity("0"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseCapacity("11"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseCapacity("two"));
    }

    @Test
    void parsesArraysWithMixedSeparators() {
        assertEquals("[5, 3, 8, 1]", java.util.Arrays.toString(InputValidator.parseArray("5, 3 8;1")));
        assertEquals("[7, 7]", java.util.Arrays.toString(InputValidator.parseArray("  ,7,,7,  ")));
    }

    @Test
    void rejectsBadArrays() {
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArray(null));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArray("   "));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArray(",,"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArray("5"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArray("5, x"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArray("5, 0"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArray("5, 1000"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArray("5, -2"));
        StringBuilder tooMany = new StringBuilder("1");
        for (int i = 0; i < 30; i++) {
            tooMany.append(",1");
        }
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArray(tooMany.toString()));
    }

    @Test
    void acceptsMaximumArraySizeAndValidatesSizeField() {
        StringBuilder max = new StringBuilder("1");
        for (int i = 0; i < 29; i++) {
            max.append(",2");
        }
        assertEquals(30, InputValidator.parseArray(max.toString()).length);
        assertEquals(2, InputValidator.parseArraySize("2"));
        assertEquals(30, InputValidator.parseArraySize("30"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArraySize("1"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArraySize("31"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.parseArraySize("abc"));
    }
}
