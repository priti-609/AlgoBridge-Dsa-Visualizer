package com.dsavisualizer.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QueueModelTest {

    @Test
    void newQueueIsEmpty() {
        QueueModel queue = new QueueModel(3);
        assertTrue(queue.isEmpty());
        assertEquals(-1, queue.getFrontIndex());
        assertEquals(-1, queue.getRearIndex());
    }

    @Test
    void dequeueReturnsElementsInFifoOrder() {
        QueueModel queue = new QueueModel(4);
        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);
        assertEquals(1, queue.dequeue());
        assertEquals(2, queue.dequeue());
        assertEquals(3, queue.dequeue());
        assertTrue(queue.isEmpty());
    }

    @Test
    void frontAndRearDoNotRemove() {
        QueueModel queue = new QueueModel(4);
        queue.enqueue(10);
        queue.enqueue(20);
        assertEquals(10, queue.front());
        assertEquals(20, queue.rear());
        assertEquals(2, queue.size());
        assertEquals(0, queue.getFrontIndex());
        assertEquals(1, queue.getRearIndex());
    }

    @Test
    void emptyQueueThrowsUnderflowOnDequeueFrontAndRear() {
        QueueModel queue = new QueueModel(2);
        IllegalStateException ex = assertThrows(IllegalStateException.class, queue::dequeue);
        assertTrue(ex.getMessage().contains("underflow"));
        assertThrows(IllegalStateException.class, queue::front);
        assertThrows(IllegalStateException.class, queue::rear);
    }

    @Test
    void fullQueueThrowsOverflowAndKeepsData() {
        QueueModel queue = new QueueModel(2);
        queue.enqueue(1);
        queue.enqueue(2);
        assertTrue(queue.isFull());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> queue.enqueue(3));
        assertTrue(ex.getMessage().contains("overflow"));
        assertEquals(List.of(1, 2), queue.toList());
    }

    @Test
    void spaceIsReusableAfterDequeue() {
        QueueModel queue = new QueueModel(2);
        queue.enqueue(1);
        queue.enqueue(2);
        queue.dequeue();
        queue.enqueue(3);
        assertEquals(List.of(2, 3), queue.toList());
    }

    @Test
    void duplicatesAndCapacityOneWork() {
        QueueModel queue = new QueueModel(1);
        queue.enqueue(4);
        assertTrue(queue.isFull());
        assertEquals(4, queue.dequeue());
        queue.enqueue(4);
        assertEquals(4, queue.front());
    }

    @Test
    void invalidCapacityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new QueueModel(0));
    }

    @Test
    void clearResetsQueue() {
        QueueModel queue = new QueueModel(3);
        queue.enqueue(1);
        queue.clear();
        assertTrue(queue.isEmpty());
        assertEquals(List.of(), queue.toList());
    }
}
