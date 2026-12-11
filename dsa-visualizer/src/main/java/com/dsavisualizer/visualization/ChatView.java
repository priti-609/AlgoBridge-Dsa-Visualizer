package com.dsavisualizer.visualization;

import javafx.animation.Animation;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

/** The conversation area of the learning assistant: user bubbles on the right, Gemini's answers on the left. */
public class ChatView extends ScrollPane {

    private static final double USER_BUBBLE_MAX = 480;
    private static final double AI_BUBBLE_MAX = 620;

    private final VBox messages = new VBox(14);
    private final List<Animation> typingAnimations = new ArrayList<>();
    private Node typingRow;

    public ChatView() {
        super();
        messages.setPadding(new Insets(16, 18, 16, 18));
        messages.getStyleClass().add("chat-messages");
        setContent(messages);
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        setPrefHeight(420);
        setMinHeight(300);
        getStyleClass().add("chat-scroll");
        messages.heightProperty().addListener((obs, oldHeight, newHeight) -> setVvalue(1.0));   // follow the newest message
    }

    public void addUser(String text) {
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(USER_BUBBLE_MAX);
        bubble.getStyleClass().add("chat-bubble-user");
        HBox row = new HBox(bubble);
        row.setAlignment(Pos.CENTER_RIGHT);
        add(row);
    }

    public void addAssistant(String markdown) {
        VBox content = MarkdownView.render(markdown);
        content.setMaxWidth(AI_BUBBLE_MAX);
        content.getStyleClass().add("chat-bubble-ai");
        add(assistantRow(content));
    }

    /** A message that is not from the model: errors, cancellations. */
    public void addNotice(String text, boolean error) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setMaxWidth(AI_BUBBLE_MAX);
        label.getStyleClass().add(error ? "chat-notice-error" : "chat-notice");
        HBox row = new HBox(label);
        row.setAlignment(Pos.CENTER_LEFT);
        add(row);
    }

    public void showTyping() {
        hideTyping();
        HBox dots = new HBox(5);
        dots.setAlignment(Pos.CENTER);
        dots.getStyleClass().add("chat-bubble-ai");
        for (int i = 0; i < 3; i++) {
            Region dot = new Region();
            dot.getStyleClass().add("chat-dot");
            dot.setMinSize(8, 8);
            dot.setPrefSize(8, 8);
            dot.setMaxSize(8, 8);
            ScaleTransition bounce = new ScaleTransition(Duration.millis(450), dot);
            bounce.setFromX(0.6);
            bounce.setFromY(0.6);
            bounce.setToX(1.15);
            bounce.setToY(1.15);
            bounce.setDelay(Duration.millis(i * 150L));
            bounce.setCycleCount(Animation.INDEFINITE);
            bounce.setAutoReverse(true);
            bounce.play();
            typingAnimations.add(bounce);
            dots.getChildren().add(dot);
        }
        typingRow = assistantRow(dots);
        add(typingRow);
    }

    public void hideTyping() {
        typingAnimations.forEach(Animation::stop);   // never leave an endless animation running on a removed node
        typingAnimations.clear();
        if (typingRow != null) {
            messages.getChildren().remove(typingRow);
            typingRow = null;
        }
    }

    public void clear() {
        hideTyping();
        messages.getChildren().clear();
    }

    public int messageCount() {
        return messages.getChildren().size();
    }

    private Node assistantRow(Node bubble) {
        StackPane avatar = new StackPane(Icons.of("sparkle", 16));
        avatar.getStyleClass().add("ai-avatar");
        avatar.setMinSize(30, 30);
        avatar.setPrefSize(30, 30);
        avatar.setMaxSize(30, 30);
        VBox avatarColumn = new VBox(avatar);
        HBox row = new HBox(10, avatarColumn, bubble);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    private void add(Node row) {
        messages.getChildren().add(row);
        List<Node> one = new ArrayList<>();
        one.add(row);
        AiCards.reveal(one);
    }
}
