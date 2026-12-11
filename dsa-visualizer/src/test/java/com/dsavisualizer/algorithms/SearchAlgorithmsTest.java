package com.dsavisualizer.algorithms;

import com.dsavisualizer.service.AlgorithmInfo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SearchAlgorithmsTest {

    private final LinearSearch linear = new LinearSearch();
    private final BinarySearch binary = new BinarySearch();

    @Test
    void linearSearchFindsFirstOccurrence() {
        int[] data = {4, 9, 2, 9, 7};
        assertEquals(1, linear.search(data, 9, new StepRecorder(false)));
        assertEquals(0, linear.search(data, 4, new StepRecorder(false)));
        assertEquals(4, linear.search(data, 7, new StepRecorder(false)));
    }

    @Test
    void linearSearchReturnsMinusOneWhenMissingOrEmpty() {
        assertEquals(-1, linear.search(new int[] {1, 2, 3}, 8, new StepRecorder(false)));
        assertEquals(-1, linear.search(new int[] {}, 8, new StepRecorder(false)));
    }

    @Test
    void linearSearchCountsComparisons() {
        StepRecorder found = new StepRecorder(false);
        linear.search(new int[] {5, 6, 7, 8}, 7, found);
        assertEquals(3, found.getComparisons());
        StepRecorder missing = new StepRecorder(false);
        linear.search(new int[] {5, 6, 7, 8}, 1, missing);
        assertEquals(4, missing.getComparisons());
    }

    @Test
    void binarySearchFindsEveryElementOfASortedArray() {
        int[] data = {1, 3, 5, 7, 9, 11, 13};
        for (int i = 0; i < data.length; i++) {
            assertEquals(i, binary.search(data, data[i], new StepRecorder(false)));
        }
    }

    @Test
    void binarySearchReturnsMinusOneWhenMissing() {
        int[] data = {1, 3, 5, 7};
        assertEquals(-1, binary.search(data, 0, new StepRecorder(false)));
        assertEquals(-1, binary.search(data, 4, new StepRecorder(false)));
        assertEquals(-1, binary.search(data, 100, new StepRecorder(false)));
        assertEquals(-1, binary.search(new int[] {}, 4, new StepRecorder(false)));
    }

    @Test
    void binarySearchWithDuplicatesReturnsAMatchingIndex() {
        int[] data = {2, 4, 4, 4, 9};
        int index = binary.search(data, 4, new StepRecorder(false));
        assertEquals(4, data[index]);
    }

    @Test
    void binarySearchRejectsUnsortedArray() {
        assertThrows(IllegalArgumentException.class,
                () -> binary.search(new int[] {3, 1, 2}, 1, new StepRecorder(false)));
    }

    @Test
    void binarySearchIsLogarithmic() {
        int[] data = new int[1000];
        for (int i = 0; i < data.length; i++) {
            data[i] = i * 2;
        }
        StepRecorder rec = new StepRecorder(false);
        binary.search(data, 1999, rec);   // missing (odd number)
        assertTrue(rec.getComparisons() <= 10);
    }

    @Test
    void searchStepsAreWellFormedAndReportTheFoundIndex() {
        int[] data = {1, 3, 5, 7, 9};
        for (SearchAlgorithm algorithm : AlgorithmRegistry.searchAlgorithms()) {
            StepRecorder rec = new StepRecorder(true);
            int index = algorithm.search(data, 7, rec);
            List<AlgorithmStep> steps = rec.getSteps();
            assertEquals(3, index);
            assertEquals(3, steps.get(steps.size() - 1).foundIndex());
            int lines = AlgorithmInfo.of(algorithm.getName()).pseudocode().size();
            for (AlgorithmStep step : steps) {
                assertTrue(step.line() >= -1 && step.line() < lines);
                assertTrue(step.message() != null && !step.message().isBlank());
            }
        }
    }

    @Test
    void notFoundRunEndsWithoutAFoundIndex() {
        StepRecorder rec = new StepRecorder(true);
        linear.search(new int[] {1, 2, 3}, 9, rec);
        assertEquals(-1, rec.getSteps().get(rec.getSteps().size() - 1).foundIndex());
    }
}
