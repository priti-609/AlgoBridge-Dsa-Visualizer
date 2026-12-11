package com.dsavisualizer.visualization;

import javafx.animation.ParallelTransition;
import javafx.scene.control.Label;
import javafx.scene.shape.Rectangle;
import java.util.ArrayList;
import java.util.List;

/** Draws a vertical stack with a TOP pointer and animates push, pop and peek. */
public class StackVisualizer extends AbstractVisualizer {

    private List<Integer> shown = new ArrayList<>();
    private int capacity = 6;
    private final List<Label> elementBoxes = new ArrayList<>();

    public StackVisualizer() {
        super(400);
    }

    /** Shows a state without animation. */
    public void show(List<Integer> items, int capacity) {
        settle();
        this.shown = new ArrayList<>(items);
        this.capacity = capacity;
        refresh();
    }

    public void animatePush(List<Integer> after, int capacity) {
        settle();
        this.capacity = capacity;
        refresh();
        int index = after.size() - 1;
        Label created = box(String.valueOf(after.get(index)), slotX(), slotY(index),
                boxWidth(), boxHeight(), "ds-element", "ds-element-new");
        ParallelTransition drop = enter(created, 0, -(slotY(index) + boxHeight() + 20));
        play(drop, () -> {
            shown = new ArrayList<>(after);
            redraw();
        });
    }

    public void animatePop(List<Integer> after, int capacity) {
        settle();
        this.capacity = capacity;
        refresh();
        if (elementBoxes.isEmpty()) {
            show(after, capacity);
            return;
        }
        Label top = elementBoxes.get(elementBoxes.size() - 1);
        top.getStyleClass().add("ds-element-highlight");
        ParallelTransition lift = exit(top, 0, -(top.getLayoutY() + boxHeight() + 20));
        play(lift, () -> {
            shown = new ArrayList<>(after);
            redraw();
        });
    }

    public void animatePeek() {
        settle();
        refresh();
        if (elementBoxes.isEmpty()) {
            return;
        }
        Label top = elementBoxes.get(elementBoxes.size() - 1);
        top.getStyleClass().add("ds-element-highlight");
        play(pulse(top), this::redraw);
    }

    // ---------- geometry ----------

    private double boxWidth() {
        return Math.max(100, Math.min(190, getWidth() * 0.28));
    }

    private double boxHeight() {
        return Math.max(22, Math.min(40, (getHeight() - 100) / capacity - 6));
    }

    private double bottomY() {
        return getHeight() - 60;
    }

    private double slotX() {
        return (getWidth() - boxWidth()) / 2;
    }

    private double slotY(int index) {
        return bottomY() - index * (boxHeight() + 6) - boxHeight();
    }

    @Override
    protected void redraw() {
        layer.getChildren().clear();
        elementBoxes.clear();
        double w = boxWidth();
        double h = boxHeight();
        double x = slotX();
        double topY = slotY(capacity - 1);

        Rectangle container = new Rectangle(x - 14, topY - 10, w + 28, bottomY() - topY + 20);
        container.setArcWidth(14);
        container.setArcHeight(14);
        container.getStyleClass().add("ds-container");
        layer.getChildren().add(container);

        for (int i = 0; i < capacity; i++) {
            if (i < shown.size()) {
                elementBoxes.add(box(String.valueOf(shown.get(i)), x, slotY(i), w, h, "ds-element"));
            } else {
                box("", x, slotY(i), w, h, "ds-slot");
            }
            caption(String.valueOf(i), x + w + 18, slotY(i) + h / 2 - 9, 30, "ds-caption");
        }

        if (shown.isEmpty()) {
            caption("TOP = -1  (empty)", x - 150, slotY(0) + h / 2 - 9, 130, "ds-pointer");
        } else {
            caption("TOP \u2192", x - 90, slotY(shown.size() - 1) + h / 2 - 9, 70, "ds-pointer");
        }
        caption("STACK (LIFO)  -  size " + shown.size() + " / " + capacity,
                0, bottomY() + 24, getWidth(), "ds-caption-strong");
    }
}
