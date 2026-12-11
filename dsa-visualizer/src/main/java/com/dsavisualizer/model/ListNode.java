package com.dsavisualizer.model;

/** One node of the singly linked list: a value and a reference to the next node. */
public class ListNode {

    private final int value;
    private ListNode next;

    public ListNode(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public ListNode getNext() {
        return next;
    }

    public void setNext(ListNode next) {
        this.next = next;
    }
}
