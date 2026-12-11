package com.dsavisualizer.visualization;

import javafx.animation.FadeTransition;
import javafx.beans.binding.Bindings;
import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/** A header you can click (or press with the keyboard) to show or hide extra content. Starts closed. */
public class CollapsibleSection extends VBox {

    private final VBox body = new VBox(8);
    private final Node chevron = Icons.of("chevron", 18);
    private boolean open;

    public CollapsibleSection(String title, Node... content) {
        Label label = new Label(title);
        label.getStyleClass().add("collapsible-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(8, label, spacer, chevron);
        row.setAlignment(Pos.CENTER_LEFT);

        Button header = new Button();
        header.setGraphic(row);
        header.setMaxWidth(Double.MAX_VALUE);
        header.getStyleClass().add("collapsible-header");
        row.prefWidthProperty().bind(Bindings.max(1, header.widthProperty().subtract(40)));   // never negative before the first layout
        header.setOnAction(e -> setOpen(!open));

        body.getChildren().addAll(content);
        body.getStyleClass().add("collapsible-body");
        body.setVisible(false);
        body.setManaged(false);
        getChildren().addAll(header, body);
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean value) {
        open = value;
        body.setVisible(open);
        body.setManaged(open);
        RotateTransition turn = new RotateTransition(Duration.millis(160), chevron);
        turn.setToAngle(open ? 180 : 0);
        turn.play();
        if (open) {
            FadeTransition fade = new FadeTransition(Duration.millis(200), body);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();
        }
    }
}
