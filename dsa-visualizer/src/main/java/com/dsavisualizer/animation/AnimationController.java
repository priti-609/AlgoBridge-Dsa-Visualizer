package com.dsavisualizer.animation;

import com.dsavisualizer.algorithms.AlgorithmStep;
import javafx.animation.PauseTransition;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.util.Duration;
import java.util.List;
import java.util.function.Consumer;

/**
 * Plays a list of algorithm steps with Play / Pause / Resume / Reset / Next / Previous and a speed setting.
 *
 * Timing uses one PauseTransition per tick (never Thread.sleep), so the window stays responsive.
 * Pause, reset and load simply stop the pending tick, so nothing keeps running in the background.
 * Every step is a full snapshot, which is why going backwards is as easy as going forwards.
 */
public class AnimationController {

    public enum State { IDLE, PLAYING, PAUSED, FINISHED }

    private static final double BASE_DELAY_MILLIS = 600;
    private static final double MIN_SPEED = 0.25;
    private static final double MAX_SPEED = 8;

    private final StepCursor cursor = new StepCursor();
    private final ObjectProperty<State> state = new SimpleObjectProperty<>(State.IDLE);
    private final IntegerProperty position = new SimpleIntegerProperty(0);   // number of steps shown so far
    private final Consumer<AlgorithmStep> onStep;
    private final Runnable onInitial;
    private double speed = 1.0;
    private PauseTransition tick;

    /**
     * @param onStep    called with the step to draw
     * @param onInitial called when the picture must go back to the starting state (before step 1)
     */
    public AnimationController(Consumer<AlgorithmStep> onStep, Runnable onInitial) {
        this.onStep = onStep;
        this.onInitial = onInitial;
    }

    public ObjectProperty<State> stateProperty() {
        return state;
    }

    public State getState() {
        return state.get();
    }

    public IntegerProperty positionProperty() {
        return position;
    }

    public int getPosition() {
        return position.get();
    }

    public int getStepCount() {
        return cursor.size();
    }

    public boolean hasSteps() {
        return cursor.hasSteps();
    }

    public double getDelayMillis() {
        return BASE_DELAY_MILLIS / speed;
    }

    /** Replaces the steps, stops anything that is running and shows the initial picture. */
    public void load(List<AlgorithmStep> steps) {
        stopTick();
        cursor.load(steps);
        position.set(0);
        state.set(State.IDLE);
        onInitial.run();
    }

    /** Starts from the beginning, or continues (Resume) from the current step. */
    public void play() {
        if (!cursor.hasSteps() || state.get() == State.PLAYING) {
            return;
        }
        if (cursor.isAtEnd()) {
            cursor.reset();
            position.set(0);
            onInitial.run();
        }
        state.set(State.PLAYING);
        advance();
    }

    public void pause() {
        if (state.get() == State.PLAYING) {
            stopTick();
            state.set(State.PAUSED);
        }
    }

    public void reset() {
        stopTick();
        cursor.reset();
        position.set(0);
        state.set(State.IDLE);
        onInitial.run();
    }

    /** Shows exactly one more step and pauses. */
    public void next() {
        if (!cursor.hasNext()) {
            return;
        }
        stopTick();
        show(cursor.next());
        state.set(cursor.hasNext() ? State.PAUSED : State.FINISHED);
    }

    /** Goes one step back and pauses. Going back from step 1 shows the initial picture. */
    public void previous() {
        if (!cursor.hasPrevious()) {
            return;
        }
        stopTick();
        AlgorithmStep step = cursor.previous();
        if (step == null) {
            position.set(0);
            state.set(State.IDLE);
            onInitial.run();
        } else {
            show(step);
            state.set(State.PAUSED);
        }
    }

    /** 0.25 (slow) to 8 (fast); takes effect immediately, even while playing. */
    public void setSpeed(double newSpeed) {
        speed = Math.max(MIN_SPEED, Math.min(MAX_SPEED, newSpeed));
        if (state.get() == State.PLAYING) {
            stopTick();
            scheduleTick();
        }
    }

    // ---------- internals ----------

    private void advance() {
        if (state.get() != State.PLAYING) {
            return;
        }
        if (cursor.hasNext()) {
            show(cursor.next());
        }
        if (cursor.hasNext()) {
            scheduleTick();
        } else {
            state.set(State.FINISHED);
        }
    }

    private void scheduleTick() {
        tick = new PauseTransition(Duration.millis(getDelayMillis()));
        tick.setOnFinished(e -> advance());
        tick.play();
    }

    private void stopTick() {
        if (tick != null) {
            tick.stop();
            tick = null;
        }
    }

    private void show(AlgorithmStep step) {
        position.set(cursor.getIndex() + 1);
        onStep.accept(step);
    }
}
