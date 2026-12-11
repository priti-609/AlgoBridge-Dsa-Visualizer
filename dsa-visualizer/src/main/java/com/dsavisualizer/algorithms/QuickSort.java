package com.dsavisualizer.algorithms;

/** Quick Sort with the Lomuto partition scheme; the last element of each range is the pivot. */
public class QuickSort implements SortingAlgorithm {

    @Override
    public String getName() {
        return "Quick Sort";
    }

    @Override
    public int[] sort(int[] input, StepRecorder rec) {
        int[] a = input.clone();
        rec.start(a, rec.isRecording() ? "Quick Sort: pick a pivot, put smaller values left and bigger values right." : null);
        quickSort(a, 0, a.length - 1, rec);
        rec.finishSorting(a, rec.isRecording() ? "Sorted! Quick Sort finished." : null);
        return a;
    }

    private void quickSort(int[] a, int low, int high, StepRecorder rec) {
        if (low > high) {
            return;
        }
        if (low == high) {
            rec.markSorted(low);   // a single value is already in its final place
            return;
        }
        rec.setRange(low, high);
        int pivot = a[high];
        rec.countAccesses(1);
        rec.setMarker(high);
        rec.info(a, 2, rec.isRecording() ? "Range " + low + ".." + high + ": choose the last value " + pivot + " as the pivot." : null);

        int i = low - 1;
        for (int j = low; j < high; j++) {
            rec.compare(a, j, high, 2, 4, rec.isRecording() ? "Is " + a[j] + " smaller than the pivot " + pivot + "?" : null);
            if (a[j] < pivot) {
                i++;
                if (i != j) {
                    int temp = a[i];
                    a[i] = a[j];
                    a[j] = temp;
                    rec.swap(a, i, j, 4, rec.isRecording() ? "Yes: move " + a[i] + " into the 'smaller than pivot' part." : null);
                }
            }
        }
        int p = i + 1;
        if (p != high) {
            int temp = a[p];
            a[p] = a[high];
            a[high] = temp;
            rec.swap(a, p, high, 5, rec.isRecording() ? "Put the pivot " + pivot + " into its final place, index " + p + "." : null);
        } else {
            rec.info(a, 5, rec.isRecording() ? "The pivot " + pivot + " is already in its final place, index " + p + "." : null);
        }
        rec.markSorted(p);
        rec.clearMarker();
        quickSort(a, low, p - 1, rec);
        quickSort(a, p + 1, high, rec);
    }
}
