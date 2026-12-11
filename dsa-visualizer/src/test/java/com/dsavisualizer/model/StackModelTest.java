package com.dsavisualizer.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StackModelTest {

    @Test
    void newStackIsEmpty() {
        StackModel stack = new StackModel(3);
        assertTrue(stack.isEmpty());
        assertFalse(stack.isFull());
        assertEquals(0, stack.size());
        assertEquals(-1, stack.getTopIndex());
    }

    @Test
    void popReturnsElementsInLifoOrder() {
        StackModel stack = new StackModel(5);
        stack.push(1);
        stack.push(2);
        stack.push(3);
        assertEquals(3, stack.pop());
        assertEquals(2, stack.pop());
        assertEquals(1, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void peekReturnsTopWithoutRemoving() {
        StackModel stack = new StackModel(3);
        stack.push(10);
        stack.push(20);
        assertEquals(20, stack.peek());
        assertEquals(2, stack.size());
        assertEquals(1, stack.getTopIndex());
    }

    @Test
    void popOnEmptyStackThrowsUnderflow() {
        StackModel stack = new StackModel(2);
        IllegalStateException ex = assertThrows(IllegalStateException.class, stack::pop);
        assertTrue(ex.getMessage().contains("underflow"));
    }

    @Test
    void peekOnEmptyStackThrows() {
        assertThrows(IllegalStateException.class, () -> new StackModel(2).peek());
    }

    @Test
    void pushOnFullStackThrowsOverflowAndKeepsData() {
        StackModel stack = new StackModel(2);
        stack.push(1);
        stack.push(2);
        assertTrue(stack.isFull());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> stack.push(3));
        assertTrue(ex.getMessage().contains("overflow"));
        assertEquals(List.of(1, 2), stack.toList());
    }

    @Test
    void capacityOfOneWorks() {
        StackModel stack = new StackModel(1);
        stack.push(7);
        assertTrue(stack.isFull());
        assertEquals(7, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void duplicateValuesAreAllowed() {
        StackModel stack = new StackModel(4);
        stack.push(5);
        stack.push(5);
        stack.push(5);
        assertEquals(List.of(5, 5, 5), stack.toList());
        assertEquals(5, stack.pop());
        assertEquals(2, stack.size());
    }

    @Test
    void invalidCapacityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new StackModel(0));
        assertThrows(IllegalArgumentException.class, () -> new StackModel(-3));
    }

    @Test
    void clearEmptiesTheStackAndAllowsReuse() {
        StackModel stack = new StackModel(2);
        stack.push(1);
        stack.push(2);
        stack.clear();
        assertTrue(stack.isEmpty());
        stack.push(9);
        assertEquals(List.of(9), stack.toList());
    }

    @Test
    void toListIsBottomToTop() {
        StackModel stack = new StackModel(3);
        stack.push(1);
        stack.push(2);
        assertEquals(List.of(1, 2), stack.toList());
    }
}
