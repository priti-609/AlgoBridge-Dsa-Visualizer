package com.dsavisualizer.visualization;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.List;

/** Shows pseudocode and highlights the line the algorithm is currently executing. */
public class PseudocodePanel extends VBox {

    private static final String ACTIVE = "code-line-active";
    private final List<Label> lines = new ArrayList<>();
    private final VBox codeBox = new VBox(2);

    public PseudocodePanel() {
        super(8);
        getStyleClass().add("card");
        Label title = new Label("Pseudocode");
        title.getStyleClass().add("card-title");
        getChildren().addAll(title, codeBox);
    }

    public void show(List<String> pseudocode) {
        lines.clear();
        codeBox.getChildren().clear();
        for (String text : pseudocode) {
            Label line = new Label(text);
            line.getStyleClass().add("code-line");
            line.setMaxWidth(Double.MAX_VALUE);
            line.setWrapText(true);
            lines.add(line);
            codeBox.getChildren().add(line);
        }
    }

    /** Highlights one line (0-based); use -1 to clear the highlight. */
    public void highlight(int lineIndex) {
        for (int i = 0; i < lines.size(); i++) {
            lines.get(i).getStyleClass().remove(ACTIVE);
            if (i == lineIndex) {
                lines.get(i).getStyleClass().add(ACTIVE);
            }
        }
    }
}
