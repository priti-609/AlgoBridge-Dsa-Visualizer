package com.dsavisualizer.visualization;

import javafx.animation.Animation;
import javafx.animation.ParallelTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import java.util.ArrayList;
import java.util.List;

/**
 * Draws a singly linked list: each node is a value box plus a "next" cell, with
 * arrows between nodes. Long lists wrap onto further rows.
 */
public class LinkedListVisualizer extends AbstractVisualizer {

    /** Largest list the visualizer shows, so the picture always stays readable. */
    public static final int MAX_NODES = 12;

    private static final double VALUE_W = 52;
    private static final double CELL_W = 22;
    private static final double NODE_H = 44;
    private static final double PITCH = 100;
    private static final double ROW_H = 100;

    private record NodeView(Pane root, Label value) {
    }

    private List<Integer> shown = new ArrayList<>();
    private final List<NodeView> nodeViews = new ArrayList<>();
    private final List<Node> decorations = new ArrayList<>();   // arrows, HEAD, NULL, indices

    public LinkedListVisualizer() {
        super(300);
    }

    public void show(List<Integer> items) {
        settle();
        shown = new ArrayList<>(items);
        refresh();
    }

    /** Inserts: later nodes slide along, the new node drops in, then the arrows are redrawn. */
    public void animateInsert(List<Integer> after, int index) {
        settle();
        refresh();
        List<Animation> parts = new ArrayList<>();
        for (int i = 0; i < nodeViews.size(); i++) {
            int target = i < index ? i : i + 1;
            parts.add(slide(nodeViews.get(i).root(), nodeX(target) - nodeX(i), nodeY(target) - nodeY(i)));
        }
        NodeView created = makeNode(String.valueOf(after.get(index)), index);
        created.value().getStyleClass().add("ds-element-new");
        parts.add(enter(created.root(), 0, -50));
        parts.add(fade(decorations, 0, 250));
        play(new ParallelTransition(parts.toArray(new Animation[0])), () -> {
            shown = new ArrayList<>(after);
            redraw();
            introduce(index);
        });
    }

    /** Deletes: the node lifts away, later nodes slide back, then the arrows are redrawn. */
    public void animateDelete(List<Integer> after, int index) {
        settle();
        refresh();
        if (index < 0 || index >= nodeViews.size()) {
            show(after);
            return;
        }
        List<Animation> parts = new ArrayList<>();
        for (int i = 0; i < nodeViews.size(); i++) {
            if (i == index) {
                NodeView removed = nodeViews.get(i);
                removed.value().getStyleClass().add("ds-element-removed");
                parts.add(exit(removed.root(), 0, -50));
            } else {
                int target = i < index ? i : i - 1;
                parts.add(slide(nodeViews.get(i).root(), nodeX(target) - nodeX(i), nodeY(target) - nodeY(i)));
            }
        }
        parts.add(fade(decorations, 0, 250));
        play(new ParallelTransition(parts.toArray(new Animation[0])), () -> {
            shown = new ArrayList<>(after);
            redraw();
            introduce(-1);
        });
    }

    /**
     * Highlights the given positions one after another (search or traversal).
     * foundIndex is highlighted green at the end, or pass -1 for none.
     * onDone runs when the last position has been visited.
     */
    public void animateVisit(List<Integer> path, int foundIndex, Runnable onDone) {
        settle();
        refresh();
        play(visitSequence(path, foundIndex >= 0 ? foundIndex : null, false, 900,
                i -> i >= 0 && i < nodeViews.size() ? nodeViews.get(i).value() : null, null, onDone),
                this::redraw);
    }

    // ---------- geometry ----------

    private int perRow() {
        return Math.max(1, (int) ((getWidth() - 50) / PITCH));
    }

    private double nodeX(int index) {
        return 30 + (index % perRow()) * PITCH;
    }

    private double nodeY(int index) {
        return 80 + (index / perRow()) * ROW_H;
    }

    private void introduce(int index) {
        for (Node node : decorations) {
            node.setOpacity(0);
        }
        fade(decorations, 1, 300).play();
        if (index >= 0 && index < nodeViews.size()) {
            flash(nodeViews.get(index).value(), "ds-element-new", 900);
        }
    }

    private NodeView makeNode(String text, int index) {
        Label value = new Label(text);
        value.setAlignment(Pos.CENTER);
        value.setMinSize(VALUE_W, NODE_H);
        value.setPrefSize(VALUE_W, NODE_H);
        value.setMaxSize(VALUE_W, NODE_H);
        value.getStyleClass().addAll("ds-element", "ds-node-value");

        Label next = new Label("\u2022");
        next.setAlignment(Pos.CENTER);
        next.setMinSize(CELL_W, NODE_H);
        next.setPrefSize(CELL_W, NODE_H);
        next.setMaxSize(CELL_W, NODE_H);
        next.setLayoutX(VALUE_W);
        next.getStyleClass().add("ds-next-cell");

        Pane root = new Pane(value, next);
        root.setLayoutX(nodeX(index));
        root.setLayoutY(nodeY(index));
        layer.getChildren().add(root);
        return new NodeView(root, value);
    }

    @Override
    protected void redraw() {
        layer.getChildren().clear();
        nodeViews.clear();
        decorations.clear();
        int n = shown.size();

        // Long lists wrap onto more rows: grow the pane so the last row and the caption always fit.
        double needed = Math.max(300, 80 + (n / perRow() + 1) * ROW_H + 50);
        if (Math.abs(getPrefHeight() - needed) > 0.5) {
            setMinHeight(needed);
            setPrefHeight(needed);
        }

        for (int i = 0; i < n; i++) {
            nodeViews.add(makeNode(String.valueOf(shown.get(i)), i));
        }
        decorations.add(box("NULL", nodeX(n), nodeY(n), VALUE_W + CELL_W, NODE_H, "ds-null"));
        for (int i = 0; i < n; i++) {
            connect(i);
            decorations.add(caption(String.valueOf(i), nodeX(i), nodeY(i) + NODE_H + 4,
                    VALUE_W + CELL_W, "ds-caption"));
        }
        decorations.add(caption("HEAD \u2193", nodeX(0) - 8, nodeY(0) - 28, VALUE_W + CELL_W + 16, "ds-pointer"));

        String text = n == 0
                ? "The list is empty. Insert a node to begin."
                : "SINGLY LINKED LIST  -  " + n + " node" + (n == 1 ? "" : "s");
        caption(text, 0, getHeight() - 40, getWidth(), "ds-caption-strong");
    }

    /** Arrow from node i to node i + 1 (which may be the NULL box); elbow arrow when the row changes. */
    private void connect(int i) {
        double startX = nodeX(i) + VALUE_W + CELL_W / 2;
        double startY = nodeY(i) + NODE_H / 2;
        double endX = nodeX(i + 1);
        double endY = nodeY(i + 1) + NODE_H / 2;
        if (i / perRow() == (i + 1) / perRow()) {
            arrow(startX, startY, endX - 2, endY);
        } else {
            double midY = nodeY(i) + NODE_H + (ROW_H - NODE_H) / 2;
            double elbowX = endX - 14;
            arrow(startX, startY, startX, midY, elbowX, midY, elbowX, endY, endX - 2, endY);
        }
    }

    private void arrow(double... points) {
        Polyline line = new Polyline(points);
        line.getStyleClass().add("ds-arrow");
        int n = points.length;
        double x2 = points[n - 2];
        double y2 = points[n - 1];
        double angle = Math.atan2(y2 - points[n - 3], x2 - points[n - 4]);
        double length = 9;
        Polygon head = new Polygon(
                x2, y2,
                x2 - length * Math.cos(angle - 0.45), y2 - length * Math.sin(angle - 0.45),
                x2 - length * Math.cos(angle + 0.45), y2 - length * Math.sin(angle + 0.45));
        head.getStyleClass().add("ds-arrow-head");
        layer.getChildren().addAll(line, head);
        decorations.add(line);
        decorations.add(head);
    }
}
