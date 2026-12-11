package com.dsavisualizer.visualization;

import com.dsavisualizer.algorithms.AlgorithmStep;
import javafx.animation.ScaleTransition;
import javafx.scene.control.Label;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Draws the array as vertical bars. Colours: blue = normal, red = being compared, yellow = just swapped or written,
 * purple = pivot / minimum / value being inserted, green = in its final place, faded = outside the active range.
 */
public class SortingVisualizer extends AbstractVisualizer {

    private int[] initial = new int[0];
    private AlgorithmStep current;
    private final List<Label> bars = new ArrayList<>();

    public SortingVisualizer() {
        super(340);
    }

    /** Shows the starting array with no highlights. */
    public void showInitial(int[] values) {
        settle();
        initial = values.clone();
        current = null;
        refresh();
    }

    /** Draws one step; swapped bars get a short "pop" of popMillis. */
    public void showStep(AlgorithmStep step, double popMillis) {
        current = step;
        refresh();
        if (popMillis >= 40) {
            for (int index : step.swapping()) {
                if (index >= 0 && index < bars.size()) {
                    ScaleTransition pop = new ScaleTransition(Duration.millis(popMillis), bars.get(index));
                    pop.setFromX(1);
                    pop.setToX(1.25);
                    pop.setCycleCount(2);
                    pop.setAutoReverse(true);
                    pop.play();
                }
            }
        }
    }

    @Override
    protected void redraw() {
        layer.getChildren().clear();
        bars.clear();
        int[] values = current == null ? initial : current.values();
        int n = values.length;
        if (n == 0) {
            caption("No array yet.", 0, getHeight() / 2 - 10, getWidth(), "ds-caption-strong");
            return;
        }
        int max = 1;
        for (int value : initial.length > 0 ? initial : values) {
            max = Math.max(max, value);
        }
        double margin = 30;
        double gap = n > 20 ? 3 : 6;
        double barWidth = Math.min(60, (getWidth() - 2 * margin - gap * (n - 1)) / n);
        barWidth = Math.max(4, barWidth);
        double total = n * barWidth + (n - 1) * gap;
        double startX = (getWidth() - total) / 2;
        double baseY = getHeight() - 44;
        double maxHeight = baseY - 36;

        for (int i = 0; i < n; i++) {
            double height = Math.max(4, (double) values[i] / max * maxHeight);
            double x = startX + i * (barWidth + gap);
            Label bar = box("", x, baseY - height, barWidth, height, barClasses(i));
            bars.add(bar);
            if (barWidth >= 22) {
                caption(String.valueOf(values[i]), x - 6, baseY - height - 20, barWidth + 12, "bar-value");
            }
            if (barWidth >= 14) {
                caption(String.valueOf(i), x - 6, baseY + 4, barWidth + 12, "ds-caption");
            }
        }
        String text = current == null ? "Press Play to start" : current.message();
        caption(text, 0, getHeight() - 26, getWidth(), "ds-caption");
    }

    private String[] barClasses(int index) {
        List<String> classes = new ArrayList<>();
        classes.add("bar");
        if (current != null) {
            boolean sorted = current.sorted()[index];
            if (sorted) {
                classes.add("bar-sorted");
            }
            if (current.marker() == index) {
                classes.add("bar-marker");
            }
            if (contains(current.comparing(), index)) {
                classes.add("bar-compare");
            }
            if (contains(current.swapping(), index)) {
                classes.add("bar-swap");
            }
            boolean outside = current.rangeLow() >= 0 && (index < current.rangeLow() || index > current.rangeHigh());
            if (outside && !sorted) {
                classes.add("bar-dim");
            }
        }
        return classes.toArray(new String[0]);
    }

    private static boolean contains(int[] values, int target) {
        for (int value : values) {
            if (value == target) {
                return true;
            }
        }
        return false;
    }
}
