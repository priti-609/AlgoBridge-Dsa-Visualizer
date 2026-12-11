package com.dsavisualizer.visualization;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;

/**
 * Base class of every visualizer. It owns the drawing layer, redraws when the
 * pane is resized, and guarantees that at most one animation runs at a time.
 *
 * Rule for subclasses: an animated method must call settle() FIRST. settle()
 * finishes the running animation and redraws the final state, so the picture
 * always matches the data structure even if the user clicks quickly.
 */
public abstract class AbstractVisualizer extends Pane {

    protected static final Duration STEP = Duration.millis(450);
    protected static final String VISITING = "ds-element-visiting";
    protected static final String VISITED = "ds-element-visited";
    protected static final String FOUND = "ds-element-found";

    protected final Pane layer = new Pane();
    private Animation running;
    private Runnable onSettled;

    protected AbstractVisualizer(double height) {
        getStyleClass().add("viz-pane");
        setMinHeight(height);
        setPrefHeight(height);
        getChildren().add(layer);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        widthProperty().addListener((obs, oldValue, newValue) -> refresh());
        heightProperty().addListener((obs, oldValue, newValue) -> refresh());
    }

    /** Draws the current (static) state from scratch. */
    protected abstract void redraw();

    /** Redraws only when idle and the pane has a real size. */
    protected final void refresh() {
        if (running == null && getWidth() > 1 && getHeight() > 1) {
            redraw();
        }
    }

    /** Starts an animation. settledAction runs when it ends or is cut short. */
    protected final void play(Animation animation, Runnable settledAction) {
        running = animation;
        onSettled = settledAction;
        animation.setOnFinished(e -> settle());
        animation.play();
    }

    /** Ends the running animation immediately and applies its final state. */
    public final void settle() {
        Animation animation = running;
        Runnable action = onSettled;
        running = null;
        onSettled = null;
        if (animation != null) {
            animation.stop();
        }
        layer.setTranslateX(0);
        if (action != null) {
            action.run();
        }
    }

    /** Horizontal shake used to signal overflow / underflow. */
    public void shake() {
        settle();
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(layer.translateXProperty(), 0)),
                new KeyFrame(Duration.millis(60), new KeyValue(layer.translateXProperty(), -12)),
                new KeyFrame(Duration.millis(120), new KeyValue(layer.translateXProperty(), 12)),
                new KeyFrame(Duration.millis(180), new KeyValue(layer.translateXProperty(), -8)),
                new KeyFrame(Duration.millis(240), new KeyValue(layer.translateXProperty(), 8)),
                new KeyFrame(Duration.millis(300), new KeyValue(layer.translateXProperty(), 0)));
        play(timeline, null);
    }

    // ---------- drawing helpers ----------

    protected Label box(String text, double x, double y, double w, double h, String... styleClasses) {
        Label label = new Label(text);
        label.setAlignment(Pos.CENTER);
        label.setMinSize(w, h);
        label.setPrefSize(w, h);
        label.setMaxSize(w, h);
        label.setLayoutX(x);
        label.setLayoutY(y);
        label.getStyleClass().addAll(styleClasses);
        layer.getChildren().add(label);
        return label;
    }

    protected Label caption(String text, double x, double y, double width, String styleClass) {
        Label label = new Label(text);
        label.setAlignment(Pos.CENTER);
        label.setMinWidth(width);
        label.setPrefWidth(width);
        label.setLayoutX(x);
        label.setLayoutY(y);
        label.getStyleClass().add(styleClass);
        layer.getChildren().add(label);
        return label;
    }

    // ---------- animation helpers ----------

    protected ParallelTransition enter(Node node, double fromX, double fromY) {
        TranslateTransition move = new TranslateTransition(STEP, node);
        move.setFromX(fromX);
        move.setFromY(fromY);
        move.setToX(0);
        move.setToY(0);
        move.setInterpolator(Interpolator.EASE_OUT);
        FadeTransition fade = new FadeTransition(STEP, node);
        fade.setFromValue(0);
        fade.setToValue(1);
        return new ParallelTransition(move, fade);
    }

    protected ParallelTransition exit(Node node, double toX, double toY) {
        TranslateTransition move = new TranslateTransition(STEP, node);
        move.setToX(toX);
        move.setToY(toY);
        move.setInterpolator(Interpolator.EASE_IN);
        FadeTransition fade = new FadeTransition(STEP, node);
        fade.setToValue(0);
        return new ParallelTransition(move, fade);
    }

    protected TranslateTransition slide(Node node, double dx, double dy) {
        TranslateTransition move = new TranslateTransition(STEP, node);
        move.setToX(dx);
        move.setToY(dy);
        move.setInterpolator(Interpolator.EASE_BOTH);
        return move;
    }

    protected ParallelTransition fade(List<? extends Node> nodes, double toOpacity, double millis) {
        ParallelTransition all = new ParallelTransition();
        for (Node node : nodes) {
            FadeTransition fade = new FadeTransition(Duration.millis(millis), node);
            fade.setToValue(toOpacity);
            all.getChildren().add(fade);
        }
        return all;
    }

    /** Grows the node slightly and back, twice as a "look here" pulse, then holds for a moment. */
    protected Animation pulse(Node node) {
        ScaleTransition grow = new ScaleTransition(Duration.millis(300), node);
        grow.setToX(1.12);
        grow.setToY(1.12);
        grow.setCycleCount(2);
        grow.setAutoReverse(true);
        return new SequentialTransition(grow, new PauseTransition(Duration.millis(500)));
    }

    /**
     * Highlights elements one after another (search or traversal).
     *
     * @param path        ids to visit in order (array index, list position or tree value)
     * @param foundId     id highlighted green at the end, or null
     * @param keepVisited true = visited elements stay marked (traversals); false = only the current one is marked
     * @param holdMillis  how long the final picture stays before the view is redrawn
     * @param nodeAt      finds the node for an id (may return null)
     * @param onVisit     called with each id as it is visited (may be null)
     * @param onDone      called after the last element (may be null)
     */
    protected Timeline visitSequence(List<Integer> path, Integer foundId, boolean keepVisited, double holdMillis,
                                     IntFunction<Node> nodeAt, IntConsumer onVisit, Runnable onDone) {
        Timeline timeline = new Timeline();
        double time = 0;
        for (int k = 0; k < path.size(); k++) {
            final int current = path.get(k);
            final Integer previous = k > 0 ? path.get(k - 1) : null;
            time += 500;
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(time), e -> {
                if (previous != null) {
                    leave(nodeAt.apply(previous), keepVisited);
                }
                Node node = nodeAt.apply(current);
                if (node != null) {
                    node.getStyleClass().add(VISITING);
                }
                if (onVisit != null) {
                    onVisit.accept(current);
                }
            }));
        }
        if (!path.isEmpty()) {
            time += 400;   // let the last highlight be seen
        }
        final Integer last = path.isEmpty() ? null : path.get(path.size() - 1);
        timeline.getKeyFrames().add(new KeyFrame(Duration.millis(time), e -> {
            if (last != null) {
                leave(nodeAt.apply(last), keepVisited);
            }
            if (foundId != null) {
                Node found = nodeAt.apply(foundId);
                if (found != null) {
                    found.getStyleClass().remove(VISITED);
                    found.getStyleClass().add(FOUND);
                }
            }
            if (onDone != null) {
                onDone.run();
            }
        }));
        if (holdMillis > 0) {
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(time + holdMillis)));
        }
        return timeline;
    }

    private void leave(Node node, boolean keepVisited) {
        if (node == null) {
            return;
        }
        node.getStyleClass().remove(VISITING);
        if (keepVisited && !node.getStyleClass().contains(VISITED)) {
            node.getStyleClass().add(VISITED);
        }
    }

    /** Adds a style class for a short time, then removes it. */
    protected void flash(Node node, String styleClass, double millis) {
        node.getStyleClass().add(styleClass);
        PauseTransition pause = new PauseTransition(Duration.millis(millis));
        pause.setOnFinished(e -> node.getStyleClass().remove(styleClass));
        pause.play();
    }
}
