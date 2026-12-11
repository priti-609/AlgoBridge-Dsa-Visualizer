package com.dsavisualizer.algorithms;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects the statistics (and optionally the animation steps) of one algorithm run.
 *
 * With recording = true every call also stores a snapshot for the animation.
 * With recording = false only the counters change, so timing runs stay fast.
 * Algorithms build their message text only when isRecording() is true.
 */
public class StepRecorder {

    private static final int[] NONE = new int[0];

    private final boolean recording;
    private final List<AlgorithmStep> steps = new ArrayList<>();
    private boolean[] sorted = new boolean[0];
    private int rangeLow = -1;
    private int rangeHigh = -1;
    private int marker = -1;
    private int foundIndex = -1;
    private long comparisons;
    private long swaps;
    private long accesses;

    public StepRecorder(boolean recording) {
        this.recording = recording;
    }

    public boolean isRecording() {
        return recording;
    }

    /** Call once at the start of an algorithm: prepares the sorted flags and records the first step. */
    public void start(int[] a, String message) {
        sorted = new boolean[a.length];
        snapshot(a, NONE, NONE, -1, message);
    }

    /** Counts one comparison (reads = array reads it needed). i and j are highlighted; use -1 to skip one. */
    public void compare(int[] a, int i, int j, int reads, int line, String message) {
        comparisons++;
        accesses += reads;
        snapshot(a, indices(i, j), NONE, line, message);
    }

    /** Call AFTER swapping a[i] and a[j]. Counts one swap = 2 reads + 2 writes. */
    public void swap(int[] a, int i, int j, int line, String message) {
        swaps++;
        accesses += 4;
        snapshot(a, NONE, indices(i, j), line, message);
    }

    /** Call AFTER writing a[index]. Counts one array write. */
    public void write(int[] a, int index, int line, String message) {
        accesses++;
        snapshot(a, NONE, indices(index, -1), line, message);
    }

    /** A step that changes no counters (explanations, pass boundaries). */
    public void info(int[] a, int line, String message) {
        snapshot(a, NONE, NONE, line, message);
    }

    /** Counts reads/writes that happen without their own step (e.g. copying into a temporary array). */
    public void countAccesses(long count) {
        accesses += count;
    }

    public void markSorted(int index) {
        if (index >= 0 && index < sorted.length) {
            sorted[index] = true;
        }
    }

    public void markSortedRange(int low, int high) {
        for (int i = low; i <= high; i++) {
            markSorted(i);
        }
    }

    public void setRange(int low, int high) {
        rangeLow = low;
        rangeHigh = high;
    }

    public void clearRange() {
        rangeLow = -1;
        rangeHigh = -1;
    }

    public void setMarker(int index) {
        marker = index;
    }

    public void clearMarker() {
        marker = -1;
    }

    public void setFound(int index) {
        foundIndex = index;
    }

    /** Last step of a sorting run: everything is green. */
    public void finishSorting(int[] a, String message) {
        for (int i = 0; i < sorted.length; i++) {
            sorted[i] = true;
        }
        clearRange();
        clearMarker();
        snapshot(a, NONE, NONE, -1, message);
    }

    public List<AlgorithmStep> getSteps() {
        return steps;
    }

    public long getComparisons() {
        return comparisons;
    }

    public long getSwaps() {
        return swaps;
    }

    public long getAccesses() {
        return accesses;
    }

    private int[] indices(int i, int j) {
        if (!recording) {
            return NONE;
        }
        if (i >= 0 && j >= 0) {
            return new int[] {i, j};
        }
        if (i >= 0) {
            return new int[] {i};
        }
        return j >= 0 ? new int[] {j} : NONE;
    }

    private void snapshot(int[] a, int[] comparing, int[] swapping, int line, String message) {
        if (!recording) {
            return;
        }
        steps.add(new AlgorithmStep(a.clone(), comparing, swapping, sorted.clone(), line, message,
                comparisons, swaps, accesses, rangeLow, rangeHigh, marker, foundIndex));
    }
}
