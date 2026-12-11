package com.dsavisualizer.algorithms;

/**
 * One frame of an algorithm run. It is a complete snapshot, so the UI can show any step
 * (forward or backward) without re-running the algorithm.
 *
 * @param values      array contents at this step
 * @param comparing   indices being compared (drawn red / amber)
 * @param swapping    indices just swapped or written (drawn yellow)
 * @param sorted      true for elements already in their final place (drawn green)
 * @param line        pseudocode line to highlight, or -1 for none
 * @param message     plain-English description of this step
 * @param comparisons comparisons made so far
 * @param swaps       swaps made so far
 * @param accesses    array reads and writes so far
 * @param rangeLow    start of the active range, or -1 when there is none
 * @param rangeHigh   end of the active range
 * @param marker      special index (pivot, current minimum, ...) or -1
 * @param foundIndex  index of the found element (searching) or -1
 */
public record AlgorithmStep(int[] values, int[] comparing, int[] swapping, boolean[] sorted,
                            int line, String message, long comparisons, long swaps, long accesses,
                            int rangeLow, int rangeHigh, int marker, int foundIndex) {
}
