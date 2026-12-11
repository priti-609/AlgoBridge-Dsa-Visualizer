package com.dsavisualizer.service;

import com.dsavisualizer.algorithms.SearchAlgorithm;
import com.dsavisualizer.algorithms.SortingAlgorithm;
import com.dsavisualizer.algorithms.StepRecorder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Measures counters and running time of algorithms WITHOUT animation or step recording.
 * Time is the median of several runs after a short warm-up.
 */
public class PerformanceAnalyzer {

    public static final String TIMING_NOTE =
            "Measured time depends on your computer, the Java warm-up and other running programs, and it includes the "
                    + "small cost of counting. Use it to compare algorithms on the same input, not as a universal benchmark. "
                    + "The counts (comparisons, swaps, accesses) do not depend on your computer.";

    public record Result(String name, long comparisons, long swaps, long accesses, double microseconds,
                         AlgorithmInfo info) {
    }

    public Result measure(SortingAlgorithm algorithm, int[] data, int repetitions) {
        StepRecorder counter = new StepRecorder(false);
        algorithm.sort(data, counter);
        double micros = medianMicros(repetitions, () -> algorithm.sort(data, new StepRecorder(false)));
        return new Result(algorithm.getName(), counter.getComparisons(), counter.getSwaps(),
                counter.getAccesses(), micros, AlgorithmInfo.of(algorithm.getName()));
    }

    public Result measureSearch(SearchAlgorithm algorithm, int[] data, int target, int repetitions) {
        StepRecorder counter = new StepRecorder(false);
        algorithm.search(data, target, counter);
        double micros = medianMicros(repetitions, () -> algorithm.search(data, target, new StepRecorder(false)));
        return new Result(algorithm.getName(), counter.getComparisons(), counter.getSwaps(),
                counter.getAccesses(), micros, AlgorithmInfo.of(algorithm.getName()));
    }

    /** Runs every algorithm on a copy of the same data. */
    public List<Result> compareSorting(List<SortingAlgorithm> algorithms, int[] data, int repetitions) {
        List<Result> results = new ArrayList<>();
        for (SortingAlgorithm algorithm : algorithms) {
            results.add(measure(algorithm, data.clone(), repetitions));
        }
        return results;
    }

    /** More repetitions for small inputs, fewer for big ones, so measuring stays quick. */
    public static int suggestedRepetitions(int size) {
        return size <= 50 ? 101 : 7;
    }

    private double medianMicros(int repetitions, Runnable run) {
        int runs = Math.max(1, repetitions);
        for (int i = 0; i < Math.min(3, runs); i++) {
            run.run();   // warm-up
        }
        long[] times = new long[runs];
        for (int i = 0; i < runs; i++) {
            long start = System.nanoTime();
            run.run();
            times[i] = System.nanoTime() - start;
        }
        Arrays.sort(times);
        return times[runs / 2] / 1000.0;
    }
}
