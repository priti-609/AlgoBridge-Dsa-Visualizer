package com.dsavisualizer.controller;

import com.dsavisualizer.algorithms.Algorithm;
import com.dsavisualizer.algorithms.AlgorithmStep;
import com.dsavisualizer.animation.AnimationController.State;
import com.dsavisualizer.animation.AnimationController;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import java.util.List;
import java.util.function.Consumer;

/**
 * Shared base of the Sorting and Searching pages: the playback control panel
 * (Play / Pause / Resume / Replay / Previous / Next / Reset / Speed) wired to an AnimationController.
 */
public abstract class AbstractAlgorithmController extends AbstractStructureController {

    protected final AnimationController player = new AnimationController(this::handleStep, this::handleInitial);

    private final Button playButton = primaryButton("Play", player::play);
    private final Button pauseButton = secondaryButton("Pause", player::pause);
    private final Button previousButton = secondaryButton("\u25C0 Previous", player::previous);
    private final Button nextButton = secondaryButton("Next step \u25B6", player::next);
    private final Button resetButton = dangerButton("Reset", player::reset);
    private final Slider speedSlider = new Slider(0.25, 8, 2);
    private final Label speedLabel = new Label();
    private final Label progressLabel = new Label();

    // The player calls these two. They run the page's own drawing code and then ALWAYS refresh the buttons,
    // so the controls are correct right after steps are loaded, after Reset, and after every step.
    private void handleStep(AlgorithmStep step) {
        onStep(step);
        refreshButtons();
    }

    private void handleInitial() {
        onInitial();
        refreshButtons();
    }

    /** Draw this step (never null). */
    protected abstract void onStep(AlgorithmStep step);

    /** Go back to the starting picture, before step 1. */
    protected abstract void onInitial();

    /** The "Playback" section of the control panel: Play / Pause / Previous / Next / Reset, speed and progress. */
    protected final VBox buildPlaybackSection() {
        speedSlider.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(speedSlider, Priority.ALWAYS);
        speedLabel.setMinWidth(100);
        speedLabel.getStyleClass().add("card-text");
        progressLabel.getStyleClass().add("card-text");
        speedSlider.valueProperty().addListener((obs, oldValue, newValue) -> applySpeed(newValue.doubleValue()));
        applySpeed(speedSlider.getValue());

        player.stateProperty().addListener((obs, oldState, newState) -> refreshButtons());
        player.positionProperty().addListener((obs, oldValue, newValue) -> refreshButtons());
        refreshButtons();

        HBox speedBox = new HBox(10, speedLabel, speedSlider);
        speedBox.setAlignment(Pos.CENTER_LEFT);
        return panelSection("Playback",
                buttonGrid(playButton, pauseButton, previousButton, nextButton, resetButton),
                speedBox,
                progressLabel);
    }

    /**
     * Pill buttons for choosing one algorithm (shared by the Sorting and Searching pages).
     * One algorithm always stays selected; onSelected runs whenever the choice changes.
     */
    @SuppressWarnings("unchecked")
    protected final <A extends Algorithm> FlowPane buildAlgorithmPicker(List<A> algorithms, Consumer<A> onSelected) {
        ToggleGroup group = new ToggleGroup();
        FlowPane picker = new FlowPane(8, 8);
        for (A algorithm : algorithms) {
            ToggleButton button = new ToggleButton(algorithm.getName());
            button.getStyleClass().addAll("segment-button", "segment-pill");
            button.setToggleGroup(group);
            button.setUserData(algorithm);
            picker.getChildren().add(button);
        }
        group.selectToggle(group.getToggles().get(0));
        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);   // one algorithm must always stay selected
            } else {
                onSelected.accept((A) newToggle.getUserData());
            }
        });
        return picker;
    }

    private void applySpeed(double value) {
        player.setSpeed(value);
        speedLabel.setText(String.format("Speed: %.2f\u00d7", value));
    }

    private void refreshButtons() {
        State state = player.getState();
        boolean hasSteps = player.hasSteps();
        playButton.setText(switch (state) {
            case PAUSED -> "Resume";
            case FINISHED -> "Replay";
            default -> "Play";
        });
        playButton.setDisable(!hasSteps || state == State.PLAYING);
        pauseButton.setDisable(state != State.PLAYING);
        previousButton.setDisable(!hasSteps || player.getPosition() == 0);
        nextButton.setDisable(!hasSteps || state == State.FINISHED);
        resetButton.setDisable(!hasSteps || (state == State.IDLE && player.getPosition() == 0));
        progressLabel.setText(hasSteps ? "Step " + player.getPosition() + " / " + player.getStepCount() : "No steps yet");
    }
}
