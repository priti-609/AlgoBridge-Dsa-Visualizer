package com.dsavisualizer.algorithms;

/** Bubble Sort with the early-stop optimisation (stops when a pass makes no swap). */
public class BubbleSort implements SortingAlgorithm {

    @Override
    public String getName() {
        return "Bubble Sort";
    }

    @Override
    public int[] sort(int[] input, StepRecorder rec) {
        int[] a = input.clone();
        int n = a.length;
        rec.start(a, rec.isRecording() ? "Bubble Sort: compare neighbours and push the biggest value to the right." : null);
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            rec.info(a, 0, rec.isRecording() ? "Pass " + (i + 1) + ": the biggest unsorted value will move to index " + (n - i - 1) + "." : null);
            for (int j = 0; j < n - i - 1; j++) {
                rec.compare(a, j, j + 1, 2, 3, rec.isRecording() ? "Compare " + a[j] + " and " + a[j + 1] + "." : null);
                if (a[j] > a[j + 1]) {
                    int temp = a[j];
                    a[j] = a[j + 1];
                    a[j + 1] = temp;
                    swapped = true;
                    rec.swap(a, j, j + 1, 4, rec.isRecording() ? a[j + 1] + " is bigger than " + a[j] + ", so they are swapped." : null);
                }
            }
            rec.markSorted(n - i - 1);
            if (!swapped) {
                rec.markSortedRange(0, n - i - 1);
                rec.info(a, 5, rec.isRecording() ? "No swaps in this pass, so the array is already sorted. Stop early." : null);
                break;
            }
        }
        rec.finishSorting(a, rec.isRecording() ? "Sorted! Bubble Sort finished." : null);
        return a;
    }
}
