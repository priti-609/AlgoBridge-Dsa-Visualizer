package com.dsavisualizer.service;

import com.dsavisualizer.algorithms.AlgorithmRegistry;
import com.dsavisualizer.algorithms.StepRecorder;
import com.dsavisualizer.service.PerformanceAnalyzer.Result;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PerformanceAnalyzerTest {

    private final PerformanceAnalyzer analyzer = new PerformanceAnalyzer();

    @Test
    void comparesEveryAlgorithmOnTheSameInput() {
        int[] data = {5, 2, 9, 1, 7, 3};
        List<Result> results = analyzer.compareSorting(AlgorithmRegistry.sortingAlgorithms(), data, 3);
        assertEquals(5, results.size());
        for (Result result : results) {
            assertTrue(result.comparisons() > 0);
            assertTrue(result.microseconds() >= 0);
            StepRecorder check = new StepRecorder(false);
            AlgorithmRegistry.sortingAlgorithms().stream()
                    .filter(a -> a.getName().equals(result.name())).findFirst().get().sort(data, check);
            assertEquals(check.getComparisons(), result.comparisons());
            assertEquals(check.getSwaps(), result.swaps());
        }
    }

    @Test
    void doesNotModifyTheInputArray() {
        int[] data = {3, 1, 2};
        analyzer.compareSorting(AlgorithmRegistry.sortingAlgorithms(), data, 2);
        assertEquals("[3, 1, 2]", java.util.Arrays.toString(data));
    }

    @Test
    void measuresSearchAndTimingNoteIsPresent() {
        Result result = analyzer.measureSearch(AlgorithmRegistry.searchAlgorithms().get(0), new int[] {1, 2, 3}, 3, 3);
        assertEquals(3, result.comparisons());
        assertTrue(PerformanceAnalyzer.TIMING_NOTE.contains("not as a universal benchmark"));
    }

    @Test
    void suggestedRepetitionsAreSmallerForBigInputs() {
        assertTrue(PerformanceAnalyzer.suggestedRepetitions(1000) < PerformanceAnalyzer.suggestedRepetitions(10));
    }

    @Test
    void everyAlgorithmHasLearningText() {
        for (var algorithm : AlgorithmRegistry.sortingAlgorithms()) {
            AlgorithmInfo info = AlgorithmInfo.of(algorithm.getName());
            assertFalse(info.pseudocode().isEmpty());
            assertFalse(info.stepByStep().isEmpty());
        }
        for (var algorithm : AlgorithmRegistry.searchAlgorithms()) {
            assertFalse(AlgorithmInfo.of(algorithm.getName()).pseudocode().isEmpty());
        }
        assertThrows(IllegalArgumentException.class, () -> AlgorithmInfo.of("Nope"));
    }
}
