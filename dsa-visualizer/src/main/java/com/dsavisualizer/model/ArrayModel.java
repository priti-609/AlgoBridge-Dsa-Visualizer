package com.dsavisualizer.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixed-capacity array with a size, like a simple dynamic array without growing.
 * Elements always fill positions 0..size-1. Insert and delete shift the elements after them.
 */
public class ArrayModel {

    private final int[] data;
    private int size;

    public ArrayModel(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        this.data = new int[capacity];
    }

    /** Inserts at position 0..size; elements from that position move one place right. */
    public void insert(int index, int value) {
        if (isFull()) {
            throw new IllegalStateException("The array is full (capacity " + data.length + "). Delete an element first.");
        }
        if (index < 0 || index > size) {
            throw new IllegalArgumentException("Index must be between 0 and " + size + " to insert into this array.");
        }
        for (int i = size; i > index; i--) {
            data[i] = data[i - 1];
        }
        data[index] = value;
        size++;
    }

    public void append(int value) {
        insert(size, value);
    }

    /** Removes the element at the index; later elements move one place left. Returns the removed value. */
    public int deleteAt(int index) {
        requireNotEmpty();
        checkIndex(index);
        int removed = data[index];
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        size--;
        return removed;
    }

    /** Replaces the value at the index and returns the old value. */
    public int update(int index, int value) {
        requireNotEmpty();
        checkIndex(index);
        int old = data[index];
        data[index] = value;
        return old;
    }

    public int get(int index) {
        checkIndex(index);
        return data[index];
    }

    /** Index of the first element equal to the value, or -1. */
    public int search(int value) {
        for (int i = 0; i < size; i++) {
            if (data[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /** Indices compared by a linear search: 0..found, or every index when not found. */
    public List<Integer> getSearchPath(int value) {
        List<Integer> path = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            path.add(i);
            if (data[i] == value) {
                break;
            }
        }
        return path;
    }

    /** Positions 0..size-1 in the order a traversal ("display") visits them. */
    public List<Integer> getTraversalPath() {
        List<Integer> path = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            path.add(i);
        }
        return path;
    }

    public List<Integer> toList() {
        List<Integer> items = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            items.add(data[i]);
        }
        return items;
    }

    /** One entry per slot (length = capacity); free slots are null. */
    public Integer[] slots() {
        Integer[] slots = new Integer[data.length];
        for (int i = 0; i < size; i++) {
            slots[i] = data[i];
        }
        return slots;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return data.length;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == data.length;
    }

    public void clear() {
        size = 0;
    }

    private void requireNotEmpty() {
        if (size == 0) {
            throw new IllegalStateException("The array is empty: there is no element to use.");
        }
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IllegalArgumentException("Index must be between 0 and " + (size - 1) + " for this array.");
        }
    }
}
