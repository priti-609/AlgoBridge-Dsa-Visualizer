package com.dsavisualizer.visualization;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

/** Creates small outline icons. Colour and stroke come from the ".icon" CSS class, so icons follow the theme. */
public final class Icons {

    private static final double GRID = 24;

    private Icons() {
    }

    public static Node of(String name) {
        return of(name, 18);
    }

    /** @param size width and height in pixels */
    public static Node of(String name, double size) {
        SVGPath path = new SVGPath();
        path.setContent(IconPaths.of(name));
        path.getStyleClass().add("icon");
        path.setScaleX(size / GRID);
        path.setScaleY(size / GRID);
        path.setMouseTransparent(true);
        StackPane box = new StackPane(path);
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        box.setMouseTransparent(true);
        return box;
    }
}
