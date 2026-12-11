package com.dsavisualizer.visualization;

import javafx.animation.Animation;
import javafx.beans.binding.Bindings;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * "Gemini is thinking": a pulsing sparkle and shimmering placeholder lines.
 * The animations run only while the view is part of a visible scene, so a removed view costs nothing.
 */
public class AiLoadingView extends VBox {

    private static final double[] LINE_WIDTHS = {0.92, 0.78, 0.86, 0.55};

    private final Label message = new Label();
    private final List<Animation> animations = new ArrayList<>();

    public AiLoadingView(String text) {
        super(14);
        getStyleClass().addAll("ai-card", "ai-loading");
        message.setText(text);
        message.getStyleClass().add("ai-card-title");

        Node sparkle = Icons.of("sparkle", 22);
        StackPane sparkleBox = new StackPane(sparkle);
        sparkleBox.getStyleClass().add("ai-sparkle");
        sparkleBox.setMinSize(26, 26);
        sparkleBox.setPrefSize(26, 26);
        sparkleBox.setMaxSize(26, 26);
        ScaleTransition pulse = new ScaleTransition(Duration.millis(700), sparkleBox);
        pulse.setFromX(0.85);
        pulse.setFromY(0.85);
        pulse.setToX(1.18);
        pulse.setToY(1.18);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        animations.add(pulse);

        HBox header = new HBox(10, sparkleBox, message);
        header.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(header);

        for (int i = 0; i < LINE_WIDTHS.length; i++) {
            Region line = new Region();
            line.getStyleClass().add("ai-skeleton");
            line.setMinHeight(12);
            line.setPrefHeight(12);
            line.setMaxHeight(12);
            line.setMaxWidth(Region.USE_PREF_SIZE);
            line.prefWidthProperty().bind(Bindings.max(0, widthProperty().multiply(LINE_WIDTHS[i]).subtract(36)));
            FadeTransition shimmer = new FadeTransition(Duration.millis(850), line);
            shimmer.setFromValue(0.35);
            shimmer.setToValue(1.0);
            shimmer.setDelay(Duration.millis(i * 160L));
            shimmer.setCycleCount(Animation.INDEFINITE);
            shimmer.setAutoReverse(true);
            animations.add(shimmer);
            getChildren().add(line);
        }

        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                animations.forEach(Animation::stop);
            } else {
                animations.forEach(Animation::play);
            }
        });
    }

    public void setMessage(String text) {
        message.setText(text);
    }
}
