package com.dsavisualizer.algorithms;

/** Insertion Sort. A value moves left by swapping with bigger neighbours until it fits. */
public class InsertionSort implements SortingAlgorithm {

    @Override
    public String getName() {
        return "Insertion Sort";
    }

    @Override
    public int[] sort(int[] input, StepRecorder rec) {
        int[] a = input.clone();
        int n = a.length;
        rec.start(a, rec.isRecording() ? "Insertion Sort: insert each value into the sorted part on its left." : null);
        for (int i = 1; i < n; i++) {
            int j = i;
            rec.setMarker(i);
            rec.info(a, 1, rec.isRecording() ? "Take " + a[i] + " (index " + i + ") and move it left into the sorted part." : null);
            while (j > 0) {
                rec.compare(a, j - 1, j, 2, 2, rec.isRecording() ? "Is " + a[j - 1] + " bigger than " + a[j] + "?" : null);
                if (a[j - 1] > a[j]) {
                    int temp = a[j - 1];
                    a[j - 1] = a[j];
                    a[j] = temp;
                    j--;
                    rec.setMarker(j);
                    rec.swap(a, j, j + 1, 3, rec.isRecording() ? "Yes, swap them: " + a[j] + " moves one step left." : null);
                } else {
                    break;
                }
            }
            rec.clearMarker();
            rec.info(a, 5, rec.isRecording() ? "The first " + (i + 1) + " values are now in order." : null);
        }
        rec.finishSorting(a, rec.isRecording() ? "Sorted! Insertion Sort finished." : null);
        return a;
    }
}
