package com.dsavisualizer.algorithms;

import java.util.Arrays;

/**
 * Top-down Merge Sort. Merging copies both halves into temporary arrays and writes
 * the result back, so it counts array writes instead of swaps.
 */
public class MergeSort implements SortingAlgorithm {

    @Override
    public String getName() {
        return "Merge Sort";
    }

    @Override
    public int[] sort(int[] input, StepRecorder rec) {
        int[] a = input.clone();
        rec.start(a, rec.isRecording() ? "Merge Sort: split the array in halves, sort each half, then merge them." : null);
        if (a.length > 1) {
            mergeSort(a, 0, a.length - 1, rec);
        }
        rec.finishSorting(a, rec.isRecording() ? "Sorted! Merge Sort finished." : null);
        return a;
    }

    private void mergeSort(int[] a, int low, int high, StepRecorder rec) {
        if (low >= high) {
            return;
        }
        int mid = (low + high) >>> 1;
        rec.setRange(low, high);
        rec.info(a, 2, rec.isRecording() ? "Split indices " + low + " to " + high + " at the middle (index " + mid + ")." : null);
        mergeSort(a, low, mid, rec);
        mergeSort(a, mid + 1, high, rec);
        merge(a, low, mid, high, rec);
    }

    private void merge(int[] a, int low, int mid, int high, StepRecorder rec) {
        int[] left = Arrays.copyOfRange(a, low, mid + 1);
        int[] right = Arrays.copyOfRange(a, mid + 1, high + 1);
        rec.countAccesses(2L * (high - low + 1));   // read each value, write it into a temporary array
        rec.setRange(low, high);
        rec.info(a, 4, rec.isRecording() ? "Merge the sorted parts [" + low + ".." + mid + "] and [" + (mid + 1) + ".." + high + "]." : null);

        int i = 0;
        int j = 0;
        int k = low;
        while (i < left.length && j < right.length) {
            rec.compare(a, k, -1, 2, 5, rec.isRecording()
                    ? "Compare " + left[i] + " (left part) with " + right[j] + " (right part). The smaller goes to index " + k + "." : null);
            if (left[i] <= right[j]) {
                a[k] = left[i++];
            } else {
                a[k] = right[j++];
            }
            rec.write(a, k, 5, rec.isRecording() ? "Place " + a[k] + " at index " + k + "." : null);
            k++;
        }
        while (i < left.length) {
            a[k] = left[i++];
            rec.countAccesses(1);
            rec.write(a, k, 6, rec.isRecording() ? "Copy the remaining value " + a[k] + " from the left part to index " + k + "." : null);
            k++;
        }
        while (j < right.length) {
            a[k] = right[j++];
            rec.countAccesses(1);
            rec.write(a, k, 6, rec.isRecording() ? "Copy the remaining value " + a[k] + " from the right part to index " + k + "." : null);
            k++;
        }
    }
}
