package com.dsavisualizer.visualization;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import java.util.List;

/**
 * Lays its children out in rows of equal-width cards. The number of columns follows the available width
 * (1 on a narrow window, 2 or 3 on a wide one). A last row with fewer cards is stretched to fill the width,
 * so there is no empty gap on the right.
 */
public class ResponsiveGrid extends Pane {

    private final double minColumnWidth;
    private final double gap;
    private final boolean stretchRows;
    private final boolean fillLastRow;

    /**
     * @param minColumnWidth narrowest a card may become before the grid drops to fewer columns
     * @param gap            space between cards
     * @param stretchRows    true = all cards in a row get the same height; false = each keeps its own height
     */
    public ResponsiveGrid(double minColumnWidth, double gap, boolean stretchRows) {
        this(minColumnWidth, gap, stretchRows, true);
    }

    /** @param fillLastRow true = a last row with fewer cards is stretched to the full width; false = cards keep the column width */
    public ResponsiveGrid(double minColumnWidth, double gap, boolean stretchRows, boolean fillLastRow) {
        this.minColumnWidth = minColumnWidth;
        this.gap = gap;
        this.stretchRows = stretchRows;
        this.fillLastRow = fillLastRow;
    }

    @Override
    public Orientation getContentBias() {
        return Orientation.HORIZONTAL;   // height depends on width, so parents ask prefHeight(width)
    }

    @Override
    protected double computeMinWidth(double height) {
        return minColumnWidth;
    }

    @Override
    protected double computePrefWidth(double height) {
        return minColumnWidth;
    }

    @Override
    protected double computePrefHeight(double width) {
        return arrange(width > 0 ? width : minColumnWidth, false);
    }

    @Override
    protected double computeMinHeight(double width) {
        return computePrefHeight(width);
    }

    @Override
    protected void layoutChildren() {
        arrange(getWidth(), true);
    }

    /** Computes (and optionally applies) the layout; returns the total height. */
    private double arrange(double width, boolean apply) {
        List<Node> items = getManagedChildren();
        int count = items.size();
        if (count == 0) {
            return 0;
        }
        int columns = GridMath.columns(width, minColumnWidth, gap, count);
        double y = 0;
        for (int start = 0; start < count; start += columns) {
            int end = Math.min(count, start + columns);
            double itemWidth = GridMath.itemWidth(width, gap, fillLastRow ? end - start : columns);
            double rowHeight = 0;
            for (int i = start; i < end; i++) {
                rowHeight = Math.max(rowHeight, items.get(i).prefHeight(itemWidth));
            }
            if (apply) {
                for (int i = start; i < end; i++) {
                    Node item = items.get(i);
                    double height = stretchRows ? rowHeight : Math.min(rowHeight, item.prefHeight(itemWidth));
                    item.resizeRelocate((i - start) * (itemWidth + gap), y, itemWidth, height);
                }
            }
            y += rowHeight + gap;
        }
        return y - gap;
    }
}
