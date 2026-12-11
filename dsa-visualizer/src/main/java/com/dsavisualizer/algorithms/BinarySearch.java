package com.dsavisualizer.algorithms;

import com.dsavisualizer.util.ArrayUtils;

/** Iterative Binary Search. The array must be sorted from smallest to largest. */
public class BinarySearch implements SearchAlgorithm {

    @Override
    public String getName() {
        return "Binary Search";
    }

    @Override
    public int search(int[] a, int target, StepRecorder rec) {
        if (!ArrayUtils.isSorted(a)) {
            throw new IllegalArgumentException("Binary Search needs a sorted array (smallest to largest).");
        }
        int low = 0;
        int high = a.length - 1;
        rec.start(a, rec.isRecording() ? "Binary Search for " + target + ": keep halving the search range." : null);
        rec.setRange(low, high);
        rec.info(a, 0, rec.isRecording() ? "The search range is the whole array: index " + low + " to " + high + "." : null);
        while (low <= high) {
            int mid = low + (high - low) / 2;
            rec.compare(a, mid, -1, 1, 3, rec.isRecording()
                    ? "Middle index " + mid + " holds " + a[mid] + ". Is it equal to " + target + "?" : null);
            if (a[mid] == target) {
                rec.setFound(mid);
                rec.info(a, 3, rec.isRecording()
                        ? "Found " + target + " at index " + mid + " after " + rec.getComparisons() + " comparison"
                        + (rec.getComparisons() == 1 ? "." : "s.") : null);
                return mid;
            } else if (a[mid] < target) {
                low = mid + 1;
                rec.setRange(low, high);
                rec.info(a, 4, rec.isRecording() ? a[mid] + " is smaller than " + target + ": ignore the left half. New range: " + low + " to " + high + "." : null);
            } else {
                high = mid - 1;
                rec.setRange(low, high);
                rec.info(a, 5, rec.isRecording() ? a[mid] + " is bigger than " + target + ": ignore the right half. New range: " + low + " to " + high + "." : null);
            }
        }
        rec.info(a, 6, rec.isRecording()
                ? "The search range is empty, so " + target + " is not in the array (" + rec.getComparisons() + " comparisons)." : null);
        return -1;
    }
}
