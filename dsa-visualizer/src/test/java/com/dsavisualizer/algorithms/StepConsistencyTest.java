package com.dsavisualizer.algorithms;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Replays the recorded steps of every algorithm and checks that the picture really matches what happened:
 * a "swap" step really swaps those two bars, a "compare" step changes nothing, green (sorted) bars really are
 * in their final place, and the counters add up. This is what makes the visualization trustworthy.
 */
class StepConsistencyTest {

    private static int[] sortedCopy(int[] values) {
        int[] copy = values.clone();
        Arrays.sort(copy);
        return copy;
    }

    private static String text(int[] values) {
        return Arrays.toString(values);
    }

    private void verifySortingSteps(SortingAlgorithm algorithm, int[] data) {
        StepRecorder recorder = new StepRecorder(true);
        int[] result = algorithm.sort(data, recorder);
        int[] expected = sortedCopy(data);
        String label = algorithm.getName() + " on " + text(data);
        assertEquals(text(expected), text(result));

        List<AlgorithmStep> steps = recorder.getSteps();
        assertEquals(text(data), text(steps.get(0).values()));
        long compareSteps = 0;
        long swapSteps = 0;
        for (int k = 1; k < steps.size(); k++) {
            AlgorithmStep previous = steps.get(k - 1);
            AlgorithmStep current = steps.get(k);
            boolean isSwap = current.swaps() == previous.swaps() + 1;
            boolean isCompare = current.comparisons() == previous.comparisons() + 1;
            assertFalse(isSwap && isCompare);
            assertTrue(current.swaps() - previous.swaps() <= 1);
            assertTrue(current.comparisons() - previous.comparisons() <= 1);

            if (isSwap) {
                swapSteps++;
                assertEquals(2, current.swapping().length);
                int[] swapped = previous.values().clone();
                int i = current.swapping()[0];
                int j = current.swapping()[1];
                int temp = swapped[i];
                swapped[i] = swapped[j];
                swapped[j] = temp;
                assertEquals(text(swapped), text(current.values()));
            } else if (isCompare) {
                compareSteps++;
                assertTrue(current.comparing().length >= 1);
                assertEquals(text(previous.values()), text(current.values()));
                for (int index : current.comparing()) {
                    assertTrue(index >= 0 && index < data.length);
                }
            } else if (current.swapping().length == 1) {
                // a single write (merge sort): only that slot may change
                for (int i = 0; i < data.length; i++) {
                    if (i != current.swapping()[0]) {
                        assertEquals(previous.values()[i], current.values()[i]);
                    }
                }
            } else {
                assertEquals(text(previous.values()), text(current.values()));
            }

            for (int i = 0; i < data.length; i++) {
                if (previous.sorted()[i]) {
                    assertTrue(current.sorted()[i]);          // green never turns off
                }
                if (current.sorted()[i]) {
                    assertEquals(expected[i], current.values()[i]);   // green means: truly in its final place
                }
            }
            if (current.rangeLow() >= 0) {
                assertTrue(current.rangeLow() >= 0 && current.rangeHigh() < data.length);
            }
        }
        AlgorithmStep last = steps.get(steps.size() - 1);
        assertEquals(recorder.getComparisons(), compareSteps);
        assertEquals(recorder.getSwaps(), swapSteps);
        assertEquals(recorder.getComparisons(), last.comparisons());
        assertEquals(recorder.getSwaps(), last.swaps());
        assertEquals(recorder.getAccesses(), last.accesses());
    }

    @Test
    void sortingStepsAreAccurateOnManyRandomArrays() {
        Random random = new Random(11);
        for (int round = 0; round < 400; round++) {
            int[] data = new int[random.nextInt(16)];
            for (int i = 0; i < data.length; i++) {
                data[i] = random.nextInt(9);   // few distinct values, so duplicates are common
            }
            for (SortingAlgorithm algorithm : AlgorithmRegistry.sortingAlgorithms()) {
                verifySortingSteps(algorithm, data);
            }
        }
    }

    @Test
    void sortingStepsAreAccurateOnSortedReverseAndEqualInput() {
        int[][] cases = {{}, {5}, {1, 2, 3, 4, 5, 6}, {6, 5, 4, 3, 2, 1}, {4, 4, 4, 4}, {2, 1}, {1, 1, 2, 2, 1, 1}};
        for (int[] data : cases) {
            for (SortingAlgorithm algorithm : AlgorithmRegistry.sortingAlgorithms()) {
                verifySortingSteps(algorithm, data);
            }
        }
    }

    @Test
    void sortingNeverModifiesItsInput() {
        int[] data = {5, 3, 9, 1};
        for (SortingAlgorithm algorithm : AlgorithmRegistry.sortingAlgorithms()) {
            algorithm.sort(data, new StepRecorder(true));
            assertEquals("[5, 3, 9, 1]", text(data));
        }
    }

    @Test
    void linearSearchStepsVisitEveryIndexUpToTheMatch() {
        Random random = new Random(5);
        for (int round = 0; round < 200; round++) {
            int[] data = new int[1 + random.nextInt(12)];
            for (int i = 0; i < data.length; i++) {
                data[i] = random.nextInt(8);
            }
            int target = random.nextInt(10);
            StepRecorder recorder = new StepRecorder(true);
            int found = new LinearSearch().search(data, target, recorder);
            int expected = -1;
            for (int i = 0; i < data.length; i++) {
                if (data[i] == target) {
                    expected = i;
                    break;
                }
            }
            assertEquals(expected, found);
            int visited = 0;
            for (AlgorithmStep step : recorder.getSteps()) {
                if (step.comparing().length == 1) {
                    assertEquals(visited, step.comparing()[0]);   // indices are visited in order 0, 1, 2 ...
                    visited++;
                }
            }
            assertEquals(found >= 0 ? found + 1 : data.length, visited);
            assertEquals(visited, recorder.getComparisons());
        }
    }

    @Test
    void binarySearchKeepsTheTargetInsideTheShownRangeAndHalvesIt() {
        Random random = new Random(9);
        for (int round = 0; round < 300; round++) {
            int[] data = new int[random.nextInt(20)];
            for (int i = 0; i < data.length; i++) {
                data[i] = random.nextInt(15);
            }
            Arrays.sort(data);
            int target = random.nextInt(17);
            boolean present = Arrays.binarySearch(data, target) >= 0;
            StepRecorder recorder = new StepRecorder(true);
            int found = new BinarySearch().search(data, target, recorder);
            assertEquals(present, found >= 0);
            if (found >= 0) {
                assertEquals(target, data[found]);
            }
            int previousSize = Integer.MAX_VALUE;
            for (AlgorithmStep step : recorder.getSteps()) {
                if (step.rangeLow() >= 0 && present) {
                    boolean inside = false;
                    for (int i = Math.max(0, step.rangeLow()); i <= Math.min(data.length - 1, step.rangeHigh()); i++) {
                        inside |= data[i] == target;
                    }
                    assertTrue(inside);   // the range never throws the target away
                }
                if (step.rangeLow() >= 0) {
                    int size = step.rangeHigh() - step.rangeLow() + 1;
                    assertTrue(size <= previousSize);   // the range never grows
                    previousSize = size;
                    if (step.comparing().length == 1) {
                        int mid = step.comparing()[0];
                        assertTrue(mid >= step.rangeLow() && mid <= step.rangeHigh());
                    }
                }
            }
            assertTrue(recorder.getComparisons() <= 32 - Integer.numberOfLeadingZeros(Math.max(1, data.length)) + 1);
        }
    }
}
