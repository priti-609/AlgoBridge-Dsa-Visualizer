package com.dsavisualizer.controller;

import com.dsavisualizer.ai.AiService;
import com.dsavisualizer.util.ThemeManager.Theme;
import com.dsavisualizer.util.ThemeManager;
import com.dsavisualizer.visualization.Icons;
import com.dsavisualizer.visualization.Legend;
import com.dsavisualizer.visualization.ResponsiveGrid;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The application shell: sidebar navigation, top bar with the theme switch, and the Dashboard and Help pages.
 * Every module page is created once, on first use, and then kept so it remembers its data.
 */
public class DashboardController {

    /** Every page reachable from the sidebar. */
    public enum Page {
        DASHBOARD("Dashboard", "Overview of every module in the visualizer.",
                "Overview of every module.", "dashboard"),
        ARRAY("Array", "Create, insert, delete, update and search elements in an array.",
                "Insert, delete, update and search by index.", "array"),
        STACK("Stack", "Push, pop and peek with a highlighted TOP and overflow / underflow messages.",
                "Push, pop and peek with a TOP pointer.", "stack"),
        QUEUE("Queue", "Linear and circular queue with FRONT and REAR pointers.",
                "Linear and circular, with FRONT and REAR.", "queue"),
        LINKED_LIST("Linked List", "Singly linked list with insert, delete, search and traversal.",
                "Nodes, pointers and traversal.", "list"),
        BST("Binary Search Tree", "Insert, search, delete and four traversals on a tree.",
                "Insert, search, delete and 4 traversals.", "tree"),
        SORTING("Sorting Algorithms", "Bubble, Selection, Insertion, Merge and Quick sort, step by step.",
                "Bubble, selection, insertion, merge and quick sort.", "bars"),
        SEARCHING("Searching Algorithms", "Linear and Binary search with comparison counts.",
                "Linear and binary search, step by step.", "search"),
        AI("AI Assistant", "Explain algorithms, check complexity, review your code, compare and ask questions - powered by Gemini.",
                "Explain, review, compare and ask Gemini.", "sparkle"),
        HELP("Learning / Help", "How to use the visualizer and read its colours.",
                "How to use the visualizer and read its colours.", "book");

        private final String title;
        private final String description;
        private final String tagline;
        private final String icon;

        Page(String title, String description, String tagline, String icon) {
            this.title = title;
            this.description = description;
            this.tagline = tagline;
            this.icon = icon;
        }
    }

    private static final List<Page> DATA_STRUCTURE_PAGES =
            List.of(Page.ARRAY, Page.STACK, Page.QUEUE, Page.LINKED_LIST, Page.BST);
    private static final List<Page> ALGORITHM_PAGES = List.of(Page.SORTING, Page.SEARCHING);
    private static final List<Page> AI_PAGES = List.of(Page.AI);
    private static final List<Page> LEARN_PAGES = List.of(Page.HELP);

    private final ThemeManager themeManager;
    private final BorderPane root = new BorderPane();
    private final StackPane contentHost = new StackPane();
    private final Label pageTitle = new Label();
    private final Label pageSubtitle = new Label();
    private final Map<Page, Button> navButtons = new EnumMap<>(Page.class);
    private final Map<Page, Node> pageCache = new EnumMap<>(Page.class);
    private Page currentPage;
    private AiAssistantController aiController;

    public DashboardController(ThemeManager themeManager) {
        this.themeManager = Objects.requireNonNull(themeManager);
        root.getStyleClass().add("app-root");
        root.setLeft(buildSidebar());
        root.setCenter(buildMainArea());
        navigateTo(Page.DASHBOARD);
    }

    public BorderPane getRoot() {
        return root;
    }

    // ---------- Sidebar ----------

    private Node buildSidebar() {
        VBox sidebar = new VBox(2);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(230);

        StackPane mark = new StackPane(Icons.of("bars", 20));
        mark.getStyleClass().add("brand-mark");
        mark.setMinSize(36, 36);
        mark.setPrefSize(36, 36);
        mark.setMaxSize(36, 36);
        Label brand = new Label("DSA Visualizer");
        brand.getStyleClass().add("brand-title");
        Label tagline = new Label("Learn by watching it run");
        tagline.getStyleClass().add("brand-subtitle");
        HBox brandRow = new HBox(10, mark, new VBox(1, brand, tagline));
        brandRow.setAlignment(Pos.CENTER_LEFT);
        brandRow.getStyleClass().add("brand-row");

        sidebar.getChildren().addAll(brandRow, navButton(Page.DASHBOARD));
        addGroup(sidebar, "DATA STRUCTURES", DATA_STRUCTURE_PAGES);
        addGroup(sidebar, "ALGORITHMS", ALGORITHM_PAGES);
        addGroup(sidebar, "AI ASSISTANT", AI_PAGES);
        addGroup(sidebar, "LEARNING", LEARN_PAGES);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label version = new Label("v0.6.0  -  AI Assistant");
        version.getStyleClass().add("brand-subtitle");
        version.setPadding(new Insets(0, 0, 0, 17));
        sidebar.getChildren().addAll(spacer, version);
        return sidebar;
    }

    private void addGroup(VBox sidebar, String title, List<Page> pages) {
        Label label = new Label(title);
        label.getStyleClass().add("nav-section");
        sidebar.getChildren().add(label);
        pages.forEach(page -> sidebar.getChildren().add(navButton(page)));
    }

    private Button navButton(Page page) {
        Button button = new Button(page.title);
        button.setGraphic(Icons.of(page.icon));
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(button, new Insets(0, 12, 0, 0));
        button.setOnAction(e -> navigateTo(page));
        navButtons.put(page, button);
        return button;
    }

    // ---------- Main area ----------

    private Node buildMainArea() {
        pageTitle.getStyleClass().add("page-title");
        pageSubtitle.getStyleClass().add("page-subtitle");
        VBox titles = new VBox(2, pageTitle, pageSubtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(12, titles, spacer, buildThemeToggle());
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(contentHost, Priority.ALWAYS);
        return new VBox(topBar, contentHost);
    }

    private Button buildThemeToggle() {
        Button toggle = new Button();
        toggle.getStyleClass().add("theme-toggle");
        toggle.setTooltip(new Tooltip("Switch between light and dark theme"));
        Runnable update = () -> {
            boolean dark = themeManager.getTheme() == Theme.DARK;
            toggle.setText(dark ? "Switch to Light" : "Switch to Dark");
            toggle.setGraphic(Icons.of(dark ? "sun" : "moon"));
        };
        update.run();
        themeManager.themeProperty().addListener((obs, oldTheme, newTheme) -> update.run());
        toggle.setOnAction(e -> themeManager.toggle());
        return toggle;
    }

    // ---------- Navigation ----------

    private void navigateTo(Page page) {
        if (page == currentPage) {
            return;
        }
        currentPage = page;
        navButtons.forEach((p, button) -> {
            button.getStyleClass().remove("nav-button-active");
            if (p == page) {
                button.getStyleClass().add("nav-button-active");
            }
        });
        pageTitle.setText(page.title);
        pageSubtitle.setText(page.description);

        Node content = pageCache.computeIfAbsent(page, this::createPage);
        contentHost.getChildren().setAll(content);

        FadeTransition fade = new FadeTransition(Duration.millis(250), content);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    /** Builds a page once; the result is cached so a page keeps its data when you navigate away and back. */
    private Node createPage(Page page) {
        return switch (page) {
            case DASHBOARD -> buildDashboard();
            case HELP -> buildHelp();
            case ARRAY -> new ArrayController().getView();
            case STACK -> new StackController().getView();
            case QUEUE -> new QueueController().getView();
            case LINKED_LIST -> new LinkedListController().getView();
            case BST -> new BSTController().getView();
            case SORTING -> new SortingController(this::explainWithAi).getView();
            case SEARCHING -> new SearchingController(this::explainWithAi).getView();
            case AI -> aiPage().getView();
        };
    }

    // ---------- AI Assistant ----------

    /** The AI page is built on first use, with the key and model taken from the environment. */
    private AiAssistantController aiPage() {
        if (aiController == null) {
            aiController = new AiAssistantController(AiService.fromEnvironment());
        }
        return aiController;
    }

    /** Used by the "Explain with AI" buttons: opens the AI page and explains the given algorithm. */
    private void explainWithAi(String algorithmName) {
        navigateTo(Page.AI);
        aiPage().explain(algorithmName);
    }

    // ---------- Dashboard ----------

    private Node buildDashboard() {
        Label welcome = new Label("Welcome to DSA Visualizer");
        welcome.getStyleClass().add("welcome-title");
        Label intro = new Label("Pick a module and watch it run, one step at a time.");
        intro.getStyleClass().add("welcome-text");
        VBox header = new VBox(6, welcome, intro);
        header.setPadding(new Insets(0, 0, 4, 0));

        VBox content = new VBox(26, header,
                tileSection("Data Structures", "chip-violet", "dot-violet", DATA_STRUCTURE_PAGES),
                tileSection("Algorithms", "chip-amber", "dot-amber", ALGORITHM_PAGES),
                tileSection("AI Assistant", "chip-rose", "dot-rose", AI_PAGES),
                tileSection("Learn", "chip-green", "dot-green", LEARN_PAGES));
        content.setPadding(new Insets(24, 28, 28, 28));
        return scrollable(content);
    }

    private Node tileSection(String heading, String chipClass, String dotClass, List<Page> pages) {
        Region dot = new Region();
        dot.getStyleClass().addAll("dot", dotClass);
        dot.setMinSize(8, 8);
        dot.setPrefSize(8, 8);
        dot.setMaxSize(8, 8);
        Label title = new Label(heading);
        title.getStyleClass().add("section-title");
        HBox head = new HBox(8, dot, title);
        head.setAlignment(Pos.CENTER_LEFT);

        ResponsiveGrid tiles = new ResponsiveGrid(230, 12, true, false);
        pages.forEach(page -> tiles.getChildren().add(moduleTile(page, chipClass)));
        return new VBox(10, head, tiles);
    }

    private Node moduleTile(Page page, String chipClass) {
        StackPane iconChip = iconChip(page.icon, chipClass);
        Label title = new Label(page.title);
        title.getStyleClass().add("tile-title");
        title.setWrapText(true);
        Label text = new Label(page.tagline);
        text.getStyleClass().add("tile-text");
        text.setWrapText(true);

        HBox tile = new HBox(12, iconChip, new VBox(3, title, text));
        tile.setAlignment(Pos.TOP_LEFT);
        tile.getStyleClass().add("tile");
        tile.setCursor(Cursor.HAND);
        tile.setOnMouseClicked(e -> navigateTo(page));
        tile.setOnMouseEntered(e -> animateScale(tile, 1.02));
        tile.setOnMouseExited(e -> animateScale(tile, 1.0));
        return tile;
    }

    private StackPane iconChip(String icon, String chipClass) {
        StackPane chip = new StackPane(Icons.of(icon, 20));
        chip.getStyleClass().addAll("icon-chip", chipClass);
        chip.setMinSize(38, 38);
        chip.setPrefSize(38, 38);
        chip.setMaxSize(38, 38);
        return chip;
    }

    private void animateScale(Node node, double target) {
        ScaleTransition scale = new ScaleTransition(Duration.millis(150), node);
        scale.setToX(target);
        scale.setToY(target);
        scale.play();
    }

    // ---------- Help ----------

    private Node buildHelp() {
        ResponsiveGrid tips = new ResponsiveGrid(300, 12, true);
        tips.getChildren().addAll(
                helpCard("dashboard", "Finding your way",
                        "Use the sidebar, or click a tile on the Dashboard, to open a module. Every module keeps its data while you visit another page."),
                helpCard("moon", "Light and dark themes",
                        "Use the button at the top right to switch between the Light and Dark themes. The whole window changes at once."),
                helpCard("stack", "Stack, Queue and Linked List",
                        "Type a whole number from -999 to 999, then press an operation button (or Enter). Overflow, underflow and invalid input show a red message and the picture shakes."),
                helpCard("array", "Array and Binary Search Tree",
                        "On the Array page enter a value and an index, then insert, delete, update or search. On the Tree page insert values, search, delete, and run the four traversals. Visited nodes stay highlighted and the output is written below the picture."),
                helpCard("bars", "Sorting and Searching",
                        "Pick an algorithm, enter your own numbers or make a random array, then use Play, Pause, Resume, Previous, Next step, Reset and the speed slider. The highlighted pseudocode line shows what the algorithm is doing now."),
                helpCard("sparkle", "AI Assistant",
                        "Open AI Assistant in the sidebar (or press Explain with AI on the Sorting and Searching pages) to get "
                                + "explanations, complexity analysis, a code review, comparisons and answers to your questions. "
                                + "It needs a free Gemini API key; see the README."),
                helpCard("book", "Learn as you go",
                        "Every page has an About section (click it to open) with what the structure is and what each operation costs. Sorting and Searching also explain each algorithm in simple steps."));

        Label guideTitle = new Label("Colour guide");
        guideTitle.getStyleClass().add("card-title");
        Label guideText = new Label("The same colours mean the same thing on every page.");
        guideText.getStyleClass().add("card-text");
        VBox guide = new VBox(10, guideTitle, guideText,
                Legend.create("bar-compare", "Being compared", "bar-swap", "Swapped or written",
                        "bar-marker", "Pivot / minimum / key", "bar-sorted", "In its final place",
                        "ds-element-new", "New or found", "ds-element-highlight", "Highlighted / being checked",
                        "ds-element-visited", "Visited", "ds-element-removed", "Removed"));
        guide.getStyleClass().add("card");

        VBox content = new VBox(18, tips, guide);
        content.setPadding(new Insets(24, 28, 28, 28));
        return scrollable(content);
    }

    private Node helpCard(String icon, String heading, String body) {
        Label title = new Label(heading);
        title.getStyleClass().add("tile-title");
        title.setWrapText(true);
        Label text = new Label(body);
        text.getStyleClass().add("tile-text");
        text.setWrapText(true);
        HBox card = new HBox(12, iconChip(icon, "chip-violet"), new VBox(4, title, text));
        card.setAlignment(Pos.TOP_LEFT);
        card.getStyleClass().add("tile");
        return card;
    }

    private ScrollPane scrollable(Node content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        return scroll;
    }
}
