package com.dsavisualizer.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixed-capacity linear queue (FIFO) on an int array.
 * FRONT is always index 0: dequeue shifts the remaining elements one place
 * to the left, which is O(n). The circular queue avoids that cost.
 * Does not use java.util.Queue.
 */
public class QueueModel implements QueueOperations {

    private final int[] data;
    private int size;

    public QueueModel(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        this.data = new int[capacity];
    }

    @Override
    public void enqueue(int value) {
        if (isFull()) {
            throw new IllegalStateException(
                    "Queue overflow: the queue is full (capacity " + data.length + ").");
        }
        data[size++] = value;
    }

    @Override
    public int dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue underflow: the queue is empty, nothing to dequeue.");
        }
        int removed = data[0];
        for (int i = 1; i < size; i++) {
            data[i - 1] = data[i];
        }
        size--;
        return removed;
    }

    @Override
    public int front() {
        if (isEmpty()) {
            throw new IllegalStateException("The queue is empty: there is no FRONT element.");
        }
        return data[0];
    }

    @Override
    public int rear() {
        if (isEmpty()) {
            throw new IllegalStateException("The queue is empty: there is no REAR element.");
        }
        return data[size - 1];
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
        return size == 0 ? -1 : 0;
    }

    @Override
    public int getRearIndex() {
        return size - 1;
    }

    @Override
    public List<Integer> toList() {
        List<Integer> items = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            items.add(data[i]);
        }
        return items;
    }

    @Override
    public void clear() {
        size = 0;
    }
}
