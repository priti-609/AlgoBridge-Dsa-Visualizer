package com.dsavisualizer.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

/** Runs thousands of random operations on each data structure and compares it with Java's own collection. */
class ModelDifferentialTest {

    @Test
    void stackBehavesLikeADeque() {
        Random random = new Random(1);
        for (int round = 0; round < 200; round++) {
            int capacity = 1 + random.nextInt(8);
            StackModel stack = new StackModel(capacity);
            ArrayDeque<Integer> reference = new ArrayDeque<>();
            for (int op = 0; op < 120; op++) {
                int choice = random.nextInt(3);
                if (choice == 0) {
                    int value = random.nextInt(100);
                    if (reference.size() == capacity) {
                        assertThrows(IllegalStateException.class, () -> stack.push(value));
                    } else {
                        stack.push(value);
                        reference.push(value);
                    }
                } else if (choice == 1) {
                    if (reference.isEmpty()) {
                        assertThrows(IllegalStateException.class, stack::pop);
                    } else {
                        assertEquals(reference.pop(), stack.pop());
                    }
                } else if (reference.isEmpty()) {
                    assertThrows(IllegalStateException.class, stack::peek);
                } else {
                    assertEquals(reference.peek(), stack.peek());
                }
                assertEquals(reference.size(), stack.size());
                assertEquals(reference.isEmpty(), stack.isEmpty());
                assertEquals(reference.size() == capacity, stack.isFull());
            }
        }
    }

    private void checkQueue(QueueOperations queue, long seed) {
        Random random = new Random(seed);
        int capacity = queue.capacity();
        ArrayDeque<Integer> reference = new ArrayDeque<>();
        for (int op = 0; op < 150; op++) {
            int choice = random.nextInt(4);
            if (choice == 0) {
                int value = random.nextInt(100);
                if (reference.size() == capacity) {
                    assertThrows(IllegalStateException.class, () -> queue.enqueue(value));
                } else {
                    queue.enqueue(value);
                    reference.addLast(value);
                }
            } else if (choice == 1) {
                if (reference.isEmpty()) {
                    assertThrows(IllegalStateException.class, queue::dequeue);
                } else {
                    assertEquals(reference.pollFirst(), queue.dequeue());
                }
            } else if (choice == 2) {
                if (reference.isEmpty()) {
                    assertThrows(IllegalStateException.class, queue::front);
                } else {
                    assertEquals(reference.peekFirst(), queue.front());
                    assertEquals(reference.peekLast(), queue.rear());
                }
            }
            assertEquals(new ArrayList<>(reference).toString(), queue.toList().toString());
            assertEquals(reference.size(), queue.size());
            assertEquals(reference.isEmpty() ? -1 : queue.getFrontIndex(), queue.getFrontIndex());
            if (reference.isEmpty()) {
                assertEquals(-1, queue.getRearIndex());
            } else {
                assertTrue(queue.getFrontIndex() >= 0 && queue.getFrontIndex() < capacity);
                assertTrue(queue.getRearIndex() >= 0 && queue.getRearIndex() < capacity);
            }
        }
    }

    @Test
    void linearAndCircularQueuesBehaveLikeADeque() {
        for (int round = 0; round < 150; round++) {
            int capacity = 1 + round % 7;
            checkQueue(new QueueModel(capacity), round);
            checkQueue(new CircularQueueModel(capacity), 1000 + round);
        }
    }

    @Test
    void circularQueueSlotsMatchItsLogicalContents() {
        Random random = new Random(3);
        CircularQueueModel queue = new CircularQueueModel(5);
        for (int op = 0; op < 500; op++) {
            if (random.nextBoolean() && !queue.isFull()) {
                queue.enqueue(random.nextInt(100));
            } else if (!queue.isEmpty()) {
                queue.dequeue();
            }
            List<Integer> fromSlots = new ArrayList<>();
            int count = 0;
            for (int i = 0; i < queue.capacity(); i++) {
                if (queue.slotValue(i) != null) {
                    count++;
                }
            }
            assertEquals(queue.size(), count);
            if (!queue.isEmpty()) {
                for (int k = 0; k < queue.size(); k++) {
                    fromSlots.add(queue.slotValue((queue.getFrontIndex() + k) % queue.capacity()));
                }
                assertEquals(queue.toList().toString(), fromSlots.toString());
                assertEquals(queue.rear(), queue.slotValue(queue.getRearIndex()));
            }
        }
    }

    @Test
    void linkedListBehavesLikeAnArrayList() {
        Random random = new Random(4);
        for (int round = 0; round < 200; round++) {
            LinkedListModel list = new LinkedListModel();
            List<Integer> reference = new ArrayList<>();
            for (int op = 0; op < 100; op++) {
                int choice = random.nextInt(7);
                int value = random.nextInt(20);
                if (choice == 0) {
                    list.insertAtBeginning(value);
                    reference.add(0, value);
                } else if (choice == 1) {
                    list.insertAtEnd(value);
                    reference.add(value);
                } else if (choice == 2) {
                    int position = random.nextInt(reference.size() + 3) - 1;
                    if (position < 0 || position > reference.size()) {
                        assertThrows(IllegalArgumentException.class, () -> list.insertAtPosition(position, value));
                    } else {
                        list.insertAtPosition(position, value);
                        reference.add(position, value);
                    }
                } else if (choice == 3) {
                    if (reference.isEmpty()) {
                        assertThrows(IllegalStateException.class, list::deleteAtBeginning);
                    } else {
                        assertEquals(reference.remove(0), list.deleteAtBeginning());
                    }
                } else if (choice == 4) {
                    if (reference.isEmpty()) {
                        assertThrows(IllegalStateException.class, list::deleteAtEnd);
                    } else {
                        assertEquals(reference.remove(reference.size() - 1), list.deleteAtEnd());
                    }
                } else if (choice == 5) {
                    if (reference.isEmpty()) {
                        assertThrows(IllegalStateException.class, () -> list.deleteAtPosition(0));
                    } else {
                        int position = random.nextInt(reference.size() + 2) - 1;
                        if (position < 0 || position >= reference.size()) {
                            assertThrows(IllegalArgumentException.class, () -> list.deleteAtPosition(position));
                        } else {
                            assertEquals(reference.remove(position), list.deleteAtPosition(position));
                        }
                    }
                } else {
                    assertEquals(reference.indexOf(value), list.search(value));
                }
                assertEquals(reference.toString(), list.toList().toString());
                assertEquals(reference.size(), list.size());
            }
        }
    }

    @Test
    void arrayModelBehavesLikeABoundedArrayList() {
        Random random = new Random(6);
        for (int round = 0; round < 200; round++) {
            int capacity = 1 + random.nextInt(8);
            ArrayModel array = new ArrayModel(capacity);
            List<Integer> reference = new ArrayList<>();
            for (int op = 0; op < 100; op++) {
                int choice = random.nextInt(5);
                int value = random.nextInt(20);
                int index = random.nextInt(capacity + 2) - 1;
                if (choice == 0) {
                    if (reference.size() == capacity) {
                        assertThrows(IllegalStateException.class, () -> array.insert(Math.max(0, index), value));
                    } else if (index < 0 || index > reference.size()) {
                        assertThrows(IllegalArgumentException.class, () -> array.insert(index, value));
                    } else {
                        array.insert(index, value);
                        reference.add(index, value);
                    }
                } else if (choice == 1) {
                    if (reference.isEmpty()) {
                        assertThrows(IllegalStateException.class, () -> array.deleteAt(Math.max(0, index)));
                    } else if (index < 0 || index >= reference.size()) {
                        assertThrows(IllegalArgumentException.class, () -> array.deleteAt(index));
                    } else {
                        assertEquals(reference.remove(index), array.deleteAt(index));
                    }
                } else if (choice == 2) {
                    if (reference.isEmpty()) {
                        assertThrows(IllegalStateException.class, () -> array.update(Math.max(0, index), value));
                    } else if (index < 0 || index >= reference.size()) {
                        assertThrows(IllegalArgumentException.class, () -> array.update(index, value));
                    } else {
                        assertEquals(reference.set(index, value), array.update(index, value));
                    }
                } else if (choice == 3) {
                    assertEquals(reference.indexOf(value), array.search(value));
                } else if (reference.size() < capacity) {
                    array.append(value);
                    reference.add(value);
                }
                assertEquals(reference.toString(), array.toList().toString());
            }
        }
    }

    @Test
    void bstBehavesLikeATreeSet() {
        Random random = new Random(8);
        for (int round = 0; round < 200; round++) {
            BSTModel tree = new BSTModel();
            TreeSet<Integer> reference = new TreeSet<>();
            for (int op = 0; op < 120; op++) {
                int value = random.nextInt(40) - 10;
                int choice = random.nextInt(3);
                if (choice == 0) {
                    if (reference.contains(value)) {
                        assertThrows(IllegalArgumentException.class, () -> tree.insert(value));
                    } else {
                        tree.insert(value);
                        reference.add(value);
                    }
                } else if (choice == 1) {
                    if (reference.isEmpty()) {
                        assertThrows(IllegalStateException.class, () -> tree.delete(value));
                    } else if (!reference.contains(value)) {
                        assertThrows(IllegalArgumentException.class, () -> tree.delete(value));
                    } else {
                        tree.delete(value);
                        reference.remove(value);
                    }
                } else {
                    assertEquals(reference.contains(value), tree.contains(value));
                    List<Integer> path = tree.pathTo(value);
                    assertEquals(reference.contains(value), !path.isEmpty() && path.get(path.size() - 1) == value);
                }
                assertEquals(new ArrayList<>(reference).toString(), tree.inorder().toString());
                assertEquals(reference.size(), tree.size());
                assertEquals(reference.size(), tree.preorder().size());
                assertEquals(reference.size(), tree.postorder().size());
                assertEquals(reference.size(), tree.levelOrder().size());
            }
        }
    }

    @Test
    void bstSurvivesAVeryDeepSkewedTree() {
        BSTModel tree = new BSTModel();
        int n = 20000;
        for (int i = 0; i < n; i++) {
            tree.insert(i);            // sorted input: every node has only a right child
        }
        assertEquals(n, tree.size());
        assertEquals(n, tree.height());
        assertEquals(n, tree.inorder().size());
        assertEquals(n, tree.preorder().size());
        assertEquals(n, tree.postorder().size());
        assertEquals(n, tree.levelOrder().size());
    }
}
