package com.dsavisualizer.algorithms;

import com.dsavisualizer.service.AlgorithmInfo;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SortingAlgorithmsTest {

    private final List<SortingAlgorithm> all = AlgorithmRegistry.sortingAlgorithms();

    private static int[] sorted(int[] values) {
        int[] copy = values.clone();
        Arrays.sort(copy);
        return copy;
    }

    private void assertSortsCorrectly(int[] input) {
        for (SortingAlgorithm algorithm : all) {
            int[] original = input.clone();
            int[] result = algorithm.sort(input, new StepRecorder(false));
            assertEquals(Arrays.toString(sorted(original)), Arrays.toString(result));
            assertEquals(Arrays.toString(original), Arrays.toString(input));   // input untouched
        }
    }

    @Test
    void sortsEmptyAndSingleElementArrays() {
        assertSortsCorrectly(new int[] {});
        assertSortsCorrectly(new int[] {7});
    }

    @Test
    void sortsTwoElements() {
        assertSortsCorrectly(new int[] {2, 1});
        assertSortsCorrectly(new int[] {1, 2});
    }

    @Test
    void sortsAlreadySortedReverseAndAllEqualArrays() {
        assertSortsCorrectly(new int[] {1, 2, 3, 4, 5, 6});
        assertSortsCorrectly(new int[] {9, 8, 7, 6, 5, 4, 3});
        assertSortsCorrectly(new int[] {4, 4, 4, 4});
    }

    @Test
    void sortsArraysWithDuplicatesAndNegativeNumbers() {
        assertSortsCorrectly(new int[] {5, 3, 5, 1, 3, 5, 1});
        assertSortsCorrectly(new int[] {0, -3, 8, -3, 2, -10});
    }

    @Test
    void sortsManyRandomArrays() {
        Random random = new Random(42);
        for (int round = 0; round < 200; round++) {
            int[] data = new int[random.nextInt(40)];
            for (int i = 0; i < data.length; i++) {
                data[i] = random.nextInt(50) - 10;
            }
            assertSortsCorrectly(data);
        }
    }

    @Test
    void recordedAndSilentRunsReportTheSameCounters() {
        int[] data = {5, 2, 9, 1, 7, 3, 8, 2};
        for (SortingAlgorithm algorithm : all) {
            StepRecorder silent = new StepRecorder(false);
            StepRecorder recording = new StepRecorder(true);
            algorithm.sort(data, silent);
            algorithm.sort(data, recording);
            assertEquals(silent.getComparisons(), recording.getComparisons());
            assertEquals(silent.getSwaps(), recording.getSwaps());
            assertEquals(silent.getAccesses(), recording.getAccesses());
            assertTrue(silent.getSteps().isEmpty());
            assertFalse(recording.getSteps().isEmpty());
        }
    }

    @Test
    void lastStepIsSortedAndFullyGreenAndStepsAreWellFormed() {
        int[] data = {6, 3, 9, 1, 4, 8, 2};
        for (SortingAlgorithm algorithm : all) {
            StepRecorder rec = new StepRecorder(true);
            algorithm.sort(data, rec);
            List<AlgorithmStep> steps = rec.getSteps();
            AlgorithmStep last = steps.get(steps.size() - 1);
            assertEquals(Arrays.toString(sorted(data)), Arrays.toString(last.values()));
            for (boolean flag : last.sorted()) {
                assertTrue(flag);
            }
            int lines = AlgorithmInfo.of(algorithm.getName()).pseudocode().size();
            for (AlgorithmStep step : steps) {
                assertTrue(step.line() >= -1 && step.line() < lines);
                assertNotNullMessage(step);
                assertEquals(data.length, step.values().length);
            }
        }
    }

    private void assertNotNullMessage(AlgorithmStep step) {
        assertTrue(step.message() != null && !step.message().isBlank());
    }

    @Test
    void countersNeverDecreaseFromStepToStep() {
        int[] data = {6, 3, 9, 1, 4, 8, 2};
        for (SortingAlgorithm algorithm : all) {
            StepRecorder rec = new StepRecorder(true);
            algorithm.sort(data, rec);
            long comparisons = 0;
            long swaps = 0;
            long accesses = 0;
            for (AlgorithmStep step : rec.getSteps()) {
                assertTrue(step.comparisons() >= comparisons);
                assertTrue(step.swaps() >= swaps);
                assertTrue(step.accesses() >= accesses);
                comparisons = step.comparisons();
                swaps = step.swaps();
                accesses = step.accesses();
            }
        }
    }

    @Test
    void stepsOfInPlaceSortsAlwaysContainTheSameValues() {
        int[] data = {6, 3, 9, 1, 4, 8, 2, 3};
        for (SortingAlgorithm algorithm : all) {
            if (algorithm instanceof MergeSort) {
                continue;   // merge sort overwrites values while merging, so intermediate arrays may repeat values
            }
            StepRecorder rec = new StepRecorder(true);
            algorithm.sort(data, rec);
            for (AlgorithmStep step : rec.getSteps()) {
                assertEquals(Arrays.toString(sorted(data)), Arrays.toString(sorted(step.values())));
            }
        }
    }

    @Test
    void bubbleSortStopsEarlyOnSortedInput() {
        StepRecorder rec = new StepRecorder(false);
        new BubbleSort().sort(new int[] {1, 2, 3, 4, 5}, rec);
        assertEquals(4, rec.getComparisons());
        assertEquals(0, rec.getSwaps());
    }

    @Test
    void bubbleSortReverseInputNeedsAllSwaps() {
        StepRecorder rec = new StepRecorder(false);
        new BubbleSort().sort(new int[] {5, 4, 3, 2, 1}, rec);
        assertEquals(10, rec.getSwaps());
        assertEquals(10, rec.getComparisons());
    }

    @Test
    void selectionSortUsesAtMostNMinusOneSwapsAndFixedComparisons() {
        StepRecorder rec = new StepRecorder(false);
        new SelectionSort().sort(new int[] {5, 4, 3, 2, 1, 9, 7}, rec);
        assertTrue(rec.getSwaps() <= 6);
        assertEquals(21, rec.getComparisons());   // n(n-1)/2 for n = 7
        StepRecorder sortedInput = new StepRecorder(false);
        new SelectionSort().sort(new int[] {1, 2, 3, 4, 5, 6, 7}, sortedInput);
        assertEquals(21, sortedInput.getComparisons());
        assertEquals(0, sortedInput.getSwaps());
    }

    @Test
    void insertionSortBestAndWorstCase() {
        StepRecorder best = new StepRecorder(false);
        new InsertionSort().sort(new int[] {1, 2, 3, 4, 5}, best);
        assertEquals(4, best.getComparisons());
        assertEquals(0, best.getSwaps());
        StepRecorder worst = new StepRecorder(false);
        new InsertionSort().sort(new int[] {5, 4, 3, 2, 1}, worst);
        assertEquals(10, worst.getSwaps());
    }

    @Test
    void mergeSortHasNoSwapsAndStaysWithinNLogN() {
        int n = 16;
        int[] data = new int[n];
        for (int i = 0; i < n; i++) {
            data[i] = (i * 7) % 16;
        }
        StepRecorder rec = new StepRecorder(false);
        new MergeSort().sort(data, rec);
        assertEquals(0, rec.getSwaps());
        assertTrue(rec.getComparisons() <= (long) n * 4);   // n * log2(n)
    }

    @Test
    void quickSortOnSortedInputIsQuadratic() {
        StepRecorder rec = new StepRecorder(false);
        new QuickSort().sort(new int[] {1, 2, 3, 4, 5, 6, 7, 8}, rec);
        assertEquals(28, rec.getComparisons());   // n(n-1)/2 for n = 8
    }
}
