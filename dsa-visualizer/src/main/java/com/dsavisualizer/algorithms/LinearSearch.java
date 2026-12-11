package com.dsavisualizer.algorithms;

/** Linear Search: check every element from left to right. */
public class LinearSearch implements SearchAlgorithm {

    @Override
    public String getName() {
        return "Linear Search";
    }

    @Override
    public int search(int[] a, int target, StepRecorder rec) {
        rec.start(a, rec.isRecording() ? "Linear Search for " + target + ": check the elements one by one." : null);
        for (int i = 0; i < a.length; i++) {
            rec.compare(a, i, -1, 1, 1, rec.isRecording() ? "Is a[" + i + "] = " + a[i] + " equal to " + target + "?" : null);
            if (a[i] == target) {
                rec.setFound(i);
                rec.info(a, 2, rec.isRecording()
                        ? "Found " + target + " at index " + i + " after " + rec.getComparisons() + " comparison"
                        + (rec.getComparisons() == 1 ? "." : "s.") : null);
                return i;
            }
        }
        rec.info(a, 3, rec.isRecording()
                ? target + " was not found. All " + a.length + " elements were checked (" + rec.getComparisons() + " comparisons)." : null);
        return -1;
    }
}
