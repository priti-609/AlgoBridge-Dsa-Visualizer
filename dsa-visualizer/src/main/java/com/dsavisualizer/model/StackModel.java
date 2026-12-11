package com.dsavisualizer.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixed-capacity stack (LIFO) built on a plain int array.
 * All operations are O(1). Does not use java.util.Stack.
 */
public class StackModel {

    private final int[] data;
    private int top = -1;

    public StackModel(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        this.data = new int[capacity];
    }

    public void push(int value) {
        if (isFull()) {
            throw new IllegalStateException(
                    "Stack overflow: the stack is full (capacity " + data.length + ").");
        }
        data[++top] = value;
    }

    public int pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack underflow: the stack is empty, nothing to pop.");
        }
        return data[top--];
    }

    public int peek() {
        if (isEmpty()) {
            throw new IllegalStateException("The stack is empty: there is no TOP element to peek.");
        }
        return data[top];
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == data.length - 1;
    }

    public int size() {
        return top + 1;
    }

    public int capacity() {
        return data.length;
    }

    /** Index of the TOP element, or -1 when empty. */
    public int getTopIndex() {
        return top;
    }

    public void clear() {
        top = -1;
    }

    /** Elements from bottom to top. */
    public List<Integer> toList() {
        List<Integer> items = new ArrayList<>();
        for (int i = 0; i <= top; i++) {
            items.add(data[i]);
        }
        return items;
    }
}
