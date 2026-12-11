package com.dsavisualizer.visualization;

import com.dsavisualizer.service.AlgorithmInfo;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Beginner-friendly explanation of the selected algorithm: idea, steps and complexity. */
public class LearningPanel extends VBox {

    private final Label title = new Label();
    private final VBox body = new VBox(8);

    public LearningPanel() {
        super(8);
        getStyleClass().add("card");
        title.getStyleClass().add("card-title");
        getChildren().addAll(title, body);
    }

    public void show(AlgorithmInfo info) {
        title.setText("Learn: " + info.name());
        body.getChildren().clear();
        body.getChildren().add(heading("What is it?"));
        body.getChildren().add(text(info.introduction()));
        body.getChildren().add(heading("How does it work?"));
        body.getChildren().add(text(info.howItWorks()));
        body.getChildren().add(heading("Step by step"));
        for (int i = 0; i < info.stepByStep().size(); i++) {
            body.getChildren().add(text((i + 1) + ".  " + info.stepByStep().get(i)));
        }
        body.getChildren().add(heading("Complexity"));
        body.getChildren().add(text("Best case:  " + info.best()));
        body.getChildren().add(text("Average case:  " + info.average()));
        body.getChildren().add(text("Worst case:  " + info.worst()));
        body.getChildren().add(text("Space:  " + info.space()));
        body.getChildren().add(heading("Good to know"));
        body.getChildren().add(text(info.notes()));
    }

    private Label heading(String value) {
        Label label = new Label(value);
        label.getStyleClass().add("learn-heading");
        return label;
    }

    private Label text(String value) {
        Label label = new Label(value);
        label.getStyleClass().add("card-text");
        label.setWrapText(true);
        return label;
    }
}
