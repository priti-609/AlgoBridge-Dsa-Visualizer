package com.dsavisualizer.visualization;

import com.dsavisualizer.model.CircularQueueModel;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Draws the circular queue as a ring of slots. FRONT and REAR labels travel
 * along the ring (and wrap from the last slot to slot 0) when the queue changes.
 */
public class CircularQueueVisualizer extends AbstractVisualizer {

    private static final double POINTER_W = 56;
    private static final double POINTER_H = 16;
    private static final double FRONT_DY = -9;
    private static final double REAR_DY = 9;

    /** Copy of the queue taken from the model, so old and new states can be compared. */
    private record RingState(Integer[] slots, int front, int rear, int size, int capacity) {
        static RingState of(CircularQueueModel model) {
            Integer[] slots = new Integer[model.capacity()];
            for (int i = 0; i < slots.length; i++) {
                slots[i] = model.slotValue(i);
            }
            return new RingState(slots, model.getFrontIndex(), model.getRearIndex(),
                    model.size(), model.capacity());
        }
    }

    private RingState shown = new RingState(new Integer[6], -1, -1, 0, 6);
    private Label[] slotBoxes = new Label[0];
    private Label frontPointer;
    private Label rearPointer;

    public CircularQueueVisualizer() {
        super(420);
    }

    public void show(CircularQueueModel model) {
        settle();
        shown = RingState.of(model);
        refresh();
    }

    public void animateEnqueue(CircularQueueModel after) {
        settle();
        RingState next = RingState.of(after);
        if (next.capacity() != shown.capacity()) {
            show(after);
            return;
        }
        refresh();
        int slot = next.rear();
        double s = slotSize();
        Label created = box(String.valueOf(next.slots()[slot]), slotX(slot), slotY(slot), s, s,
                "ds-element", "ds-element-new");
        ScaleTransition grow = new ScaleTransition(STEP, created);
        grow.setFromX(0.2);
        grow.setFromY(0.2);
        grow.setToX(1);
        grow.setToY(1);
        FadeTransition appear = new FadeTransition(STEP, created);
        appear.setFromValue(0);
        appear.setToValue(1);
        ParallelTransition all = new ParallelTransition(grow, appear);
        boolean wasEmpty = shown.size() == 0;
        if (!wasEmpty && rearPointer != null) {
            all.getChildren().add(movePointer(rearPointer, shown.rear(), next.rear(), REAR_DY));
        }
        play(all, () -> {
            shown = next;
            redraw();
            if (wasEmpty) {
                for (Node pointer : pointers()) {
                    pointer.setOpacity(0);
                }
                fade(pointers(), 1, 250).play();
            }
        });
    }

    public void animateDequeue(CircularQueueModel after) {
        settle();
        RingState next = RingState.of(after);
        if (next.capacity() != shown.capacity()) {
            show(after);
            return;
        }
        refresh();
        if (shown.size() == 0 || slotBoxes.length == 0) {
            show(after);
            return;
        }
        Label removed = slotBoxes[shown.front()];
        removed.getStyleClass().add("ds-element-highlight");
        ScaleTransition shrink = new ScaleTransition(STEP, removed);
        shrink.setToX(0.2);
        shrink.setToY(0.2);
        FadeTransition vanish = new FadeTransition(STEP, removed);
        vanish.setToValue(0);
        ParallelTransition all = new ParallelTransition(shrink, vanish);
        if (next.size() > 0 && frontPointer != null) {
            all.getChildren().add(movePointer(frontPointer, shown.front(), next.front(), FRONT_DY));
        } else {
            all.getChildren().add(fade(pointers(), 0, 300));
        }
        play(all, () -> {
            shown = next;
            redraw();
        });
    }

    /** Highlights the FRONT (front = true) or REAR (front = false) element. */
    public void animatePeek(boolean front) {
        settle();
        refresh();
        int slot = front ? shown.front() : shown.rear();
        if (slot < 0 || slotBoxes.length == 0) {
            return;
        }
        slotBoxes[slot].getStyleClass().add("ds-element-highlight");
        play(pulse(slotBoxes[slot]), this::redraw);
    }

    // ---------- geometry ----------

    private double centerX() {
        return getWidth() / 2;
    }

    private double centerY() {
        return getHeight() / 2 - 4;
    }

    private double ringRadius() {
        return Math.max(70, Math.min(getWidth() / 2 - 110, getHeight() / 2 - 95));
    }

    private double slotSize() {
        double arc = 2 * Math.PI * ringRadius() / shown.capacity();
        return Math.max(34, Math.min(56, arc * 0.72));
    }

    private double angleOf(int slot) {
        return -90 + slot * 360.0 / shown.capacity();
    }

    private double slotX(int slot) {
        return centerX() + ringRadius() * Math.cos(Math.toRadians(angleOf(slot))) - slotSize() / 2;
    }

    private double slotY(int slot) {
        return centerY() + ringRadius() * Math.sin(Math.toRadians(angleOf(slot))) - slotSize() / 2;
    }

    private void placePointer(Label pointer, double degrees, double dy) {
        double radius = ringRadius() + slotSize() / 2 + 30;
        double rad = Math.toRadians(degrees);
        pointer.setLayoutX(centerX() + radius * Math.cos(rad) - POINTER_W / 2);
        pointer.setLayoutY(centerY() + radius * Math.sin(rad) + dy - POINTER_H / 2);
    }

    /** Moves a pointer label clockwise along the ring from one slot to another (wraps at the end). */
    private Animation movePointer(Label pointer, int fromSlot, int toSlot, double dy) {
        int capacity = shown.capacity();
        int steps = (toSlot - fromSlot + capacity) % capacity;
        double from = angleOf(fromSlot);
        double to = from + steps * 360.0 / capacity;
        DoubleProperty angle = new SimpleDoubleProperty(from);
        angle.addListener((obs, oldValue, newValue) -> placePointer(pointer, newValue.doubleValue(), dy));
        return new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(angle, from)),
                new KeyFrame(Duration.millis(650), new KeyValue(angle, to, Interpolator.EASE_BOTH)));
    }

    private List<Node> pointers() {
        List<Node> list = new ArrayList<>();
        if (frontPointer != null) {
            list.add(frontPointer);
        }
        if (rearPointer != null) {
            list.add(rearPointer);
        }
        return list;
    }

    private Label createPointer(String text, String styleClass) {
        Label label = new Label(text);
        label.setAlignment(Pos.CENTER);
        label.setMinSize(POINTER_W, POINTER_H);
        label.setPrefSize(POINTER_W, POINTER_H);
        label.getStyleClass().add(styleClass);
        layer.getChildren().add(label);
        return label;
    }

    @Override
    protected void redraw() {
        layer.getChildren().clear();
        frontPointer = null;
        rearPointer = null;
        int capacity = shown.capacity();
        double s = slotSize();
        slotBoxes = new Label[capacity];
        double indexRadius = ringRadius() - s / 2 - 14;

        for (int slot = 0; slot < capacity; slot++) {
            Integer value = shown.slots()[slot];
            slotBoxes[slot] = box(value == null ? "" : String.valueOf(value), slotX(slot), slotY(slot), s, s,
                    value == null ? "ds-slot" : "ds-element");
            double rad = Math.toRadians(angleOf(slot));
            caption(String.valueOf(slot), centerX() + indexRadius * Math.cos(rad) - 12,
                    centerY() + indexRadius * Math.sin(rad) - 9, 24, "ds-caption");
        }

        Label center = caption("CIRCULAR QUEUE\nsize " + shown.size() + " / " + capacity,
                centerX() - 55, centerY() - 18, 110, "ds-caption-strong");
        center.setTextAlignment(TextAlignment.CENTER);

        if (shown.size() > 0) {
            frontPointer = createPointer("FRONT", "ds-pointer");
            rearPointer = createPointer("REAR", "ds-pointer-alt");
            placePointer(frontPointer, angleOf(shown.front()), FRONT_DY);
            placePointer(rearPointer, angleOf(shown.rear()), REAR_DY);
        }
    }
}
