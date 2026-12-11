package com.dsavisualizer.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TextFormatTest {

    @Test
    void joinsNumbers() {
        assertEquals("", TextFormat.joinNumbers(new int[] {}));
        assertEquals("7", TextFormat.joinNumbers(new int[] {7}));
        assertEquals("5, 3, 8", TextFormat.joinNumbers(new int[] {5, 3, 8}));
    }

    @Test
    void buildsArrowText() {
        assertEquals("", TextFormat.arrows(List.of()));
        assertEquals("1 \u2192 2 \u2192 3", TextFormat.arrows(List.of(1, 2, 3)));
        assertEquals("NULL", TextFormat.arrowsToNull(List.of()));
        assertEquals("4 \u2192 NULL", TextFormat.arrowsToNull(List.of(4)));
    }

    @Test
    void shortensComplexityText() {
        assertEquals("O(n)", TextFormat.shortComplexity("O(n) - already sorted"));
        assertEquals("O(n\u00b2)", TextFormat.shortComplexity("O(n\u00b2)"));
    }
}
