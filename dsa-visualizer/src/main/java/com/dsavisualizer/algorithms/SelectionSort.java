package com.dsavisualizer.algorithms;

/** Selection Sort: repeatedly select the minimum of the unsorted part. */
public class SelectionSort implements SortingAlgorithm {

    @Override
    public String getName() {
        return "Selection Sort";
    }

    @Override
    public int[] sort(int[] input, StepRecorder rec) {
        int[] a = input.clone();
        int n = a.length;
        rec.start(a, rec.isRecording() ? "Selection Sort: find the smallest unsorted value and move it to the front." : null);
        for (int i = 0; i < n - 1; i++) {
            int min = i;
            rec.setMarker(min);
            rec.info(a, 1, rec.isRecording() ? "Assume index " + i + " (value " + a[i] + ") is the smallest so far." : null);
            for (int j = i + 1; j < n; j++) {
                rec.compare(a, j, min, 2, 3, rec.isRecording() ? "Is " + a[j] + " smaller than the current minimum " + a[min] + "?" : null);
                if (a[j] < a[min]) {
                    min = j;
                    rec.setMarker(min);
                    rec.info(a, 3, rec.isRecording() ? "New minimum: " + a[min] + " at index " + min + "." : null);
                }
            }
            if (min != i) {
                int temp = a[i];
                a[i] = a[min];
                a[min] = temp;
                rec.swap(a, i, min, 4, rec.isRecording() ? "Swap the minimum " + a[i] + " into index " + i + "." : null);
            }
            rec.clearMarker();
            rec.markSorted(i);
            rec.info(a, 5, rec.isRecording() ? "Index " + i + " now holds its final value " + a[i] + "." : null);
        }
        rec.finishSorting(a, rec.isRecording() ? "Sorted! Selection Sort finished." : null);
        return a;
    }
}
