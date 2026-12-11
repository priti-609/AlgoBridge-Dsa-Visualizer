package com.dsavisualizer.controller;

import com.dsavisualizer.visualization.CollapsibleSection;
import com.dsavisualizer.visualization.Icons;
import com.dsavisualizer.visualization.Legend;
import com.dsavisualizer.visualization.ResponsiveGrid;
import com.dsavisualizer.visualization.StatusLabel;
import com.dsavisualizer.visualization.WorkbenchLayout;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

/**
 * Shared page structure and design kit for every module page.
 *
 * Every page has the same shape: a control panel on the left (sections divided by thin lines) and a stage on the
 * right (visualization, then the status and results). On a narrow window the panel moves above the stage.
 * Pages build their controls with panelSection / fieldGroup / buttonGrid ... and then call assemble().
 */
public abstract class AbstractStructureController {

    private static final double PANEL_WIDTH = 340;
    private static final double SIDE_BY_SIDE_BREAKPOINT = 900;

    protected final StatusLabel status = new StatusLabel();
    protected final Label elementsLabel = new Label();
    protected final Label detailsLabel = new Label();

    private final VBox content = new VBox(20);
    private final ScrollPane view = new ScrollPane(content);
    private VBox stage;

    protected AbstractStructureController() {
        elementsLabel.getStyleClass().add("elements-line");
        elementsLabel.setWrapText(true);
        detailsLabel.getStyleClass().add("details-line");
        detailsLabel.setWrapText(true);
        content.setPadding(new Insets(24, 28, 28, 28));
        content.getStyleClass().add("page-content");
        view.setFitToWidth(true);
        view.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    }

    public Node getView() {
        return view;
    }

    // ---------- page structure ----------

    /**
     * Builds the standard page body. legend may be null.
     *
     * @param controlPanel the left panel, made with controlPanel(...)
     * @param visualizer   whatever draws the picture
     */
    protected final void assemble(Node controlPanel, Node visualizer, Node legend) {
        Label title = new Label("Visualization");
        title.getStyleClass().add("stage-title");
        HBox header = new HBox(12, title);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("stage-header");
        if (legend != null) {
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            header.getChildren().addAll(spacer, legend);
        }
        VBox results = new VBox(8, status, elementsLabel, detailsLabel);
        results.getStyleClass().add("stage-results");

        stage = new VBox(header, visualizer, results);
        stage.getStyleClass().add("stage");
        content.getChildren().add(new WorkbenchLayout(controlPanel, stage, PANEL_WIDTH, SIDE_BY_SIDE_BREAKPOINT, 20));
    }

    /** Adds one more block below everything that is already on the page. */
    protected final void addSection(Node node) {
        content.getChildren().add(node);
    }

    /** A closed-by-default "About ..." section under the results: what the structure is and what each operation costs. */
    protected final void addLearningCard(String title, String intro, String... points) {
        Label introLabel = new Label(intro);
        introLabel.getStyleClass().add("card-text");
        introLabel.setWrapText(true);
        VBox body = new VBox(8, introLabel);
        for (String point : points) {
            Label line = new Label("\u2022  " + point);
            line.getStyleClass().add("card-text");
            line.setWrapText(true);
            body.getChildren().add(line);
        }
        CollapsibleSection about = new CollapsibleSection(title, body);
        if (stage != null) {
            stage.getChildren().add(about);
        } else {
            content.getChildren().add(about);
        }
    }

    // ---------- control panel kit ----------

    /** The left panel: sections stacked with a thin divider between them. */
    protected final VBox controlPanel(Node... sections) {
        VBox panel = new VBox();
        panel.getStyleClass().add("panel");
        for (int i = 0; i < sections.length; i++) {
            if (i > 0) {
                sections[i].getStyleClass().add("panel-section-divided");
            }
            panel.getChildren().add(sections[i]);
        }
        return panel;
    }

    /** One titled section of the control panel. */
    protected final VBox panelSection(String title, Node... body) {
        Label heading = new Label(title.toUpperCase());
        heading.getStyleClass().add("panel-title");
        VBox section = new VBox(10, heading);
        section.getChildren().addAll(body);
        section.getStyleClass().add("panel-section");
        return section;
    }

    /** A small bold label above an input field; the field fills the width. */
    protected final VBox fieldGroup(String label, TextField field) {
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("field-label");
        labelNode.setWrapText(true);
        field.setMaxWidth(Double.MAX_VALUE);
        return new VBox(4, labelNode, field);
    }

    /** Two or more field groups side by side with equal widths. */
    protected final HBox fieldRow(VBox... groups) {
        HBox row = new HBox(10);
        for (VBox group : groups) {
            group.setPrefWidth(10);
            group.setMinWidth(0);
            HBox.setHgrow(group, Priority.ALWAYS);
            row.getChildren().add(group);
        }
        return row;
    }

    /** A labelled input field with its own action button on the same line. */
    protected final VBox inputRow(String label, TextField field, Button button) {
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("field-label");
        labelNode.setWrapText(true);
        field.setMinWidth(60);
        field.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(field, Priority.ALWAYS);
        HBox row = new HBox(8, field, button);
        row.setAlignment(Pos.CENTER_LEFT);
        return new VBox(4, labelNode, row);
    }

    /** Buttons in two equal columns; a last single button spans the full width. */
    protected final GridPane buttonGrid(Button... buttons) {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        for (int c = 0; c < 2; c++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(50);
            column.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(column);
        }
        for (int i = 0; i < buttons.length; i++) {
            Button button = buttons[i];
            button.setMaxWidth(Double.MAX_VALUE);
            button.setMinWidth(0);
            GridPane.setHgrow(button, Priority.ALWAYS);
            boolean alone = i == buttons.length - 1 && buttons.length % 2 == 1;
            grid.add(button, i % 2, i / 2, alone ? 2 : 1, 1);
        }
        return grid;
    }

    /** Equal-size buttons that wrap onto a new line when there is not enough width. */
    protected final TilePane buttonRow(Button... buttons) {
        TilePane row = new TilePane(8, 8);
        for (Button button : buttons) {
            button.setMinWidth(110);
            button.setMaxWidth(Double.MAX_VALUE);
            row.getChildren().add(button);
        }
        return row;
    }

    protected final FlowPane legend(String... styleClassAndText) {
        return Legend.create(styleClassAndText);
    }

    // ---------- cards (used below the workbench) ----------

    /** A titled card containing the given nodes. */
    protected final VBox card(String title, Node... nodes) {
        Label heading = new Label(title);
        heading.getStyleClass().add("card-title");
        VBox card = new VBox(10, heading);
        card.getChildren().addAll(nodes);
        card.getStyleClass().add("card");
        return card;
    }

    /** A card with an optional numbered badge, a title, a short hint, then the content. */
    protected final VBox stepCard(String stepNumber, String title, String subtitle, Node... body) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");
        titleLabel.setWrapText(true);
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        if (stepNumber != null) {
            Label badge = new Label(stepNumber);
            badge.getStyleClass().add("step-badge");
            badge.setAlignment(Pos.CENTER);
            badge.setMinSize(26, 26);
            badge.setPrefSize(26, 26);
            badge.setMaxSize(26, 26);
            header.getChildren().add(badge);
        }
        header.getChildren().add(titleLabel);

        VBox card = new VBox(12, header);
        if (subtitle != null && !subtitle.isBlank()) {
            Label subtitleLabel = new Label(subtitle);
            subtitleLabel.getStyleClass().add("card-subtitle");
            subtitleLabel.setWrapText(true);
            card.getChildren().add(subtitleLabel);
        }
        card.getChildren().addAll(body);
        card.getStyleClass().add("card");
        return card;
    }

    protected final ResponsiveGrid explainGrid(Node... panels) {
        ResponsiveGrid grid = new ResponsiveGrid(320, 16, false);
        grid.getChildren().addAll(panels);
        return grid;
    }

    // ---------- basic controls ----------

    protected final TextField inputField(String prompt, double width) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefWidth(width);
        return field;
    }

    protected final Button primaryButton(String text, Runnable action) {
        return button(text, "action-button", action);
    }

    protected final Button secondaryButton(String text, Runnable action) {
        return button(text, "secondary-button", action);
    }

    /** The "Explain with AI" shortcut shown on the algorithm pages. */
    protected final Button aiButton(String text, Runnable action) {
        Button button = secondaryButton(text, action);
        button.getStyleClass().add("ai-button");
        button.setGraphic(Icons.of("sparkle", 16));
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    protected final Button dangerButton(String text, Runnable action) {
        return button(text, "danger-button", action);
    }

    private Button button(String text, String styleClass, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        button.setOnAction(e -> action.run());
        return button;
    }

    protected final Label hint(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("card-text");
        label.setWrapText(true);
        return label;
    }

    // ---------- error handling ----------

    protected final void run(Runnable operation) {
        run(operation, () -> { });
    }

    /**
     * Runs an operation and turns every failure into a message, so a button can never fail silently.
     * IllegalArgumentException = bad user input.
     * IllegalStateException = empty or full structure (onStateError, e.g. a shake animation, also runs).
     * Any other exception is a bug: it is shown to the user and printed to the console for the developer.
     */
    protected final void run(Runnable operation, Runnable onStateError) {
        try {
            operation.run();
        } catch (IllegalArgumentException ex) {
            status.error(ex.getMessage());
        } catch (IllegalStateException ex) {
            status.error(ex.getMessage());
            onStateError.run();
        } catch (RuntimeException ex) {
            status.error("Something unexpected went wrong (" + ex.getClass().getSimpleName() + "). Please try again; the technical details were printed to the console.");
            ex.printStackTrace();
        }
    }

    protected static String stateText(boolean empty, boolean full) {
        if (empty) {
            return "empty";
        }
        return full ? "full" : "has free space";
    }
}
