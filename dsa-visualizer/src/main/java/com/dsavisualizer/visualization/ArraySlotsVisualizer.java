package com.dsavisualizer.visualization;

import javafx.animation.Animation;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.control.Label;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

/** Draws a fixed-capacity array as a row of slots (filled or free) and animates insert, delete, update and search. */
public class ArraySlotsVisualizer extends AbstractVisualizer {

    private static final double GAP = 8;
    private static final double CELL_H = 52;

    private Integer[] shown = new Integer[0];
    private int selected = -1;
    private final List<Label> cells = new ArrayList<>();   // only the filled slots, in order

    public ArraySlotsVisualizer() {
        super(260);
    }

    /** Shows the array without animation; selectedIndex is marked (use -1 for none). */
    public void show(Integer[] slots, int selectedIndex) {
        settle();
        shown = slots.clone();
        selected = selectedIndex;
        refresh();
    }

    public void animateInsert(Integer[] after, int index) {
        settle();
        refresh();
        int filled = filledCount(shown);
        List<Animation> parts = new ArrayList<>();
        for (int i = index; i < filled && i < cells.size(); i++) {
            parts.add(slide(cells.get(i), cellWidth() + GAP, 0));
        }
        Label created = box(String.valueOf(after[index]), cellX(index), rowY(), cellWidth(), CELL_H,
                "ds-element", "ds-element-new");
        parts.add(enter(created, 0, -(rowY() + CELL_H + 20)));
        play(new ParallelTransition(parts.toArray(new Animation[0])), () -> {
            shown = after.clone();
            selected = index;
            redraw();
        });
    }

    public void animateDelete(Integer[] after, int index) {
        settle();
        refresh();
        if (index < 0 || index >= cells.size()) {
            show(after, -1);
            return;
        }
        List<Animation> parts = new ArrayList<>();
        Label removed = cells.get(index);
        removed.getStyleClass().add("ds-element-removed");
        parts.add(exit(removed, 0, -(rowY() + CELL_H + 20)));
        for (int i = index + 1; i < cells.size(); i++) {
            parts.add(slide(cells.get(i), -(cellWidth() + GAP), 0));
        }
        play(new ParallelTransition(parts.toArray(new Animation[0])), () -> {
            shown = after.clone();
            selected = -1;
            redraw();
        });
    }

    public void animateUpdate(Integer[] after, int index) {
        settle();
        refresh();
        if (index < 0 || index >= cells.size()) {
            show(after, index);
            return;
        }
        Label cell = cells.get(index);
        ScaleTransition shrink = new ScaleTransition(Duration.millis(180), cell);
        shrink.setToX(0.1);
        shrink.setOnFinished(e -> {
            cell.setText(String.valueOf(after[index]));
            cell.getStyleClass().add("ds-element-new");
        });
        ScaleTransition grow = new ScaleTransition(Duration.millis(180), cell);
        grow.setToX(1);
        play(new SequentialTransition(shrink, grow), () -> {
            shown = after.clone();
            selected = index;
            redraw();
        });
    }

    /** Highlights indices one after another; foundIndex turns green at the end (-1 = none). */
    public void animateVisit(List<Integer> path, int foundIndex, Runnable onDone) {
        settle();
        refresh();
        play(visitSequence(path, foundIndex >= 0 ? foundIndex : null, false, 900,
                i -> i >= 0 && i < cells.size() ? cells.get(i) : null, null, onDone), this::redraw);
    }

    // ---------- geometry ----------

    private static int filledCount(Integer[] slots) {
        int count = 0;
        for (Integer slot : slots) {
            if (slot != null) {
                count++;
            }
        }
        return count;
    }

    private double cellWidth() {
        return Math.max(34, Math.min(64, (getWidth() - 60) / Math.max(1, shown.length) - GAP));
    }

    private double cellX(int index) {
        double rowWidth = shown.length * (cellWidth() + GAP) - GAP;
        return (getWidth() - rowWidth) / 2 + index * (cellWidth() + GAP);
    }

    private double rowY() {
        return getHeight() / 2 - CELL_H / 2;
    }

    @Override
    protected void redraw() {
        layer.getChildren().clear();
        cells.clear();
        int capacity = shown.length;
        for (int i = 0; i < capacity; i++) {
            if (shown[i] != null) {
                if (i == selected) {
                    cells.add(box(String.valueOf(shown[i]), cellX(i), rowY(), cellWidth(), CELL_H,
                            "ds-element", "ds-element-highlight"));
                } else {
                    cells.add(box(String.valueOf(shown[i]), cellX(i), rowY(), cellWidth(), CELL_H, "ds-element"));
                }
            } else {
                box("", cellX(i), rowY(), cellWidth(), CELL_H, "ds-slot");
            }
            caption(String.valueOf(i), cellX(i), rowY() + CELL_H + 6, cellWidth(), "ds-caption");
        }
        if (selected >= 0 && selected < capacity) {
            caption("selected \u2193", cellX(selected) - 20, rowY() - 28, cellWidth() + 40, "ds-pointer");
        }
        int filled = filledCount(shown);
        caption(filled == 0 ? "The array is empty (all slots are free). Insert a value to begin."
                        : "ARRAY  -  size " + filled + " / capacity " + capacity,
                0, getHeight() - 36, getWidth(), "ds-caption-strong");
    }
}
