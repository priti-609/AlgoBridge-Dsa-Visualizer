package com.dsavisualizer.visualization;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GridMathTest {

    @Test
    void narrowWidthGivesOneColumn() {
        assertEquals(1, GridMath.columns(300, 320, 16, 4));
        assertEquals(1, GridMath.columns(600, 320, 16, 4));
        assertEquals(1, GridMath.columns(0, 320, 16, 4));
    }

    @Test
    void widerWidthGivesMoreColumns() {
        assertEquals(2, GridMath.columns(700, 320, 16, 4));
        assertEquals(3, GridMath.columns(1000, 320, 16, 4));
        assertEquals(4, GridMath.columns(1400, 320, 16, 6));
    }

    @Test
    void neverMoreColumnsThanItems() {
        assertEquals(2, GridMath.columns(2000, 320, 16, 2));
        assertEquals(1, GridMath.columns(2000, 320, 16, 1));
        assertEquals(1, GridMath.columns(2000, 320, 16, 0));
    }

    @Test
    void rowsAlwaysFillTheFullWidth() {
        assertEquals(342.0, GridMath.itemWidth(700, 16, 2));
        assertEquals(700.0, GridMath.itemWidth(700, 16, 1));
        double total = 3 * GridMath.itemWidth(1000, 16, 3) + 2 * 16;
        assertEquals(1000.0, total);
    }

    @Test
    void panelSitsBesideTheStageOnlyOnWideWindows() {
        assertTrue(GridMath.sideBySide(900, 900));
        assertTrue(GridMath.sideBySide(1600, 900));
        assertFalse(GridMath.sideBySide(899, 900));
        assertFalse(GridMath.sideBySide(0, 900));
    }
}
