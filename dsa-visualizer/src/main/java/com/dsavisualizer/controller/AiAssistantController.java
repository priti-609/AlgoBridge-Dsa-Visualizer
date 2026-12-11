package com.dsavisualizer.controller;

import com.dsavisualizer.ai.AiException;
import com.dsavisualizer.ai.AiResults.CodeReview;
import com.dsavisualizer.ai.AiResults.Comparison;
import com.dsavisualizer.ai.AiResults.Complexity;
import com.dsavisualizer.ai.AiResults.Explanation;
import com.dsavisualizer.ai.AiResults.Issue;
import com.dsavisualizer.ai.AiResults.Side;
import com.dsavisualizer.ai.AiService;
import com.dsavisualizer.ai.ChatMessage;
import com.dsavisualizer.algorithms.AlgorithmRegistry;
import com.dsavisualizer.visualization.AiCards;
import com.dsavisualizer.visualization.AiLoadingView;
import com.dsavisualizer.visualization.ChatView;
import com.dsavisualizer.visualization.Icons;
import com.dsavisualizer.visualization.ResponsiveGrid;
import com.dsavisualizer.visualization.WorkbenchLayout;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * The AI Assistant page: five modes (Explain, Complexity, Review code, Compare, Ask) that share one layout,
 * the same control panel + stage structure as every other page.
 * Every Gemini call runs on a background thread; the page shows a loading animation and can cancel the request.
 */
public class AiAssistantController extends AbstractStructureController {

    private enum Mode {
        EXPLAIN("Explain"), COMPLEXITY("Complexity"), REVIEW("Review code"), COMPARE("Compare"), ASK("Ask");

        private final String label;

        Mode(String label) {
            this.label = label;
        }
    }

    /** A Gemini call that may throw AiException. */
    @FunctionalInterface
    private interface AiCall<T> {
        T run() throws AiException;
    }

    private static final double PANEL_WIDTH = 340;
    private static final double BREAKPOINT = 900;

    private static final ExecutorService EXECUTOR = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "gemini-request");
        thread.setDaemon(true);   // never keeps the application alive after the window is closed
        return thread;
    });

    private static final List<String> SUGGESTIONS = List.of(
            "What is recursion? Explain it simply.",
            "Stack vs Queue: what is the difference?",
            "Why is Quick Sort O(n²) in the worst case?",
            "When should I use a Binary Search Tree?");

    private static final String SAMPLE_CODE = """
            public static int[] bubbleSort(int[] arr) {
                for (int i = 0; i < arr.length; i++) {
                    for (int j = 0; j < arr.length - i; j++) {
                        if (arr[j] > arr[j + 1]) {
                            int temp = arr[j];
                            arr[j] = arr[j + 1];
                            arr[j + 1] = temp;
                        }
                    }
                }
                return arr;
            }
            """;

    private final AiService service;
    private final ComboBox<String> algorithmBox = topicBox("Bubble Sort");
    private final ComboBox<String> complexityBox = topicBox("Bubble Sort");   // its own node, value shared with algorithmBox
    private final ComboBox<String> firstBox = topicBox("Bubble Sort");
    private final ComboBox<String> secondBox = topicBox("Merge Sort");
    private final TextArea codeArea = new TextArea();
    private final TextArea chatInput = new TextArea();
    private final ChatView chat = new ChatView();
    private final Button sendButton = primaryButton("Send", this::sendChat);
    private final Button cancelButton = secondaryButton("Cancel", this::userCancel);
    private final Label modeBadge = new Label();
    private final VBox modeHost = new VBox();
    private final VBox results = new VBox(14);
    private final VBox stageBody = new VBox();
    private final VBox chatPane = new VBox();
    private final Map<Mode, Node> panels = new EnumMap<>(Mode.class);
    private final Map<Mode, ToggleButton> modeButtons = new EnumMap<>(Mode.class);
    private final List<ChatMessage> conversation = new ArrayList<>();

    private Mode mode = Mode.EXPLAIN;
    private Task<?> running;
    private Runnable lastAction;
    private boolean pendingQuestion;
    private boolean initialized;

    public AiAssistantController(AiService service) {
        this.service = Objects.requireNonNull(service);
        complexityBox.valueProperty().bindBidirectional(algorithmBox.valueProperty());   // one shared choice

        panels.put(Mode.EXPLAIN, explainPanel());
        panels.put(Mode.COMPLEXITY, complexityPanel());
        panels.put(Mode.REVIEW, reviewPanel());
        panels.put(Mode.COMPARE, comparePanel());
        panels.put(Mode.ASK, askPanel());

        results.setPadding(new Insets(18));
        results.setMinHeight(320);
        buildChatPane();

        Node panel = controlPanel(panelSection("Mode", modePicker()), modeHost, geminiSection());
        addSection(new WorkbenchLayout(panel, buildStage(), PANEL_WIDTH, BREAKPOINT, 20));

        modeButtons.get(Mode.EXPLAIN).setSelected(true);   // shows the first panel
    }

    // ---------- called by other pages ----------

    /** Opens Explain mode for the given algorithm and starts the explanation (used by the "Explain with AI" buttons). */
    public void explain(String algorithm) {
        if (!algorithmBox.getItems().contains(algorithm)) {
            algorithmBox.getItems().add(0, algorithm);
            complexityBox.getItems().add(0, algorithm);
        }
        algorithmBox.setValue(algorithm);
        modeButtons.get(Mode.EXPLAIN).setSelected(true);
        runExplain();
    }

    // ---------- page structure ----------

    private static ComboBox<String> topicBox(String initial) {
        List<String> topics = new ArrayList<>();
        AlgorithmRegistry.sortingAlgorithms().forEach(a -> topics.add(a.getName()));
        AlgorithmRegistry.searchAlgorithms().forEach(a -> topics.add(a.getName()));
        topics.addAll(List.of("Heap Sort", "Counting Sort", "Jump Search", "Breadth-First Search", "Depth-First Search",
                "Dijkstra's Algorithm", "Binary Search Tree", "Hash Table", "Linked List", "Stack", "Queue",
                "Recursion", "Dynamic Programming"));
        ComboBox<String> box = new ComboBox<>(FXCollections.observableArrayList(topics));
        box.setValue(initial);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setVisibleRowCount(10);
        box.getStyleClass().add("ai-combo");
        return box;
    }

    private Node modePicker() {
        ToggleGroup group = new ToggleGroup();
        FlowPane picker = new FlowPane(8, 8);
        for (Mode m : Mode.values()) {
            ToggleButton button = new ToggleButton(m.label);
            button.getStyleClass().addAll("segment-button", "segment-pill");
            button.setToggleGroup(group);
            button.setUserData(m);
            modeButtons.put(m, button);
            picker.getChildren().add(button);
        }
        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);   // one mode always stays selected
            } else {
                setMode((Mode) newToggle.getUserData());
            }
        });
        return picker;
    }

    private Node geminiSection() {
        Region dot = new Region();
        dot.getStyleClass().addAll("dot", service.isConfigured() ? "dot-green" : "dot-off");
        dot.setMinSize(8, 8);
        dot.setPrefSize(8, 8);
        dot.setMaxSize(8, 8);
        Label state = new Label(service.isConfigured() ? "Connected  ·  " + service.modelName() : "No API key found");
        state.getStyleClass().add("card-text");
        state.setWrapText(true);
        HBox row = new HBox(8, dot, state);
        row.setAlignment(Pos.CENTER_LEFT);
        return panelSection("Gemini", row,
                hint("Your questions and code are sent to Google's Gemini API to get an answer."));
    }

    private Node buildStage() {
        StackPane sparkle = new StackPane(Icons.of("sparkle", 18));
        sparkle.getStyleClass().add("ai-sparkle");
        Label title = new Label("AI Assistant");
        title.getStyleClass().add("stage-title");
        modeBadge.getStyleClass().add("chip");
        cancelButton.setGraphic(Icons.of("stop", 14));
        cancelButton.setVisible(false);
        cancelButton.managedProperty().bind(cancelButton.visibleProperty());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, sparkle, title, modeBadge, spacer, cancelButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("stage-header");

        VBox stage = new VBox(header, stageBody);
        stage.getStyleClass().add("stage");
        return stage;
    }

    private void setMode(Mode newMode) {
        if (initialized && newMode == mode) {
            return;   // clicking the selected mode again must not wipe the answer on screen
        }
        initialized = true;
        if (running != null && mode == Mode.ASK) {
            chat.hideTyping();
            dropPendingQuestion();
        }
        cancelRunning();
        mode = newMode;
        modeBadge.setText(newMode.label);
        modeHost.getChildren().setAll(panels.get(newMode));
        if (newMode == Mode.ASK) {
            stageBody.getChildren().setAll(chatPane);
        } else {
            stageBody.getChildren().setAll(results);
            showEmptyState();
        }
    }

    // ---------- mode panels ----------

    private Node explainPanel() {
        Button run = primaryButton("Explain step by step", this::runExplain);
        run.setGraphic(Icons.of("sparkle", 16));
        return panelSection("Explain an algorithm",
                labeled("Algorithm or data structure", algorithmBox), run,
                hint("Get the idea, the steps in plain language, a tiny worked example and the usual mistakes."));
    }

    private Node complexityPanel() {
        Button run = primaryButton("Explain complexity", this::runComplexity);
        run.setGraphic(Icons.of("clock", 16));
        return panelSection("Time and space complexity",
                labeled("Algorithm or data structure", complexityBox), run,
                hint("See best, average and worst case time, the space used, and why, with real numbers."));
    }

    private Node reviewPanel() {
        codeArea.setPromptText("Paste your Java code here...");
        codeArea.setPrefRowCount(12);
        codeArea.setWrapText(false);
        codeArea.getStyleClass().add("code-area");
        Label counter = new Label("0 / " + AiService.MAX_CODE_CHARS);
        counter.getStyleClass().add("card-subtitle");
        codeArea.textProperty().addListener((obs, oldText, newText) -> {
            counter.setText(newText.length() + " / " + AiService.MAX_CODE_CHARS);
            counter.getStyleClass().remove("ai-counter-over");
            if (newText.length() > AiService.MAX_CODE_CHARS) {
                counter.getStyleClass().add("ai-counter-over");
            }
        });
        Button review = primaryButton("Review my code", this::runReview);
        review.setGraphic(Icons.of("code", 16));
        review.disableProperty().bind(codeArea.textProperty().isEmpty());
        return panelSection("Code reviewer",
                labeled("Your Java code", codeArea), counter,
                buttonGrid(secondaryButton("Load sample", () -> codeArea.setText(SAMPLE_CODE)),
                        secondaryButton("Clear", () -> codeArea.clear()), review),
                hint("Finds mistakes and edge cases, suggests improvements and offers a cleaner version."));
    }

    private Node comparePanel() {
        Button run = primaryButton("Compare", this::runCompare);
        run.setGraphic(Icons.of("compare", 16));
        return panelSection("Compare two algorithms",
                labeled("First", firstBox), labeled("Second", secondBox), run,
                hint("Side by side: how each works, time, space and when to use it."));
    }

    private Node askPanel() {
        FlowPane chips = new FlowPane(8, 8);
        for (String suggestion : SUGGESTIONS) {
            Button chip = new Button(suggestion);
            chip.getStyleClass().add("suggestion-chip");
            chip.setWrapText(true);
            chip.setOnAction(e -> askQuestion(suggestion));
            chips.getChildren().add(chip);
        }
        Button clear = secondaryButton("Clear chat", this::resetChat);
        clear.setGraphic(Icons.of("trash", 14));
        return panelSection("Learning assistant", hint("Ask anything about data structures and algorithms."),
                chips, clear);
    }

    private VBox labeled(String label, Node field) {
        Label labelNode = new Label(label);
        labelNode.getStyleClass().add("field-label");
        return new VBox(4, labelNode, field);
    }

    private void buildChatPane() {
        chatInput.setPromptText("Ask a question...  (Enter to send, Shift+Enter for a new line)");
        chatInput.setPrefRowCount(2);
        chatInput.setWrapText(true);
        chatInput.getStyleClass().add("chat-input");
        chatInput.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ENTER && !e.isShiftDown()) {
                e.consume();
                sendChat();
            }
        });
        sendButton.setGraphic(Icons.of("send", 16));
        HBox.setHgrow(chatInput, Priority.ALWAYS);
        HBox inputBar = new HBox(10, chatInput, sendButton);
        inputBar.setAlignment(Pos.BOTTOM_LEFT);
        inputBar.getStyleClass().add("chat-input-bar");
        chatPane.getChildren().addAll(chat, inputBar);
        resetChat();
    }

    private void resetChat() {
        cancelRunning();
        conversation.clear();
        pendingQuestion = false;
        chat.clear();
        chat.addAssistant("Hi! I'm your DSA tutor. Ask me about **arrays, stacks, queues, linked lists, trees, sorting, "
                + "searching** or Big-O, and I'll explain it in simple words. Try one of the suggestions on the left.");
        if (!service.isConfigured()) {
            chat.addNotice("AI is turned off because no Gemini API key was found. Create a file named .env next to run.sh "
                    + "with the line GEMINI_API_KEY=your-key, then restart the app.", true);
        }
    }

    // ---------- running requests ----------

    private void runExplain() {
        String name = algorithmBox.getValue();
        execute(new AiLoadingView("Explaining " + name + "..."), this::runExplain,
                () -> service.explain(name), result -> showExplanation(name, result));
    }

    private void runComplexity() {
        String name = algorithmBox.getValue();
        execute(new AiLoadingView("Analysing the complexity of " + name + "..."), this::runComplexity,
                () -> service.complexity(name), result -> showComplexity(name, result));
    }

    private void runReview() {
        String code = codeArea.getText();
        execute(new AiLoadingView("Reviewing your code..."), this::runReview,
                () -> service.reviewCode(code), this::showReview);
    }

    private void runCompare() {
        String first = firstBox.getValue();
        String second = secondBox.getValue();
        execute(new AiLoadingView("Comparing " + first + " and " + second + "..."), this::runCompare,
                () -> service.compare(first, second), this::showComparison);
    }

    private void sendChat() {
        String question = chatInput.getText().trim();
        if (!question.isEmpty()) {
            askQuestion(question);
        }
    }

    private void askQuestion(String question) {
        if (running != null) {
            return;
        }
        chatInput.clear();
        conversation.add(ChatMessage.user(question));
        pendingQuestion = true;
        chat.addUser(question);
        chat.showTyping();
        List<ChatMessage> snapshot = List.copyOf(conversation);
        execute(null, null, () -> service.ask(snapshot), reply -> {
            pendingQuestion = false;
            chat.hideTyping();
            conversation.add(ChatMessage.model(reply));
            chat.addAssistant(reply);
        });
    }

    /**
     * Runs one Gemini call on a background thread.
     *
     * @param loading   shown in the results area while waiting (null for chat, which has its own typing dots)
     * @param retry     what "Try again" does after a temporary failure (null = no retry button)
     * @param work      the call itself
     * @param onSuccess draws the answer (runs on the JavaFX thread)
     */
    private <T> void execute(Node loading, Runnable retry, AiCall<T> work, Consumer<T> onSuccess) {
        cancelRunning();
        lastAction = retry;
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return work.run();
            }
        };
        task.setOnSucceeded(e -> {
            if (running != task) {
                return;   // cancelled or replaced in the meantime
            }
            running = null;
            setBusy(false);
            try {
                onSuccess.accept(task.getValue());
            } catch (RuntimeException ex) {
                showFailure(ex);
            }
        });
        task.setOnFailed(e -> {
            if (running != task) {
                return;
            }
            running = null;
            setBusy(false);
            showFailure(task.getException());
        });
        running = task;
        setBusy(true);
        if (loading != null) {
            results.getChildren().setAll(loading);
        }
        EXECUTOR.execute(task);
    }

    private void cancelRunning() {
        if (running != null) {
            Task<?> task = running;
            running = null;
            task.cancel(true);   // interrupts the HTTP call
        }
        setBusy(false);
    }

    private void userCancel() {
        if (running == null) {
            return;
        }
        cancelRunning();
        if (mode == Mode.ASK) {
            chat.hideTyping();
            dropPendingQuestion();
            chat.addNotice("Cancelled.", false);
        } else {
            results.getChildren().setAll(AiCards.notice("Cancelled",
                    "The request was cancelled. Press the button again whenever you are ready.", "info"));
        }
    }

    private void dropPendingQuestion() {
        if (pendingQuestion && !conversation.isEmpty()) {
            conversation.remove(conversation.size() - 1);   // the unanswered question is not part of the history
        }
        pendingQuestion = false;
    }

    private void setBusy(boolean busy) {
        modeHost.setDisable(busy);
        cancelButton.setVisible(busy);
        sendButton.setDisable(busy);
    }

    // ---------- failures ----------

    private void showFailure(Throwable error) {
        String title = "Something went wrong";
        String message;
        String tone = "error";
        boolean canRetry = false;
        AiException.Kind kind = null;
        if (error instanceof AiException ai) {
            kind = ai.getKind();
            message = ai.getMessage();
            switch (kind) {
                case CANCELLED -> {
                    return;
                }
                case MISSING_KEY -> title = "AI is not set up yet";
                case INVALID_KEY -> title = "API key problem";
                case RATE_LIMIT -> {
                    title = "Slow down a little";
                    canRetry = true;
                }
                case NETWORK -> {
                    title = "You seem to be offline";
                    canRetry = true;
                }
                case TIMEOUT -> {
                    title = "Gemini took too long";
                    canRetry = true;
                }
                case SERVER -> {
                    title = "Gemini is unavailable";
                    canRetry = true;
                }
                case BAD_RESPONSE -> {
                    title = "Unexpected answer";
                    canRetry = true;
                }
                case BLOCKED -> title = "Request blocked";
                case MODEL_NOT_FOUND -> title = "Model not found";
                case BAD_REQUEST -> title = "Request rejected";
                case INVALID_INPUT -> {
                    title = "Check your input";
                    tone = "warning";
                }
            }
        } else {
            message = "Something unexpected went wrong (" + error.getClass().getSimpleName()
                    + "). Please try again; the technical details were printed to the console.";
            error.printStackTrace();
        }

        if (mode == Mode.ASK) {
            chat.hideTyping();
            dropPendingQuestion();
            chat.addNotice(message, true);
            return;
        }
        List<Node> nodes = new ArrayList<>();
        if (kind == AiException.Kind.MISSING_KEY) {
            nodes.add(setupCard());
        } else {
            Runnable retry = lastAction;
            Node[] extra = canRetry && retry != null ? new Node[] {secondaryButton("Try again", retry)} : new Node[0];
            nodes.add(AiCards.notice(title, message, tone, extra));
        }
        show(nodes);
    }

    private Node setupCard() {
        VBox steps = AiCards.numberedList(List.of(
                "Create a free key at aistudio.google.com/apikey.",
                "In the project folder, create a file named .env with the line below. (Or set the GEMINI_API_KEY "
                        + "environment variable yourself.)",
                "Restart the app with run.sh (macOS and Linux) or run.bat (Windows)."));
        return AiCards.notice("Add your Gemini API key to turn on AI",
                "The visualizer works fully without it. The AI features need a free Gemini API key. "
                        + "The key stays on your computer and is never stored in the project.",
                "info", steps, AiCards.codeBlock("GEMINI_API_KEY=paste-your-key-here", ".env"));
    }

    private void showEmptyState() {
        List<Node> nodes = new ArrayList<>();
        if (!service.isConfigured()) {
            nodes.add(setupCard());
        }
        String text = switch (mode) {
            case EXPLAIN -> "Choose an algorithm on the left and press Explain. You get the core idea, the steps in plain "
                    + "language, a tiny worked example and the mistakes beginners make.";
            case COMPLEXITY -> "Choose an algorithm to see its best, average and worst case time and its space, with the "
                    + "reasoning and a concrete example.";
            case REVIEW -> "Paste a Java class or method. Gemini looks for bugs and edge cases, points out quality issues and "
                    + "shows an improved version. Press Load sample for a quick try.";
            case COMPARE -> "Pick two algorithms to see how they work, how fast they are, how much memory they need and "
                    + "when each one is the better choice.";
            case ASK -> "";
        };
        nodes.add(AiCards.card(mode.label, "sparkle", null, AiCards.paragraph(text)));
        show(nodes);
    }

    // ---------- showing answers ----------

    private void show(List<Node> nodes) {
        results.getChildren().setAll(nodes);
        AiCards.reveal(nodes);
    }

    private String subtitle(String what) {
        return what + "  ·  " + service.modelName();
    }

    private void showExplanation(String name, Explanation result) {
        List<Node> nodes = new ArrayList<>();
        nodes.add(AiCards.resultHeader(name, subtitle("Step-by-step explanation")));
        if (!result.overview().isBlank()) {
            nodes.add(AiCards.card("The idea", "sparkle", null, AiCards.paragraph(result.overview())));
        }
        if (!result.steps().isEmpty()) {
            nodes.add(AiCards.card("Step by step", "list", String.join("\n", numbered(result.steps())),
                    AiCards.numberedList(result.steps())));
        }
        if (!result.example().isBlank()) {
            nodes.add(AiCards.card("Worked example", "code", null, AiCards.paragraph(result.example())));
        }
        if (!result.pitfalls().isEmpty()) {
            nodes.add(AiCards.card("Common mistakes", "alert", null, AiCards.bulletList(result.pitfalls())));
        }
        if (!result.takeaway().isBlank()) {
            nodes.add(AiCards.card("Remember", "check", null, AiCards.paragraph(result.takeaway())));
        }
        show(nodes);
    }

    private static List<String> numbered(List<String> items) {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            lines.add((i + 1) + ". " + items.get(i));
        }
        return lines;
    }

    private void showComplexity(String name, Complexity result) {
        List<Node> nodes = new ArrayList<>();
        nodes.add(AiCards.resultHeader(name, subtitle("Time and space complexity")));
        ResponsiveGrid badges = new ResponsiveGrid(130, 10, true);
        badges.getChildren().addAll(
                AiCards.badge("Best case", result.best(), "good"),
                AiCards.badge("Average case", result.average(), "mid"),
                AiCards.badge("Worst case", result.worst(), "bad"),
                AiCards.badge("Extra space", result.space(), "space"));
        nodes.add(badges);
        addTextCard(nodes, "Why this running time", "clock", result.whyTime());
        addTextCard(nodes, "Why this much memory", "stack", result.whySpace());
        addTextCard(nodes, "Example with real numbers", "code", result.example());
        addTextCard(nodes, "Good to know", "check", result.tip());
        show(nodes);
    }

    private void addTextCard(List<Node> nodes, String title, String icon, String text) {
        if (!text.isBlank()) {
            nodes.add(AiCards.card(title, icon, null, AiCards.paragraph(text)));
        }
    }

    private void showReview(CodeReview review) {
        List<Node> nodes = new ArrayList<>();
        List<Issue> issues = new ArrayList<>(review.issues());
        issues.sort((a, b) -> Integer.compare(severityRank(a.severity()), severityRank(b.severity())));
        long errors = issues.stream().filter(i -> i.severity().equals("error")).count();
        long warnings = issues.stream().filter(i -> i.severity().equals("warning")).count();
        long tips = issues.size() - errors - warnings;

        nodes.add(AiCards.resultHeader("Code review", subtitle(issues.size() + (issues.size() == 1 ? " finding" : " findings"))));
        HBox pills = new HBox(8);
        pills.setAlignment(Pos.CENTER_LEFT);
        if (issues.isEmpty()) {
            pills.getChildren().add(AiCards.pill("NO ISSUES FOUND", "ai-pill-tip"));
        } else {
            if (errors > 0) {
                pills.getChildren().add(AiCards.pill(errors + (errors == 1 ? " ERROR" : " ERRORS"), "ai-pill-error"));
            }
            if (warnings > 0) {
                pills.getChildren().add(AiCards.pill(warnings + (warnings == 1 ? " WARNING" : " WARNINGS"), "ai-pill-warning"));
            }
            if (tips > 0) {
                pills.getChildren().add(AiCards.pill(tips + (tips == 1 ? " TIP" : " TIPS"), "ai-pill-tip"));
            }
        }
        nodes.add(AiCards.card("Summary", "check", null,
                AiCards.paragraph(review.summary().isBlank() ? "Review finished." : review.summary()), pills));
        issues.forEach(issue -> nodes.add(AiCards.issueCard(issue)));
        if (!review.improvements().isEmpty()) {
            nodes.add(AiCards.card("Ways to improve", "sparkle", null, AiCards.bulletList(review.improvements())));
        }
        if (!review.improvedCode().isBlank()) {
            nodes.add(AiCards.card("Improved version", "code", null, AiCards.codeBlock(review.improvedCode(), "java")));
        }
        show(nodes);
    }

    private static int severityRank(String severity) {
        return switch (severity) {
            case "error" -> 0;
            case "warning" -> 1;
            default -> 2;
        };
    }

    private void showComparison(Comparison result) {
        List<Node> nodes = new ArrayList<>();
        nodes.add(AiCards.resultHeader(result.nameA() + "  vs  " + result.nameB(), subtitle("Side-by-side comparison")));

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        double[] widths = {18, 41, 41};
        for (double width : widths) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(width);
            grid.getColumnConstraints().add(column);
        }
        grid.add(new Region(), 0, 0);
        grid.add(gridCell(result.nameA(), "ai-grid-title"), 1, 0);
        grid.add(gridCell(result.nameB(), "ai-grid-title"), 2, 0);
        String[] rows = {"How it works", "Time", "Space", "Best used for"};
        Side a = result.a();
        Side b = result.b();
        String[][] values = {{a.working(), b.working()}, {a.time(), b.time()}, {a.space(), b.space()},
                {a.useCases(), b.useCases()}};
        for (int r = 0; r < rows.length; r++) {
            grid.add(gridCell(rows[r], "ai-grid-head"), 0, r + 1);
            grid.add(gridCell(values[r][0].isBlank() ? "-" : values[r][0], "ai-grid-cell"), 1, r + 1);
            grid.add(gridCell(values[r][1].isBlank() ? "-" : values[r][1], "ai-grid-cell"), 2, r + 1);
        }
        nodes.add(AiCards.card("Comparison", "compare", null, grid));
        addTextCard(nodes, "Which should you choose?", "check", result.verdict());
        show(nodes);
    }

    private Label gridCell(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setMaxHeight(Double.MAX_VALUE);
        GridPane.setHgrow(label, Priority.ALWAYS);
        GridPane.setVgrow(label, Priority.ALWAYS);
        return label;
    }
}
