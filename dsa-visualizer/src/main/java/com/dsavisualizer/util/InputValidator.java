package com.dsavisualizer.util;

/**
 * Converts text typed by the user into numbers and rejects bad input with a
 * friendly message. Every method throws IllegalArgumentException on invalid input.
 */
public final class InputValidator {

    public static final int MIN_VALUE = -999;
    public static final int MAX_VALUE = 999;
    public static final int MIN_CAPACITY = 1;
    public static final int MAX_CAPACITY = 10;
    public static final int MIN_ARRAY_SIZE = 2;
    public static final int MAX_ARRAY_SIZE = 30;
    public static final int MIN_ARRAY_VALUE = 1;
    public static final int MAX_ARRAY_VALUE = 999;

    private InputValidator() {
    }

    public static int parseValue(String text) {
        int value = parseWholeNumber(text, "a whole number");
        if (value < MIN_VALUE || value > MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Value must be between " + MIN_VALUE + " and " + MAX_VALUE + " so it fits inside the boxes.");
        }
        return value;
    }

    public static int parseIndex(String text) {
        int index = parseWholeNumber(text, "an index such as 0, 1, 2");
        if (index < 0) {
            throw new IllegalArgumentException("Index cannot be negative. Use 0 for the first position.");
        }
        return index;
    }

    public static int parseCapacity(String text) {
        int capacity = parseWholeNumber(text, "a capacity from " + MIN_CAPACITY + " to " + MAX_CAPACITY);
        if (capacity < MIN_CAPACITY || capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException(
                    "Capacity must be between " + MIN_CAPACITY + " and " + MAX_CAPACITY + ".");
        }
        return capacity;
    }

    /** Number of elements for a random array. */
    public static int parseArraySize(String text) {
        int size = parseWholeNumber(text, "an array size from " + MIN_ARRAY_SIZE + " to " + MAX_ARRAY_SIZE);
        if (size < MIN_ARRAY_SIZE || size > MAX_ARRAY_SIZE) {
            throw new IllegalArgumentException(
                    "Array size must be between " + MIN_ARRAY_SIZE + " and " + MAX_ARRAY_SIZE + ".");
        }
        return size;
    }

    /** Parses numbers separated by commas, semicolons or spaces, e.g. "5, 3, 8 1". */
    public static int[] parseArray(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter " + MIN_ARRAY_SIZE + " to " + MAX_ARRAY_SIZE + " numbers separated by commas.");
        }
        String cleaned = text.trim().replaceAll("^[\\s,;]+|[\\s,;]+$", "");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter " + MIN_ARRAY_SIZE + " to " + MAX_ARRAY_SIZE + " numbers separated by commas.");
        }
        String[] tokens = cleaned.split("[\\s,;]+");
        if (tokens.length < MIN_ARRAY_SIZE || tokens.length > MAX_ARRAY_SIZE) {
            throw new IllegalArgumentException("Please enter between " + MIN_ARRAY_SIZE + " and "
                    + MAX_ARRAY_SIZE + " numbers (you entered " + tokens.length + ").");
        }
        int[] values = new int[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            int value = parseWholeNumber(tokens[i], "a whole number");
            if (value < MIN_ARRAY_VALUE || value > MAX_ARRAY_VALUE) {
                throw new IllegalArgumentException("Every number must be between " + MIN_ARRAY_VALUE + " and "
                        + MAX_ARRAY_VALUE + " (found " + value + ").");
            }
            values[i] = value;
        }
        return values;
    }

    private static int parseWholeNumber(String text, String description) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Please enter " + description + ".");
        }
        String trimmed = text.trim();
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + trimmed + "\" is not a whole number. Please enter "
                    + description + ".");
        }
    }
}
