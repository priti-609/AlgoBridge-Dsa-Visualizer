package com.dsavisualizer.util;

import java.util.List;

/** Small text helpers shared by the pages, so the same formatting code is not copied into every controller. */
public final class TextFormat {

    private static final String ARROW = " \u2192 ";

    private TextFormat() {
    }

    /** "5, 3, 8" */
    public static String joinNumbers(int[] values) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            builder.append(i == 0 ? "" : ", ").append(values[i]);
        }
        return builder.toString();
    }

    /** "5 -> 3 -> 8" (with a real arrow character) */
    public static String arrows(List<Integer> values) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            builder.append(i == 0 ? "" : ARROW).append(values.get(i));
        }
        return builder.toString();
    }

    /** "5 -> 3 -> 8 -> NULL"; just "NULL" for an empty list. */
    public static String arrowsToNull(List<Integer> values) {
        return values.isEmpty() ? "NULL" : arrows(values) + ARROW + "NULL";
    }

    /** "O(n) - already sorted" becomes "O(n)". */
    public static String shortComplexity(String text) {
        int dash = text.indexOf(" - ");
        return dash > 0 ? text.substring(0, dash) : text;
    }
}
