package com.dsavisualizer.visualization;

import com.dsavisualizer.ai.AiResults.Issue;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.util.List;

/** Builds the small building blocks of AI answers: cards, lists, badges, issue cards and code blocks. */
public final class AiCards {

    private AiCards() {
    }

    // ---------- cards ----------

    /** A titled card. Pass copyText = null for no Copy button. */
    public static VBox card(String title, String icon, String copyText, Node... body) {
        Label heading = new Label(title);
        heading.getStyleClass().add("ai-card-title");
        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        if (icon != null) {
            StackPane iconBox = new StackPane(Icons.of(icon, 16));
            iconBox.getStyleClass().add("ai-card-icon");
            header.getChildren().add(iconBox);
        }
        header.getChildren().add(heading);
        if (copyText != null && !copyText.isBlank()) {
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            header.getChildren().addAll(spacer, copyButton(copyText));
        }
        VBox card = new VBox(10, header);
        card.getChildren().addAll(body);
        card.getStyleClass().add("ai-card");
        return card;
    }

    /** The title block above a set of result cards. */
    public static VBox resultHeader(String title, String subtitle) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("ai-result-title");
        titleLabel.setWrapText(true);
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("card-subtitle");
        subtitleLabel.setWrapText(true);
        return new VBox(2, titleLabel, subtitleLabel);
    }

    /** A card for problems and notices. tone: "error", "warning" or "info". */
    public static VBox notice(String title, String message, String tone, Node... extra) {
        Label heading = new Label(title);
        heading.getStyleClass().add("ai-card-title");
        Label text = paragraph(message);
        StackPane iconBox = new StackPane(Icons.of("error".equals(tone) || "warning".equals(tone) ? "alert" : "sparkle", 16));
        iconBox.getStyleClass().addAll("ai-card-icon", "ai-tone-" + tone);
        HBox header = new HBox(8, iconBox, heading);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox card = new VBox(10, header, text);
        card.getChildren().addAll(extra);
        card.getStyleClass().addAll("ai-card", "ai-notice-" + tone);
        return card;
    }

    // ---------- text ----------

    public static Label paragraph(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("ai-text");
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

    public static VBox bulletList(List<String> items) {
        VBox list = new VBox(6);
        for (String item : items) {
            Label dot = new Label("•");
            dot.getStyleClass().add("ai-bullet");
            dot.setMinWidth(14);
            HBox row = new HBox(6, dot, growing(paragraph(item)));
            row.setAlignment(Pos.TOP_LEFT);
            list.getChildren().add(row);
        }
        return list;
    }

    public static VBox numberedList(List<String> items) {
        VBox list = new VBox(10);
        for (int i = 0; i < items.size(); i++) {
            Label number = new Label(String.valueOf(i + 1));
            number.getStyleClass().add("step-badge");
            number.setAlignment(Pos.CENTER);
            number.setMinSize(24, 24);
            number.setPrefSize(24, 24);
            number.setMaxSize(24, 24);
            HBox row = new HBox(10, number, growing(paragraph(items.get(i))));
            row.setAlignment(Pos.TOP_LEFT);
            list.getChildren().add(row);
        }
        return list;
    }

    private static Label growing(Label label) {
        HBox.setHgrow(label, Priority.ALWAYS);
        label.setMinWidth(0);
        return label;
    }

    // ---------- badges ----------

    /** A small stat tile such as "Worst case / O(n^2)". tone: "good", "mid", "bad" or "space". */
    public static VBox badge(String caption, String value, String tone) {
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("ai-badge-caption");
        Label valueLabel = new Label(value.isBlank() ? "-" : value);
        valueLabel.getStyleClass().add("ai-badge-value");
        valueLabel.setWrapText(true);
        VBox badge = new VBox(2, captionLabel, valueLabel);
        badge.getStyleClass().addAll("ai-badge", "ai-badge-" + tone);
        return badge;
    }

    public static Label pill(String text, String toneClass) {
        Label label = new Label(text);
        label.getStyleClass().addAll("ai-pill", toneClass);
        return label;
    }

    // ---------- code review issue ----------

    public static VBox issueCard(Issue issue) {
        String severity = issue.severity();
        Label pill = pill(severity.toUpperCase(), "ai-pill-" + severity);
        HBox header = new HBox(8, pill);
        header.setAlignment(Pos.CENTER_LEFT);
        if (!issue.line().isBlank()) {
            Label line = new Label("Line " + issue.line());
            line.getStyleClass().add("ai-line-ref");
            header.getChildren().add(line);
        }
        Label title = new Label(issue.title().isBlank() ? "Suggestion" : issue.title());
        title.getStyleClass().add("ai-card-title");
        title.setWrapText(true);
        VBox card = new VBox(8, header, title);
        if (!issue.explanation().isBlank()) {
            card.getChildren().add(paragraph(issue.explanation()));
        }
        if (!issue.fix().isBlank()) {
            Label fixLabel = new Label("How to fix");
            fixLabel.getStyleClass().add("learn-heading");
            card.getChildren().addAll(fixLabel, paragraph(issue.fix()));
        }
        card.getStyleClass().addAll("ai-card", "ai-issue", "ai-issue-" + severity);
        return card;
    }

    // ---------- code ----------

    /** A monospaced block with a Copy button. */
    public static VBox codeBlock(String code, String language) {
        Label lang = new Label(language == null || language.isBlank() ? "code" : language);
        lang.getStyleClass().add("ai-code-lang");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(8, lang, spacer, copyButton(code));
        header.setAlignment(Pos.CENTER_LEFT);
        Label text = new Label(code);
        text.getStyleClass().add("ai-code-text");
        text.setWrapText(true);
        text.setMaxWidth(Double.MAX_VALUE);
        VBox block = new VBox(6, header, text);
        block.getStyleClass().add("ai-code-block");
        return block;
    }

    // ---------- copy ----------

    public static Button copyButton(String textToCopy) {
        Button button = new Button("Copy");
        button.setGraphic(Icons.of("copy", 14));
        button.getStyleClass().add("ghost-button");
        button.setOnAction(e -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(textToCopy);
            Clipboard.getSystemClipboard().setContent(content);
            button.setText("Copied");
            button.setGraphic(Icons.of("check", 14));
            PauseTransition wait = new PauseTransition(Duration.millis(1500));
            wait.setOnFinished(done -> {
                button.setText("Copy");
                button.setGraphic(Icons.of("copy", 14));
            });
            wait.play();
        });
        return button;
    }

    // ---------- motion ----------

    /** Fades and slides the nodes in one after the other. Call it right after adding them to the scene graph. */
    public static void reveal(List<? extends Node> nodes) {
        for (int i = 0; i < nodes.size(); i++) {
            Node node = nodes.get(i);
            node.setOpacity(0);
            node.setTranslateY(10);
            Duration delay = Duration.millis(Math.min(i, 8) * 70);
            FadeTransition fade = new FadeTransition(Duration.millis(260), node);
            fade.setToValue(1);
            fade.setDelay(delay);
            TranslateTransition slide = new TranslateTransition(Duration.millis(260), node);
            slide.setToY(0);
            slide.setDelay(delay);
            fade.play();
            slide.play();
        }
    }
}
