package com.dsavisualizer.visualization;

/** The arithmetic behind ResponsiveGrid, kept free of JavaFX so it can be unit-tested. */
public final class GridMath {

    private GridMath() {
    }

    /** How many columns fit: at least 1, at most itemCount. */
    public static int columns(double width, double minColumnWidth, double gap, int itemCount) {
        if (itemCount <= 0) {
            return 1;
        }
        int fit = (int) Math.floor((width + gap) / (minColumnWidth + gap));
        return Math.max(1, Math.min(itemCount, fit));
    }

    /** True when there is enough width to show the control panel beside the stage. */
    public static boolean sideBySide(double width, double breakpoint) {
        return width >= breakpoint;
    }

    /** Width of each item in a row that holds itemsInRow items, so the row always fills the full width. */
    public static double itemWidth(double width, double gap, int itemsInRow) {
        return (width - gap * (itemsInRow - 1)) / Math.max(1, itemsInRow);
    }
}
