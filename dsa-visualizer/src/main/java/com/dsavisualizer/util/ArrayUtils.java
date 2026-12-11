package com.dsavisualizer.util;

import java.util.Random;

/** Small helpers for int arrays used by the sorting and searching pages. */
public final class ArrayUtils {

    private ArrayUtils() {
    }

    public static int[] randomArray(int size, int minValue, int maxValue, Random random) {
        if (size < 0) {
            throw new IllegalArgumentException("Size cannot be negative.");
        }
        if (minValue > maxValue) {
            throw new IllegalArgumentException("Minimum value cannot be bigger than maximum value.");
        }
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = minValue + random.nextInt(maxValue - minValue + 1);
        }
        return values;
    }

    /** True when every element is >= the one before it (empty and one-element arrays count as sorted). */
    public static boolean isSorted(int[] values) {
        for (int i = 1; i < values.length; i++) {
            if (values[i - 1] > values[i]) {
                return false;
            }
        }
        return true;
    }
}
