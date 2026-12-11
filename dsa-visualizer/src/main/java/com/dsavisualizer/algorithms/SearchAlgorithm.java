package com.dsavisualizer.algorithms;

/** Contract of every searching algorithm. The input array is never modified. */
public interface SearchAlgorithm extends Algorithm {

    /** Index of the target, or -1 when it is not in the array. */
    int search(int[] input, int target, StepRecorder recorder);
}
