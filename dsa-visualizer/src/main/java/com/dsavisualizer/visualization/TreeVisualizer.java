package com.dsavisualizer.visualization;

import com.dsavisualizer.model.BSTModel;
import com.dsavisualizer.visualization.TreeLayout.Placed;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.shape.Line;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;

/**
 * Draws a binary search tree: circles for nodes and lines for edges.
 * Insert and delete first walk down the tree (highlighting each node), then the nodes glide to their new places.
 */
public class TreeVisualizer extends AbstractVisualizer {

    /** Largest tree the visualizer shows, so the picture stays readable. */
    public static final int MAX_NODES = 15;

    private static final double RADIUS = 20;
    private static final double LEVEL_GAP = 64;
    private static final double TOP = 50;

    private Map<Integer, Placed> shown = new LinkedHashMap<>();
    private final Map<Integer, Label> nodeLabels = new HashMap<>();
    private final List<Node> edges = new ArrayList<>();

    public TreeVisualizer() {
        super(340);
    }

    public void show(BSTModel model) {
        settle();
        shown = TreeLayout.compute(model.getRoot());
        ensureHeight(shown);
        refresh();
    }

    /** path = values compared on the way down; model = the tree AFTER the insert. */
    public void animateInsert(BSTModel after, List<Integer> path, int inserted) {
        settle();
        refresh();
        Map<Integer, Placed> next = TreeLayout.compute(after.getRoot());
        ensureHeight(next);
        int oldCount = shown.size();
        int newCount = next.size();

        List<Animation> moves = new ArrayList<>();
        for (Map.Entry<Integer, Label> entry : nodeLabels.entrySet()) {
            Placed oldPlace = shown.get(entry.getKey());
            Placed newPlace = next.get(entry.getKey());
            if (oldPlace != null && newPlace != null) {
                moves.add(slide(entry.getValue(), cx(newPlace, newCount) - cx(oldPlace, oldCount),
                        cy(newPlace) - cy(oldPlace)));
            }
        }
        Placed place = next.get(inserted);
        Label created = box(String.valueOf(inserted), cx(place, newCount) - RADIUS, cy(place) - RADIUS,
                2 * RADIUS, 2 * RADIUS, "ds-element", "ds-tree-node", "ds-element-new");
        ScaleTransition grow = new ScaleTransition(STEP, created);
        grow.setFromX(0.2);
        grow.setFromY(0.2);
        grow.setToX(1);
        grow.setToY(1);
        FadeTransition appear = new FadeTransition(STEP, created);
        appear.setFromValue(0);
        appear.setToValue(1);
        moves.add(grow);
        moves.add(appear);
        moves.add(fade(edges, 0, 250));

        Animation walk = visitSequence(path, null, false, 0, nodeLabels::get, null, null);
        play(new SequentialTransition(walk, new ParallelTransition(moves.toArray(new Animation[0]))), () -> {
            shown = next;
            redraw();
            fadeInEdges();
            Label label = nodeLabels.get(inserted);
            if (label != null) {
                flash(label, "ds-element-new", 900);
            }
        });
    }

    /** path = values compared on the way down; model = the tree AFTER the delete. */
    public void animateDelete(BSTModel after, List<Integer> path, int deleted) {
        settle();
        refresh();
        Map<Integer, Placed> next = TreeLayout.compute(after.getRoot());
        ensureHeight(next);
        int oldCount = shown.size();
        int newCount = next.size();

        List<Animation> moves = new ArrayList<>();
        for (Map.Entry<Integer, Label> entry : nodeLabels.entrySet()) {
            Placed oldPlace = shown.get(entry.getKey());
            Placed newPlace = next.get(entry.getKey());
            if (newPlace != null) {
                moves.add(slide(entry.getValue(), cx(newPlace, newCount) - cx(oldPlace, oldCount),
                        cy(newPlace) - cy(oldPlace)));
            } else {
                moves.add(exit(entry.getValue(), 0, -30));   // the deleted value
            }
        }
        moves.add(fade(edges, 0, 250));

        Runnable markRemoved = () -> {
            Label label = nodeLabels.get(deleted);
            if (label != null) {
                label.getStyleClass().remove(VISITING);
                label.getStyleClass().add("ds-element-removed");
            }
        };
        Animation walk = visitSequence(path, null, false, 300, nodeLabels::get, null, markRemoved);
        play(new SequentialTransition(walk, new ParallelTransition(moves.toArray(new Animation[0]))), () -> {
            shown = next;
            redraw();
            fadeInEdges();
        });
    }

    /**
     * Highlights values one after another (search or traversal).
     * keepVisited = true leaves visited nodes marked, which is what a traversal needs.
     */
    public void animateVisit(List<Integer> path, Integer foundValue, boolean keepVisited,
                             IntConsumer onVisit, Runnable onDone) {
        settle();
        refresh();
        play(visitSequence(path, foundValue, keepVisited, 1200, nodeLabels::get, onVisit, onDone), this::redraw);
    }

    // ---------- geometry ----------

    private void ensureHeight(Map<Integer, Placed> layout) {
        double needed = Math.max(400, TOP + TreeLayout.maxDepth(layout) * LEVEL_GAP + 110);
        setMinHeight(needed);
        setPrefHeight(needed);
    }

    private double unit(int count) {
        return Math.max(24, Math.min(80, (getWidth() - 100) / Math.max(1, count - 1)));
    }

    private double cx(Placed place, int count) {
        double total = (count - 1) * unit(count);
        return (getWidth() - total) / 2 + place.rank() * unit(count);
    }

    private double cy(Placed place) {
        return TOP + place.depth() * LEVEL_GAP;
    }

    private void fadeInEdges() {
        for (Node edge : edges) {
            edge.setOpacity(0);
        }
        fade(edges, 1, 300).play();
    }

    @Override
    protected void redraw() {
        layer.getChildren().clear();
        nodeLabels.clear();
        edges.clear();
        int count = shown.size();
        if (count == 0) {
            caption("The tree is empty. Insert a value to create the root.", 0, getHeight() / 2 - 10, getWidth(),
                    "ds-caption-strong");
            return;
        }
        for (Placed place : shown.values()) {
            if (place.parent() != null) {
                Placed parent = shown.get(place.parent());
                Line line = new Line(cx(parent, count), cy(parent), cx(place, count), cy(place));
                line.getStyleClass().add("ds-edge");
                layer.getChildren().add(line);
                edges.add(line);
            }
        }
        int levels = TreeLayout.maxDepth(shown) + 1;
        for (Placed place : shown.values()) {
            nodeLabels.put(place.value(), box(String.valueOf(place.value()), cx(place, count) - RADIUS,
                    cy(place) - RADIUS, 2 * RADIUS, 2 * RADIUS, "ds-element", "ds-tree-node"));
        }
        caption("BINARY SEARCH TREE  -  " + count + " node" + (count == 1 ? "" : "s") + ", " + levels
                        + " level" + (levels == 1 ? "" : "s"),
                0, getHeight() - 34, getWidth(), "ds-caption-strong");
    }
}
