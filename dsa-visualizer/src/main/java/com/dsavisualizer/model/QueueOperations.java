package com.dsavisualizer.model;

import java.util.List;

/**
 * Common contract of every queue in this project (linear and circular).
 * The UI controller talks to this interface, so it does not care which
 * implementation sits behind it (abstraction / polymorphism).
 */
public interface QueueOperations {

    void enqueue(int value);

    int dequeue();

    /** Value at the FRONT without removing it. */
    int front();

    /** Value at the REAR without removing it. */
    int rear();

    boolean isEmpty();

    boolean isFull();

    int size();

    int capacity();

    /** Array index of FRONT, or -1 when the queue is empty. */
    int getFrontIndex();

    /** Array index of REAR, or -1 when the queue is empty. */
    int getRearIndex();

    /** Elements from front to rear. */
    List<Integer> toList();

    void clear();
}
