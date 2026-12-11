package com.dsavisualizer.algorithms;

import java.util.List;

/** One place that lists every available algorithm, so pages and the analyzer stay in sync. */
public final class AlgorithmRegistry {

    private AlgorithmRegistry() {
    }

    public static List<SortingAlgorithm> sortingAlgorithms() {
        return List.of(new BubbleSort(), new SelectionSort(), new InsertionSort(), new MergeSort(), new QuickSort());
    }

    public static List<SearchAlgorithm> searchAlgorithms() {
        return List.of(new LinearSearch(), new BinarySearch());
    }
}
