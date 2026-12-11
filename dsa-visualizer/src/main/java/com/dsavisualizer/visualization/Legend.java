package com.dsavisualizer.visualization;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;

/** A row of small coloured squares with a caption, used to explain the colours of a visualization. */
public final class Legend {

    private Legend() {
    }

    /** Pairs of (style class, text). A style entry may hold several classes separated by spaces. */
    public static FlowPane create(String... styleClassAndText) {
        FlowPane legend = new FlowPane(14, 4);
        legend.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i + 1 < styleClassAndText.length; i += 2) {
            Label swatch = new Label();
            swatch.setMinSize(12, 12);
            swatch.setPrefSize(12, 12);
            swatch.setMaxSize(12, 12);
            swatch.getStyleClass().addAll(styleClassAndText[i].split(" "));
            swatch.getStyleClass().add("legend-swatch");
            Label text = new Label(styleClassAndText[i + 1]);
            text.getStyleClass().add("legend-text");
            HBox item = new HBox(6, swatch, text);
            item.setAlignment(Pos.CENTER_LEFT);
            legend.getChildren().add(item);
        }
        return legend;
    }
}
