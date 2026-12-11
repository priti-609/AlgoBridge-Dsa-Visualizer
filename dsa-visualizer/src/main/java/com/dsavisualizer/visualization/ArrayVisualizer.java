package com.dsavisualizer.visualization;

import com.dsavisualizer.algorithms.AlgorithmStep;
import javafx.scene.control.Label;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Draws an array as numbered boxes (wrapping onto more rows when needed).
 * For searching: amber = element being checked, green = found, faded = outside the search range,
 * and small low / mid / high labels above the boxes for Binary Search.
 */
public class ArrayVisualizer extends AbstractVisualizer {

    private static final double CELL_W = 48;
    private static final double CELL_H = 48;
    private static final double GAP = 10;

    private int[] values = new int[0];
    private AlgorithmStep current;
    private final List<Label> cells = new ArrayList<>();

    public ArrayVisualizer() {
        super(320);
    }

    public void show(int[] newValues) {
        settle();
        values = newValues.clone();
        current = null;
        refresh();
    }

    public void showStep(AlgorithmStep step) {
        current = step;
        refresh();
    }

    private int perRow() {
        return Math.max(1, (int) ((getWidth() - 40) / (CELL_W + GAP)));
    }

    private double cellX(int index) {
        int perRow = perRow();
        int inThisRow = Math.min(perRow, values.length - (index / perRow) * perRow);
        double rowWidth = inThisRow * (CELL_W + GAP) - GAP;
        return (getWidth() - rowWidth) / 2 + (index % perRow) * (CELL_W + GAP);
    }

    private double cellY(int index) {
        return 70 + (index / perRow()) * 100;
    }

    @Override
    protected void redraw() {
        layer.getChildren().clear();
        cells.clear();
        int n = values.length;
        if (n == 0) {
            caption("No array yet.", 0, getHeight() / 2 - 10, getWidth(), "ds-caption-strong");
            return;
        }
        int[] shown = current == null ? values : current.values();
        for (int i = 0; i < n; i++) {
            cells.add(box(String.valueOf(shown[i]), cellX(i), cellY(i), CELL_W, CELL_H, cellClasses(i)));
            caption(String.valueOf(i), cellX(i), cellY(i) + CELL_H + 4, CELL_W, "ds-caption");
        }
        if (current != null && current.rangeLow() >= 0) {
            Map<Integer, String> labels = new TreeMap<>();
            addLabel(labels, current.rangeLow(), "low", n);
            if (current.comparing().length > 0) {
                addLabel(labels, current.comparing()[0], "mid", n);
            }
            addLabel(labels, current.rangeHigh(), "high", n);
            for (Map.Entry<Integer, String> entry : labels.entrySet()) {
                caption(entry.getValue(), cellX(entry.getKey()) - 20, cellY(entry.getKey()) - 24,
                        CELL_W + 40, "ds-pointer");
            }
        }
        caption("ARRAY  -  " + n + " elements", 0, getHeight() - 30, getWidth(), "ds-caption-strong");
    }

    private void addLabel(Map<Integer, String> labels, int index, String text, int n) {
        if (index >= 0 && index < n) {
            labels.merge(index, text, (a, b) -> a + " / " + b);
        }
    }

    private String[] cellClasses(int index) {
        List<String> classes = new ArrayList<>();
        classes.add("ds-element");
        if (current != null) {
            if (current.rangeLow() >= 0 && (index < current.rangeLow() || index > current.rangeHigh())) {
                classes.add("ds-element-dim");
            }
            for (int compared : current.comparing()) {
                if (compared == index) {
                    classes.add("ds-element-visiting");
                }
            }
            if (current.foundIndex() == index) {
                classes.add("ds-element-found");
            }
        }
        return classes.toArray(new String[0]);
    }
}
