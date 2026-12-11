package com.dsavisualizer.visualization;

import javafx.animation.ParallelTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import java.util.ArrayList;
import java.util.List;

/** Draws a horizontal linear queue with FRONT and REAR pointers. */
public class QueueVisualizer extends AbstractVisualizer {

    private static final double GAP = 8;
    private static final double SLOT_H = 60;

    private List<Integer> shown = new ArrayList<>();
    private int capacity = 6;
    private final List<Label> elementBoxes = new ArrayList<>();
    private final List<Node> pointerNodes = new ArrayList<>();

    public QueueVisualizer() {
        super(300);
    }

    public void show(List<Integer> items, int capacity) {
        settle();
        this.shown = new ArrayList<>(items);
        this.capacity = capacity;
        refresh();
    }

    public void animateEnqueue(List<Integer> after, int capacity) {
        settle();
        this.capacity = capacity;
        refresh();
        int index = after.size() - 1;
        Label created = box(String.valueOf(after.get(index)), slotX(index), rowY(),
                slotWidth(), SLOT_H, "ds-element", "ds-element-new");
        ParallelTransition all = new ParallelTransition(
                enter(created, getWidth() - slotX(index), 0),
                fade(pointerNodes, 0, 250));
        play(all, () -> {
            shown = new ArrayList<>(after);
            redraw();
        });
    }

    public void animateDequeue(List<Integer> after, int capacity) {
        settle();
        this.capacity = capacity;
        refresh();
        if (elementBoxes.isEmpty()) {
            show(after, capacity);
            return;
        }
        Label front = elementBoxes.get(0);
        front.getStyleClass().add("ds-element-highlight");
        ParallelTransition all = new ParallelTransition(exit(front, 0, -90), fade(pointerNodes, 0, 250));
        for (int i = 1; i < elementBoxes.size(); i++) {
            all.getChildren().add(slide(elementBoxes.get(i), -(slotWidth() + GAP), 0));
        }
        play(all, () -> {
            shown = new ArrayList<>(after);
            redraw();
        });
    }

    /** Highlights FRONT (front = true) or REAR (front = false) without changing the queue. */
    public void animatePeek(boolean front) {
        settle();
        refresh();
        if (elementBoxes.isEmpty()) {
            return;
        }
        Label target = front ? elementBoxes.get(0) : elementBoxes.get(elementBoxes.size() - 1);
        target.getStyleClass().add("ds-element-highlight");
        play(pulse(target), this::redraw);
    }

    // ---------- geometry ----------

    private double slotWidth() {
        return Math.max(40, Math.min(80, (getWidth() - 140) / capacity - GAP));
    }

    private double startX() {
        double rowWidth = capacity * (slotWidth() + GAP) - GAP;
        return (getWidth() - rowWidth) / 2;
    }

    private double slotX(int index) {
        return startX() + index * (slotWidth() + GAP);
    }

    private double rowY() {
        return getHeight() / 2 - SLOT_H / 2 + 10;
    }

    @Override
    protected void redraw() {
        layer.getChildren().clear();
        elementBoxes.clear();
        pointerNodes.clear();
        double w = slotWidth();

        caption("Enqueue at the REAR   |   Dequeue from the FRONT", 0, 24, getWidth(), "ds-caption");
        for (int i = 0; i < capacity; i++) {
            if (i < shown.size()) {
                elementBoxes.add(box(String.valueOf(shown.get(i)), slotX(i), rowY(), w, SLOT_H, "ds-element"));
            } else {
                box("", slotX(i), rowY(), w, SLOT_H, "ds-slot");
            }
            caption(String.valueOf(i), slotX(i), rowY() + SLOT_H + 6, w, "ds-caption");
        }

        int size = shown.size();
        if (size == 0) {
            pointerNodes.add(caption("Queue is empty  (FRONT = -1, REAR = -1)",
                    0, rowY() - 36, getWidth(), "ds-pointer"));
        } else if (size == 1) {
            pointerNodes.add(pointer("FRONT / REAR \u2193", 0, 110));
        } else {
            pointerNodes.add(pointer("FRONT \u2193", 0, 80));
            pointerNodes.add(pointer("REAR \u2193", size - 1, 80));
        }
        caption("QUEUE (FIFO)  -  size " + size + " / " + capacity,
                0, rowY() + SLOT_H + 40, getWidth(), "ds-caption-strong");
    }

    private Label pointer(String text, int slot, double width) {
        double x = slotX(slot) + slotWidth() / 2 - width / 2;
        return caption(text, x, rowY() - 30, width, "ds-pointer");
    }
}
