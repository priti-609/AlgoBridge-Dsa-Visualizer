package com.dsavisualizer.controller;

import com.dsavisualizer.algorithms.AlgorithmRegistry;
import com.dsavisualizer.algorithms.AlgorithmStep;
import com.dsavisualizer.algorithms.SortingAlgorithm;
import com.dsavisualizer.algorithms.StepRecorder;
import com.dsavisualizer.service.AlgorithmInfo;
import com.dsavisualizer.service.PerformanceAnalyzer.Result;
import com.dsavisualizer.service.PerformanceAnalyzer;
import com.dsavisualizer.util.ArrayUtils;
import com.dsavisualizer.util.InputValidator;
import com.dsavisualizer.util.TextFormat;
import com.dsavisualizer.visualization.LearningPanel;
import com.dsavisualizer.visualization.PseudocodePanel;
import com.dsavisualizer.visualization.SortingVisualizer;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/** Sorting page: five algorithms, animated bars, pseudocode, statistics and a performance comparison. */
public class SortingController extends AbstractAlgorithmController {

    private final List<SortingAlgorithm> algorithms = AlgorithmRegistry.sortingAlgorithms();
    private final Random random = new Random();
    private final PerformanceAnalyzer analyzer = new PerformanceAnalyzer();
    private final SortingVisualizer visualizer = new SortingVisualizer();
    private final PseudocodePanel pseudocode = new PseudocodePanel();
    private final LearningPanel learning = new LearningPanel();
    private final TextField arrayField = inputField("e.g. 29, 10, 14, 37, 13", 280);
    private final TextField sizeField = inputField("Size (2-30)", 110);
    private final VBox comparisonResults = new VBox(10);

    private SortingAlgorithm selected = algorithms.get(0);
    private int[] data = new int[0];
    private List<AlgorithmStep> steps = List.of();
    private double measuredMicros;

    public SortingController() {
        this(null);
    }

    /** @param onExplainWithAi called with the selected algorithm's name when the user presses "Explain with AI" (null = no button) */
    public SortingController(Consumer<String> onExplainWithAi) {
        sizeField.setText("12");

        FlowPane picker = buildAlgorithmPicker(algorithms, algorithm -> {
            selected = algorithm;
            rebuild();
        });

        arrayField.setOnAction(e -> useCustomArray());
        sizeField.setOnAction(e -> useRandomArray());

        Node panel = controlPanel(
                algorithmSection(picker, onExplainWithAi),
                panelSection("Array input",
                        inputRow("Your numbers (2 to 30 numbers, each from 1 to 999)", arrayField,
                                primaryButton("Use my array", this::useCustomArray)),
                        inputRow("Size of a random array (2 - 30)", sizeField,
                                primaryButton("Random array", this::useRandomArray)),
                        hint("Separate the numbers with commas or spaces.")),
                buildPlaybackSection());
        assemble(panel, visualizer,
                legend("bar", "Normal", "bar-compare", "Comparing", "bar-swap", "Swapped / written",
                        "bar-marker", "Pivot / minimum / key", "bar-sorted", "Sorted"));
        addSection(explainGrid(pseudocode, learning));

        addSection(stepCard(null, "Compare algorithms on the same input",
                "Run all five algorithms on identical data and compare comparisons, swaps, accesses and time.",
                buttonRow(secondaryButton("Compare on my current array",
                                () -> showComparison(data.clone(), "your current array of " + data.length + " numbers")),
                        secondaryButton("Compare on 1000 random numbers",
                                () -> showComparison(ArrayUtils.randomArray(1000, 1, 999, random), "1000 random numbers"))),
                comparisonResults));

        loadData(ArrayUtils.randomArray(12, 5, 99, random));
    }

    private Node algorithmSection(FlowPane picker, Consumer<String> onExplainWithAi) {
        if (onExplainWithAi == null) {
            return panelSection("Algorithm", picker);
        }
        return panelSection("Algorithm", picker,
                aiButton("Explain with AI", () -> onExplainWithAi.accept(selected.getName())));
    }

    // ---------- data input ----------

    private void useCustomArray() {
        run(() -> {
            loadData(InputValidator.parseArray(arrayField.getText()));
            status.info("Your array was loaded. " + steps.size() + " steps were recorded. Press Play.");
        });
    }

    private void useRandomArray() {
        run(() -> {
            int size = InputValidator.parseArraySize(sizeField.getText());
            loadData(ArrayUtils.randomArray(size, 5, 99, random));
            status.info("A random array of " + size + " numbers was created. " + steps.size() + " steps were recorded. Press Play.");
        });
    }

    private void loadData(int[] values) {
        data = values.clone();
        arrayField.setText(TextFormat.joinNumbers(data));
        rebuild();
    }

    /** Runs the selected algorithm once (recording every step), then hands the steps to the player. */
    private void rebuild() {
        StepRecorder recorder = new StepRecorder(true);
        selected.sort(data, recorder);
        steps = recorder.getSteps();
        measuredMicros = analyzer.measure(selected, data, PerformanceAnalyzer.suggestedRepetitions(data.length)).microseconds();

        AlgorithmInfo info = AlgorithmInfo.of(selected.getName());
        pseudocode.show(info.pseudocode());
        learning.show(info);
        player.load(steps);   // stops any running animation and calls onInitial()
    }

    // ---------- playback callbacks ----------

    @Override
    protected void onInitial() {
        visualizer.showInitial(data);
        pseudocode.highlight(-1);
        status.info(selected.getName() + " is ready: " + steps.size() + " steps. Press Play, or use Next step.");
        updateStats(null);
    }

    @Override
    protected void onStep(AlgorithmStep step) {
        visualizer.showStep(step, Math.min(160, player.getDelayMillis() * 0.5));
        pseudocode.highlight(step.line());
        boolean last = step == steps.get(steps.size() - 1);
        if (last) {
            status.success(step.message());
        } else {
            status.info(step.message());
        }
        updateStats(step);
    }

    private void updateStats(AlgorithmStep step) {
        int[] shown = step == null ? data : step.values();
        long comparisons = step == null ? 0 : step.comparisons();
        long swaps = step == null ? 0 : step.swaps();
        long accesses = step == null ? 0 : step.accesses();
        elementsLabel.setText("Array: " + Arrays.toString(shown));
        detailsLabel.setText("Comparisons: " + comparisons + "     Swaps: " + swaps + "     Array accesses: " + accesses
                + "     Time (measured without animation): " + String.format("%.1f", measuredMicros) + " \u00b5s\n"
                + AlgorithmInfo.of(selected.getName()).name() + " complexity - best: "
                + TextFormat.shortComplexity(AlgorithmInfo.of(selected.getName()).best())
                + ", average: " + TextFormat.shortComplexity(AlgorithmInfo.of(selected.getName()).average())
                + ", worst: " + TextFormat.shortComplexity(AlgorithmInfo.of(selected.getName()).worst())
                + ", space: " + TextFormat.shortComplexity(AlgorithmInfo.of(selected.getName()).space()));
    }

    // ---------- performance comparison ----------

    private void showComparison(int[] input, String description) {
        List<Result> results = analyzer.compareSorting(algorithms, input, PerformanceAnalyzer.suggestedRepetitions(input.length));

        long fewestComparisons = Long.MAX_VALUE;
        double fastest = Double.MAX_VALUE;
        String fewestName = "";
        String fastestName = "";
        for (Result result : results) {
            if (result.comparisons() < fewestComparisons) {
                fewestComparisons = result.comparisons();
                fewestName = result.name();
            }
            if (result.microseconds() < fastest) {
                fastest = result.microseconds();
                fastestName = result.name();
            }
        }

        GridPane grid = new GridPane();
        grid.setVgap(2);
        double[] widths = {18, 14, 9, 14, 12, 26, 7};
        for (double width : widths) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(width);
            grid.getColumnConstraints().add(column);
        }
        String[] headers = {"Algorithm", "Comparisons", "Swaps", "Array accesses", "Time (\u00b5s)",
                "Time complexity best / average / worst", "Space"};
        for (int c = 0; c < headers.length; c++) {
            grid.add(cell(headers[c], "table-header"), c, 0);
        }
        for (int r = 0; r < results.size(); r++) {
            Result result = results.get(r);
            AlgorithmInfo info = result.info();
            grid.add(cell(result.name(), "table-cell-text"), 0, r + 1);
            grid.add(cell(String.valueOf(result.comparisons()),
                    result.name().equals(fewestName) ? "table-cell-best" : "table-cell-text"), 1, r + 1);
            grid.add(cell(String.valueOf(result.swaps()), "table-cell-text"), 2, r + 1);
            grid.add(cell(String.valueOf(result.accesses()), "table-cell-text"), 3, r + 1);
            grid.add(cell(String.format("%.1f", result.microseconds()),
                    result.name().equals(fastestName) ? "table-cell-best" : "table-cell-text"), 4, r + 1);
            grid.add(cell(TextFormat.shortComplexity(info.best()) + " / " + TextFormat.shortComplexity(info.average()) + " / "
                    + TextFormat.shortComplexity(info.worst()), "table-cell-text"), 5, r + 1);
            grid.add(cell(TextFormat.shortComplexity(info.space()), "table-cell-text"), 6, r + 1);
        }

        Label summary = new Label("Input: " + description + ".   Fewest comparisons: " + fewestName
                + ".   Fastest in this run: " + fastestName + ".");
        summary.getStyleClass().add("card-title");
        summary.setWrapText(true);
        Label note = new Label(PerformanceAnalyzer.TIMING_NOTE
                + " Merge Sort counts writes as array accesses and has 0 swaps because it does not swap.");
        note.getStyleClass().add("note-text");
        note.setWrapText(true);
        comparisonResults.getChildren().setAll(summary, grid, note);
        status.info("Comparison finished for " + description + ".");
    }

    private Label cell(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

}
