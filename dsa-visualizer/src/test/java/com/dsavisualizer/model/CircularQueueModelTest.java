package com.dsavisualizer.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CircularQueueModelTest {

    @Test
    void newQueueIsEmpty() {
        CircularQueueModel queue = new CircularQueueModel(3);
        assertTrue(queue.isEmpty());
        assertEquals(-1, queue.getFrontIndex());
        assertEquals(-1, queue.getRearIndex());
    }

    @Test
    void fifoOrderIsKept() {
        CircularQueueModel queue = new CircularQueueModel(3);
        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);
        assertEquals(1, queue.dequeue());
        assertEquals(2, queue.dequeue());
        assertEquals(3, queue.dequeue());
    }

    @Test
    void frontAndRearIndicesWrapAroundTheArray() {
        CircularQueueModel queue = new CircularQueueModel(3);
        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);
        queue.dequeue();
        queue.dequeue();
        queue.enqueue(4);            // goes into slot 0
        assertEquals(2, queue.getFrontIndex());
        assertEquals(0, queue.getRearIndex());
        assertEquals(3, queue.front());
        assertEquals(4, queue.rear());
        assertEquals(List.of(3, 4), queue.toList());
    }

    @Test
    void freedSlotsAreReusedSoQueueCanBeFullAgain() {
        CircularQueueModel queue = new CircularQueueModel(3);
        queue.enqueue(1);
        queue.enqueue(2);
        queue.enqueue(3);
        queue.dequeue();
        queue.enqueue(4);
        assertTrue(queue.isFull());
        assertEquals(List.of(2, 3, 4), queue.toList());
    }

    @Test
    void overflowAndUnderflowThrow() {
        CircularQueueModel queue = new CircularQueueModel(1);
        assertThrows(IllegalStateException.class, queue::dequeue);
        assertThrows(IllegalStateException.class, queue::front);
        assertThrows(IllegalStateException.class, queue::rear);
        queue.enqueue(9);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> queue.enqueue(8));
        assertTrue(ex.getMessage().contains("overflow"));
        assertEquals(List.of(9), queue.toList());
    }

    @Test
    void slotValueShowsPhysicalArrayContents() {
        CircularQueueModel queue = new CircularQueueModel(3);
        queue.enqueue(1);
        queue.enqueue(2);
        queue.dequeue();
        assertNull(queue.slotValue(0));
        assertEquals(2, queue.slotValue(1));
        assertNull(queue.slotValue(2));
        assertThrows(IllegalArgumentException.class, () -> queue.slotValue(3));
        assertThrows(IllegalArgumentException.class, () -> queue.slotValue(-1));
    }

    @Test
    void emptyingTheQueueKeepsItUsable() {
        CircularQueueModel queue = new CircularQueueModel(2);
        queue.enqueue(1);
        queue.dequeue();
        assertTrue(queue.isEmpty());
        assertEquals(-1, queue.getFrontIndex());
        queue.enqueue(5);
        assertEquals(1, queue.getFrontIndex());
        assertEquals(5, queue.front());
    }

    @Test
    void duplicatesAreAllowedAndClearResets() {
        CircularQueueModel queue = new CircularQueueModel(3);
        queue.enqueue(7);
        queue.enqueue(7);
        assertEquals(List.of(7, 7), queue.toList());
        queue.clear();
        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
    }

    @Test
    void invalidCapacityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CircularQueueModel(0));
    }
}
