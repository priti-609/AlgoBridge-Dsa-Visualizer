package com.dsavisualizer.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ArrayModelTest {

    private ArrayModel arrayOf(int capacity, int... values) {
        ArrayModel array = new ArrayModel(capacity);
        for (int value : values) {
            array.append(value);
        }
        return array;
    }

    @Test
    void newArrayIsEmptyWithFreeSlots() {
        ArrayModel array = new ArrayModel(3);
        assertTrue(array.isEmpty());
        assertFalse(array.isFull());
        assertEquals(3, array.slots().length);
        assertNull(array.slots()[0]);
    }

    @Test
    void invalidCapacityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ArrayModel(0));
    }

    @Test
    void insertShiftsElementsRight() {
        ArrayModel array = arrayOf(6, 10, 30, 40);
        array.insert(1, 20);
        array.insert(0, 5);
        array.insert(5, 50);
        assertEquals(List.of(5, 10, 20, 30, 40, 50), array.toList());
        assertTrue(array.isFull());
    }

    @Test
    void insertRejectsBadIndexAndFullArray() {
        ArrayModel array = arrayOf(3, 1, 2);
        assertThrows(IllegalArgumentException.class, () -> array.insert(-1, 9));
        assertThrows(IllegalArgumentException.class, () -> array.insert(3, 9));
        array.append(3);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> array.append(4));
        assertTrue(ex.getMessage().contains("full"));
        assertEquals(List.of(1, 2, 3), array.toList());
    }

    @Test
    void deleteShiftsElementsLeftAndReturnsRemovedValue() {
        ArrayModel array = arrayOf(5, 1, 2, 3, 4);
        assertEquals(2, array.deleteAt(1));
        assertEquals(1, array.deleteAt(0));
        assertEquals(4, array.deleteAt(1));
        assertEquals(List.of(3), array.toList());
    }

    @Test
    void deleteAndUpdateRejectEmptyAndBadIndex() {
        ArrayModel empty = new ArrayModel(3);
        assertThrows(IllegalStateException.class, () -> empty.deleteAt(0));
        assertThrows(IllegalStateException.class, () -> empty.update(0, 5));
        ArrayModel array = arrayOf(3, 1, 2);
        assertThrows(IllegalArgumentException.class, () -> array.deleteAt(2));
        assertThrows(IllegalArgumentException.class, () -> array.deleteAt(-1));
        assertThrows(IllegalArgumentException.class, () -> array.update(2, 5));
        assertEquals(2, array.size());
    }

    @Test
    void updateReplacesValueAndReturnsOldOne() {
        ArrayModel array = arrayOf(3, 7, 8);
        assertEquals(8, array.update(1, 80));
        assertEquals(List.of(7, 80), array.toList());
        assertEquals(80, array.get(1));
    }

    @Test
    void searchFindsFirstOccurrenceAndPath() {
        ArrayModel array = arrayOf(6, 4, 9, 2, 9);
        assertEquals(1, array.search(9));
        assertEquals(-1, array.search(100));
        assertEquals(List.of(0, 1), array.getSearchPath(9));
        assertEquals(List.of(0, 1, 2, 3), array.getSearchPath(100));
        assertEquals(-1, new ArrayModel(2).search(1));
    }

    @Test
    void duplicatesAreAllowedAndClearEmpties() {
        ArrayModel array = arrayOf(4, 5, 5, 5);
        assertEquals(List.of(5, 5, 5), array.toList());
        array.clear();
        assertTrue(array.isEmpty());
        array.append(1);
        assertEquals(List.of(1), array.toList());
    }

    @Test
    void slotsShowValuesThenFreeSlots() {
        ArrayModel array = arrayOf(4, 1, 2);
        Integer[] slots = array.slots();
        assertEquals(1, slots[0]);
        assertEquals(2, slots[1]);
        assertNull(slots[2]);
        assertNull(slots[3]);
    }

    @Test
    void traversalPathListsEveryPositionInOrder() {
        assertEquals(List.of(0, 1, 2), arrayOf(5, 4, 5, 6).getTraversalPath());
    }
}
