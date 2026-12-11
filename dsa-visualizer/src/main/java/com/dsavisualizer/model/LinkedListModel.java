package com.dsavisualizer.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Singly linked list built from {@link ListNode} objects (no java.util.LinkedList).
 * Positions are 0-based: position 0 is the first node.
 */
public class LinkedListModel {

    private ListNode head;
    private int size;

    public void insertAtBeginning(int value) {
        ListNode node = new ListNode(value);
        node.setNext(head);
        head = node;
        size++;
    }

    public void insertAtEnd(int value) {
        ListNode node = new ListNode(value);
        if (head == null) {
            head = node;
        } else {
            ListNode current = head;
            while (current.getNext() != null) {
                current = current.getNext();
            }
            current.setNext(node);
        }
        size++;
    }

    /** Inserts so that the new node ends up at the given position (0..size). */
    public void insertAtPosition(int position, int value) {
        if (position < 0 || position > size) {
            throw new IllegalArgumentException(
                    "Position must be between 0 and " + size + " for this list.");
        }
        if (position == 0) {
            insertAtBeginning(value);
            return;
        }
        ListNode previous = nodeAt(position - 1);
        ListNode node = new ListNode(value);
        node.setNext(previous.getNext());
        previous.setNext(node);
        size++;
    }

    public int deleteAtBeginning() {
        requireNotEmpty();
        int removed = head.getValue();
        head = head.getNext();
        size--;
        return removed;
    }

    public int deleteAtEnd() {
        requireNotEmpty();
        if (head.getNext() == null) {
            int removed = head.getValue();
            head = null;
            size--;
            return removed;
        }
        ListNode previous = head;
        while (previous.getNext().getNext() != null) {
            previous = previous.getNext();
        }
        int removed = previous.getNext().getValue();
        previous.setNext(null);
        size--;
        return removed;
    }

    public int deleteAtPosition(int position) {
        requireNotEmpty();
        if (position < 0 || position >= size) {
            throw new IllegalArgumentException(
                    "Position must be between 0 and " + (size - 1) + " for this list.");
        }
        if (position == 0) {
            return deleteAtBeginning();
        }
        ListNode previous = nodeAt(position - 1);
        int removed = previous.getNext().getValue();
        previous.setNext(previous.getNext().getNext());
        size--;
        return removed;
    }

    /** Position of the first node holding the value, or -1 if it is not in the list. */
    public int search(int value) {
        int position = 0;
        for (ListNode current = head; current != null; current = current.getNext()) {
            if (current.getValue() == value) {
                return position;
            }
            position++;
        }
        return -1;
    }

    /** Positions compared while searching: 0..found, or every position if not found. */
    public List<Integer> getSearchPath(int value) {
        List<Integer> path = new ArrayList<>();
        int position = 0;
        for (ListNode current = head; current != null; current = current.getNext()) {
            path.add(position);
            if (current.getValue() == value) {
                break;
            }
            position++;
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

    /** Values from head to tail. */
    public List<Integer> toList() {
        List<Integer> items = new ArrayList<>();
        for (ListNode current = head; current != null; current = current.getNext()) {
            items.add(current.getValue());
        }
        return items;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        head = null;
        size = 0;
    }

    private ListNode nodeAt(int position) {
        ListNode current = head;
        for (int i = 0; i < position; i++) {
            current = current.getNext();
        }
        return current;
    }

    private void requireNotEmpty() {
        if (head == null) {
            throw new IllegalStateException("The list is empty: there is nothing to delete.");
        }
    }
}
