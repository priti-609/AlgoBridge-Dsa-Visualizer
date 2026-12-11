package com.dsavisualizer.algorithms;

/** Contract of every sorting algorithm. The input array is never modified. */
public interface SortingAlgorithm extends Algorithm {

    /** Returns a sorted copy of the input and reports its work to the recorder. */
    int[] sort(int[] input, StepRecorder recorder);
}
