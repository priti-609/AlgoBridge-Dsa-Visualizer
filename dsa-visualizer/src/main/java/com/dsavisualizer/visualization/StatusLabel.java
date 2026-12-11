package com.dsavisualizer.visualization;

import javafx.animation.FadeTransition;
import javafx.scene.control.Label;
import javafx.util.Duration;

/** One-line operation status with success / error / info colours and a short fade-in. */
public class StatusLabel extends Label {

    private static final String SUCCESS = "status-success";
    private static final String ERROR = "status-error";
    private static final String INFO = "status-info";

    public StatusLabel() {
        getStyleClass().add("status-label");
        setWrapText(true);
        setMaxWidth(Double.MAX_VALUE);
        info("Ready. Choose an operation.");
    }

    public void success(String message) {
        show(message, SUCCESS);
    }

    public void error(String message) {
        show(message, ERROR);
    }

    public void info(String message) {
        show(message, INFO);
    }

    private void show(String message, String styleClass) {
        getStyleClass().removeAll(SUCCESS, ERROR, INFO);
        getStyleClass().add(styleClass);
        setText(message);
        FadeTransition fade = new FadeTransition(Duration.millis(250), this);
        fade.setFromValue(0.2);
        fade.setToValue(1.0);
        fade.play();
    }
}
