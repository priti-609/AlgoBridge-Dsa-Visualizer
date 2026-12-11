package com.dsavisualizer.util;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ArrayUtilsTest {

    @Test
    void randomArrayHasRequestedSizeAndRange() {
        int[] values = ArrayUtils.randomArray(500, 5, 20, new Random(1));
        assertEquals(500, values.length);
        for (int value : values) {
            assertTrue(value >= 5 && value <= 20);
        }
    }

    @Test
    void randomArrayRejectsBadArguments() {
        assertThrows(IllegalArgumentException.class, () -> ArrayUtils.randomArray(-1, 1, 5, new Random()));
        assertThrows(IllegalArgumentException.class, () -> ArrayUtils.randomArray(3, 9, 5, new Random()));
    }

    @Test
    void isSortedHandlesEdgeCases() {
        assertTrue(ArrayUtils.isSorted(new int[] {}));
        assertTrue(ArrayUtils.isSorted(new int[] {4}));
        assertTrue(ArrayUtils.isSorted(new int[] {1, 2, 2, 3}));
        assertFalse(ArrayUtils.isSorted(new int[] {1, 3, 2}));
    }
}
