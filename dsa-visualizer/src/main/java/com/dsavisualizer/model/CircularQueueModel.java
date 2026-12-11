package com.dsavisualizer.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Circular queue on an int array. FRONT and REAR move around the array using
 * the modulo operator, so freed slots are reused and no element is ever shifted.
 * All operations are O(1).
 */
public class CircularQueueModel implements QueueOperations {

    private final int[] data;
    private int front;   // physical index of the first element
    private int size;

    public CircularQueueModel(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        this.data = new int[capacity];
    }

    @Override
    public void enqueue(int value) {
        if (isFull()) {
            throw new IllegalStateException(
                    "Queue overflow: the circular queue is full (capacity " + data.length + ").");
        }
        data[(front + size) % data.length] = value;
        size++;
    }

    @Override
    public int dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException(
                    "Queue underflow: the circular queue is empty, nothing to dequeue.");
        }
        int removed = data[front];
        front = (front + 1) % data.length;
        size--;
        return removed;
    }

    @Override
    public int front() {
        if (isEmpty()) {
            throw new IllegalStateException("The circular queue is empty: there is no FRONT element.");
        }
        return data[front];
    }

    @Override
    public int rear() {
        if (isEmpty()) {
            throw new IllegalStateException("The circular queue is empty: there is no REAR element.");
        }
        return data[getRearIndex()];
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean isFull() {
        return size == data.length;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public int capacity() {
        return data.length;
    }

    @Override
    public int getFrontIndex() {
        return size == 0 ? -1 : front;
    }

    @Override
    public int getRearIndex() {
        return size == 0 ? -1 : (front + size - 1) % data.length;
    }

    /** Value stored in a physical array slot, or null if that slot is free. */
    public Integer slotValue(int slot) {
        if (slot < 0 || slot >= data.length) {
            throw new IllegalArgumentException("Slot must be between 0 and " + (data.length - 1) + ".");
        }
        int offset = (slot - front + data.length) % data.length;
        return offset < size ? data[slot] : null;
    }

    @Override
    public List<Integer> toList() {
        List<Integer> items = new ArrayList<>();
        for (int k = 0; k < size; k++) {
            items.add(data[(front + k) % data.length]);
        }
        return items;
    }

    @Override
    public void clear() {
        front = 0;
        size = 0;
    }
}
