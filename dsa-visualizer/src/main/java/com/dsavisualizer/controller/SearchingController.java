package com.dsavisualizer.controller;

import com.dsavisualizer.algorithms.AlgorithmRegistry;
import com.dsavisualizer.algorithms.AlgorithmStep;
import com.dsavisualizer.algorithms.BinarySearch;
import com.dsavisualizer.algorithms.MergeSort;
import com.dsavisualizer.algorithms.SearchAlgorithm;
import com.dsavisualizer.algorithms.StepRecorder;
import com.dsavisualizer.service.AlgorithmInfo;
import com.dsavisualizer.service.PerformanceAnalyzer;
import com.dsavisualizer.util.ArrayUtils;
import com.dsavisualizer.util.InputValidator;
import com.dsavisualizer.util.TextFormat;
import com.dsavisualizer.visualization.ArrayVisualizer;
import com.dsavisualizer.visualization.LearningPanel;
import com.dsavisualizer.visualization.PseudocodePanel;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/** Searching page: Linear and Binary Search with step-by-step comparisons and pseudocode highlighting. */
public class SearchingController extends AbstractAlgorithmController {

    private final List<SearchAlgorithm> algorithms = AlgorithmRegistry.searchAlgorithms();
    private final Random random = new Random();
    private final PerformanceAnalyzer analyzer = new PerformanceAnalyzer();
    private final ArrayVisualizer visualizer = new ArrayVisualizer();
    private final PseudocodePanel pseudocode = new PseudocodePanel();
    private final LearningPanel learning = new LearningPanel();
    private final TextField arrayField = inputField("e.g. 4, 8, 15, 16, 23, 42", 280);
    private final TextField sizeField = inputField("Size (2-30)", 110);
    private final TextField targetField = inputField("Target value", 130);

    private SearchAlgorithm selected = algorithms.get(0);
    private int[] data = new int[0];
    private int target;
    private List<AlgorithmStep> steps = List.of();
    private double measuredMicros;

    public SearchingController() {
        this(null);
    }

    /** @param onExplainWithAi called with the selected algorithm's name when the user presses "Explain with AI" (null = no button) */
    public SearchingController(Consumer<String> onExplainWithAi) {
        sizeField.setText("12");

        FlowPane picker = buildAlgorithmPicker(algorithms, algorithm -> {
            selected = algorithm;
            refreshAfterChange();
        });

        arrayField.setOnAction(e -> useCustomArray());
        sizeField.setOnAction(e -> useRandomArray());
        targetField.setOnAction(e -> prepare());

        Node panel = controlPanel(
                algorithmSection(picker, onExplainWithAi),
                panelSection("Array input",
                        fieldGroup("Array values (2 to 30 numbers, each from 1 to 999)", arrayField),
                        buttonGrid(primaryButton("Use my array", this::useCustomArray),
                                primaryButton("Random array", this::useRandomArray),
                                secondaryButton("Sort array", this::sortArray)),
                        fieldGroup("Size of a random array (2 - 30)", sizeField),
                        hint("Binary Search only works on a sorted array: press \"Sort array\" first.")),
                panelSection("Search target",
                        inputRow("Target value", targetField, primaryButton("Set target", this::prepare)),
                        hint("Press Set target after you change the value.")),
                buildPlaybackSection());
        sizeField.setMaxWidth(120);   // after fieldGroup(), which lets fields stretch
        assemble(panel, visualizer,
                legend("ds-element", "Normal", "ds-element-visiting", "Being checked",
                        "ds-element-found", "Found", "ds-element ds-element-dim", "Outside the search range"));
        addSection(explainGrid(pseudocode, learning));

        loadData(ArrayUtils.randomArray(12, 1, 99, random), true);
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
        run(() -> loadData(InputValidator.parseArray(arrayField.getText()), false));
    }

    private void useRandomArray() {
        run(() -> loadData(ArrayUtils.randomArray(InputValidator.parseArraySize(sizeField.getText()), 1, 99, random), true));
    }

    private void sortArray() {
        data = new MergeSort().sort(data, new StepRecorder(false));
        arrayField.setText(TextFormat.joinNumbers(data));
        refreshAfterChange();
        status.info("The array is now sorted, so Binary Search can be used.");
    }

    private void loadData(int[] values, boolean pickTarget) {
        data = values.clone();
        arrayField.setText(TextFormat.joinNumbers(data));
        if (pickTarget) {
            targetField.setText(String.valueOf(data[data.length / 2]));   // a value that exists, so the demo works at once
        }
        refreshAfterChange();
    }

    private void refreshAfterChange() {
        if (targetField.getText().isBlank()) {
            steps = List.of();
            player.load(steps);
        } else {
            prepare();
        }
    }

    // ---------- build the steps for the chosen target ----------

    private void prepare() {
        try {
            int value = InputValidator.parseValue(targetField.getText());
            if (selected instanceof BinarySearch && !ArrayUtils.isSorted(data)) {
                throw new IllegalArgumentException("Binary Search needs a sorted array. Press \"Sort array\" first.");
            }
            StepRecorder recorder = new StepRecorder(true);
            selected.search(data, value, recorder);
            target = value;
            steps = recorder.getSteps();
            measuredMicros = analyzer.measureSearch(selected, data, value,
                    PerformanceAnalyzer.suggestedRepetitions(data.length)).microseconds();

            AlgorithmInfo info = AlgorithmInfo.of(selected.getName());
            pseudocode.show(info.pseudocode());
            learning.show(info);
            player.load(steps);
        } catch (IllegalArgumentException ex) {
            steps = List.of();
            player.load(steps);
            AlgorithmInfo info = AlgorithmInfo.of(selected.getName());
            pseudocode.show(info.pseudocode());
            learning.show(info);
            status.error(ex.getMessage());
        }
    }

    // ---------- playback callbacks ----------

    @Override
    protected void onInitial() {
        visualizer.show(data);
        pseudocode.highlight(-1);
        if (!steps.isEmpty()) {
            status.info(selected.getName() + " for " + target + " is ready: " + steps.size() + " steps. Press Play.");
        } else {
            status.info("Enter a target value and press \"Set target\".");
        }
        updateStats(null);
    }

    @Override
    protected void onStep(AlgorithmStep step) {
        visualizer.showStep(step);
        pseudocode.highlight(step.line());
        boolean last = step == steps.get(steps.size() - 1);
        if (last && step.foundIndex() >= 0) {
            status.success(step.message());
        } else if (last) {
            status.error(step.message());
        } else {
            status.info(step.message());
        }
        updateStats(step);
    }

    private void updateStats(AlgorithmStep step) {
        AlgorithmInfo info = AlgorithmInfo.of(selected.getName());
        elementsLabel.setText("Array: " + Arrays.toString(data) + (steps.isEmpty() ? "" : "     Target: " + target));
        long comparisons = step == null ? 0 : step.comparisons();
        long accesses = step == null ? 0 : step.accesses();
        String result = "";
        if (step != null && step == steps.get(steps.size() - 1)) {
            result = step.foundIndex() >= 0 ? "     Result: FOUND at index " + step.foundIndex() : "     Result: NOT FOUND";
        }
        detailsLabel.setText("Comparisons: " + comparisons + "     Array accesses: " + accesses
                + "     Time (measured without animation): " + String.format("%.2f", measuredMicros) + " \u00b5s" + result
                + "\nComplexity - best: " + TextFormat.shortComplexity(info.best()) + ", average: " + TextFormat.shortComplexity(info.average())
                + ", worst: " + TextFormat.shortComplexity(info.worst()) + ", space: " + TextFormat.shortComplexity(info.space())
                + "\n" + PerformanceAnalyzer.TIMING_NOTE);
    }

}
