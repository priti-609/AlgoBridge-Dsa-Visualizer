package com.dsavisualizer.visualization;

import com.dsavisualizer.util.MarkdownBlocks;
import com.dsavisualizer.util.MarkdownBlocks.Block;
import com.dsavisualizer.util.MarkdownBlocks.Span;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/** Turns a chat answer written in light Markdown into JavaFX nodes that follow the app theme. */
public final class MarkdownView {

    private MarkdownView() {
    }

    public static VBox render(String markdown) {
        VBox box = new VBox(8);
        for (Block block : MarkdownBlocks.parse(markdown)) {
            box.getChildren().add(switch (block.type()) {
                case PARAGRAPH -> flow(block.text());
                case HEADING -> heading(block.text());
                case BULLET -> listRow("•", block.text());
                case NUMBERED -> listRow(block.label(), block.text());
                case CODE -> AiCards.codeBlock(block.text(), block.label());
            });
        }
        if (box.getChildren().isEmpty()) {
            box.getChildren().add(flow(markdown == null ? "" : markdown));
        }
        return box;
    }

    private static Node heading(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("learn-heading");
        label.setWrapText(true);
        return label;
    }

    private static Node listRow(String marker, String text) {
        Label markerLabel = new Label(marker);
        markerLabel.getStyleClass().add("ai-bullet");
        markerLabel.setMinWidth(20);
        TextFlow flow = flow(text);
        HBox.setHgrow(flow, Priority.ALWAYS);
        HBox row = new HBox(4, markerLabel, flow);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    private static TextFlow flow(String text) {
        TextFlow flow = new TextFlow();
        flow.setMinWidth(0);
        for (Span span : MarkdownBlocks.inline(text)) {
            Text piece = new Text(span.text());
            piece.getStyleClass().add("md-text");
            if (span.bold()) {
                piece.getStyleClass().add("md-bold");
            }
            if (span.code()) {
                piece.getStyleClass().add("md-code");
            }
            flow.getChildren().add(piece);
        }
        return flow;
    }
}
