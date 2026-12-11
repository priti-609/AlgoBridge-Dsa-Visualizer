package com.dsavisualizer.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LinkedListModelTest {

    private LinkedListModel listOf(int... values) {
        LinkedListModel list = new LinkedListModel();
        for (int v : values) {
            list.insertAtEnd(v);
        }
        return list;
    }

    @Test
    void newListIsEmpty() {
        LinkedListModel list = new LinkedListModel();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertEquals(List.of(), list.toList());
    }

    @Test
    void insertAtBeginningAndEnd() {
        LinkedListModel list = new LinkedListModel();
        list.insertAtEnd(2);
        list.insertAtBeginning(1);
        list.insertAtEnd(3);
        assertEquals(List.of(1, 2, 3), list.toList());
        assertEquals(3, list.size());
    }

    @Test
    void insertAtPositionStartMiddleAndEnd() {
        LinkedListModel list = listOf(10, 30);
        list.insertAtPosition(1, 20);
        list.insertAtPosition(0, 5);
        list.insertAtPosition(4, 40);
        assertEquals(List.of(5, 10, 20, 30, 40), list.toList());
    }

    @Test
    void insertAtInvalidPositionIsRejectedAndListUnchanged() {
        LinkedListModel list = listOf(1, 2);
        assertThrows(IllegalArgumentException.class, () -> list.insertAtPosition(-1, 9));
        assertThrows(IllegalArgumentException.class, () -> list.insertAtPosition(3, 9));
        assertEquals(List.of(1, 2), list.toList());
    }

    @Test
    void insertIntoEmptyListAtPositionZero() {
        LinkedListModel list = new LinkedListModel();
        list.insertAtPosition(0, 4);
        assertEquals(List.of(4), list.toList());
    }

    @Test
    void deleteAtBeginningAndEnd() {
        LinkedListModel list = listOf(1, 2, 3);
        assertEquals(1, list.deleteAtBeginning());
        assertEquals(3, list.deleteAtEnd());
        assertEquals(List.of(2), list.toList());
    }

    @Test
    void deleteLastRemainingNodeEmptiesList() {
        LinkedListModel list = listOf(7);
        assertEquals(7, list.deleteAtEnd());
        assertTrue(list.isEmpty());
        list.insertAtEnd(8);
        assertEquals(List.of(8), list.toList());
    }

    @Test
    void deleteAtPositionMiddleFirstAndLast() {
        LinkedListModel list = listOf(1, 2, 3, 4);
        assertEquals(2, list.deleteAtPosition(1));
        assertEquals(1, list.deleteAtPosition(0));
        assertEquals(4, list.deleteAtPosition(1));
        assertEquals(List.of(3), list.toList());
    }

    @Test
    void deleteAtInvalidPositionIsRejected() {
        LinkedListModel list = listOf(1, 2);
        assertThrows(IllegalArgumentException.class, () -> list.deleteAtPosition(-1));
        assertThrows(IllegalArgumentException.class, () -> list.deleteAtPosition(2));
        assertEquals(2, list.size());
    }

    @Test
    void deleteFromEmptyListThrows() {
        LinkedListModel list = new LinkedListModel();
        assertThrows(IllegalStateException.class, list::deleteAtBeginning);
        assertThrows(IllegalStateException.class, list::deleteAtEnd);
        assertThrows(IllegalStateException.class, () -> list.deleteAtPosition(0));
    }

    @Test
    void searchReturnsFirstMatchOrMinusOne() {
        LinkedListModel list = listOf(5, 8, 5, 9);
        assertEquals(0, list.search(5));
        assertEquals(1, list.search(8));
        assertEquals(3, list.search(9));
        assertEquals(-1, list.search(100));
        assertEquals(-1, new LinkedListModel().search(1));
    }

    @Test
    void searchPathStopsAtMatchOrCoversWholeList() {
        LinkedListModel list = listOf(5, 8, 9);
        assertEquals(List.of(0, 1), list.getSearchPath(8));
        assertEquals(List.of(0, 1, 2), list.getSearchPath(42));
        assertEquals(List.of(), new LinkedListModel().getSearchPath(1));
    }

    @Test
    void clearEmptiesList() {
        LinkedListModel list = listOf(1, 2, 3);
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    void traversalPathListsEveryPositionInOrder() {
        assertEquals(List.of(0, 1, 2), listOf(4, 5, 6).getTraversalPath());
    }
}
