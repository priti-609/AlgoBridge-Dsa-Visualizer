package com.dsavisualizer.animation;

import com.dsavisualizer.algorithms.AlgorithmStep;
import java.util.List;

/**
 * Keeps track of which step is currently shown. It has no JavaFX code,
 * so it can be unit-tested; AnimationController adds the timing on top.
 * Index -1 means "before the first step" (the initial picture).
 */
public class StepCursor {

    private List<AlgorithmStep> steps = List.of();
    private int index = -1;

    public void load(List<AlgorithmStep> newSteps) {
        steps = List.copyOf(newSteps);
        index = -1;
    }

    public boolean hasSteps() {
        return !steps.isEmpty();
    }

    public int size() {
        return steps.size();
    }

    public int getIndex() {
        return index;
    }

    public boolean hasNext() {
        return index + 1 < steps.size();
    }

    public boolean hasPrevious() {
        return index >= 0;
    }

    public boolean isAtEnd() {
        return !steps.isEmpty() && index == steps.size() - 1;
    }

    public AlgorithmStep next() {
        if (!hasNext()) {
            throw new IllegalStateException("Already at the last step.");
        }
        return steps.get(++index);
    }

    /** Moves back one step. Returns null when that goes back to the initial picture. */
    public AlgorithmStep previous() {
        if (!hasPrevious()) {
            throw new IllegalStateException("Already at the start.");
        }
        index--;
        return index >= 0 ? steps.get(index) : null;
    }

    public void reset() {
        index = -1;
    }
}
