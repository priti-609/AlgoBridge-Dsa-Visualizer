package com.dsavisualizer.model;

import com.dsavisualizer.model.BSTModel.DeleteResult;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BSTModelTest {

    /** Tree:        50
     *             /    \
     *           30      70
     *          /  \    /  \
     *        20   40  60   80   */
    private BSTModel sampleTree() {
        BSTModel tree = new BSTModel();
        for (int value : new int[] {50, 30, 70, 20, 40, 60, 80}) {
            tree.insert(value);
        }
        return tree;
    }

    @Test
    void newTreeIsEmpty() {
        BSTModel tree = new BSTModel();
        assertTrue(tree.isEmpty());
        assertEquals(0, tree.height());
        assertEquals(List.of(), tree.inorder());
        assertEquals(List.of(), tree.levelOrder());
        assertFalse(tree.contains(1));
    }

    @Test
    void traversalsOfKnownTree() {
        BSTModel tree = sampleTree();
        assertEquals(List.of(20, 30, 40, 50, 60, 70, 80), tree.inorder());
        assertEquals(List.of(50, 30, 20, 40, 70, 60, 80), tree.preorder());
        assertEquals(List.of(20, 40, 30, 60, 80, 70, 50), tree.postorder());
        assertEquals(List.of(50, 30, 70, 20, 40, 60, 80), tree.levelOrder());
        assertEquals(7, tree.size());
        assertEquals(3, tree.height());
    }

    @Test
    void duplicateInsertIsRejectedAndTreeUnchanged() {
        BSTModel tree = sampleTree();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> tree.insert(40));
        assertTrue(ex.getMessage().contains("already"));
        assertEquals(7, tree.size());
    }

    @Test
    void containsAndPathTo() {
        BSTModel tree = sampleTree();
        assertTrue(tree.contains(60));
        assertFalse(tree.contains(65));
        assertEquals(List.of(50, 70, 60), tree.pathTo(60));
        assertEquals(List.of(50, 30, 40), tree.pathTo(40));
        assertEquals(List.of(50, 70, 80), tree.pathTo(85));   // stops where the value would be inserted
        assertEquals(List.of(), new BSTModel().pathTo(5));
    }

    @Test
    void deleteLeaf() {
        BSTModel tree = sampleTree();
        DeleteResult result = tree.delete(20);
        assertEquals(0, result.children());
        assertEquals(List.of(30, 40, 50, 60, 70, 80), tree.inorder());
        assertEquals(6, tree.size());
    }

    @Test
    void deleteNodeWithOneChild() {
        BSTModel tree = sampleTree();
        tree.delete(20);
        DeleteResult result = tree.delete(30);   // only child 40 is left
        assertEquals(1, result.children());
        assertEquals(List.of(50, 40, 70, 60, 80), tree.preorder());
    }

    @Test
    void deleteNodeWithTwoChildrenUsesInorderSuccessor() {
        BSTModel tree = sampleTree();
        DeleteResult result = tree.delete(50);   // root with two children
        assertEquals(2, result.children());
        assertEquals(60, result.successor());
        assertEquals(List.of(60, 30, 20, 40, 70, 80), tree.preorder());
        assertEquals(List.of(20, 30, 40, 60, 70, 80), tree.inorder());
    }

    @Test
    void deleteRootOfSingleNodeTreeAndSkewedTree() {
        BSTModel single = new BSTModel();
        single.insert(5);
        single.delete(5);
        assertTrue(single.isEmpty());
        single.insert(9);
        assertEquals(List.of(9), single.inorder());

        BSTModel chain = new BSTModel();
        for (int i = 1; i <= 5; i++) {
            chain.insert(i);
        }
        assertEquals(5, chain.height());   // sorted input makes a chain
        chain.delete(1);
        assertEquals(List.of(2, 3, 4, 5), chain.inorder());
    }

    @Test
    void deleteErrors() {
        assertThrows(IllegalStateException.class, () -> new BSTModel().delete(1));
        BSTModel tree = sampleTree();
        assertThrows(IllegalArgumentException.class, () -> tree.delete(99));
        assertEquals(7, tree.size());
    }

    @Test
    void negativeValuesWork() {
        BSTModel tree = new BSTModel();
        for (int value : new int[] {0, -5, 5, -10, -1}) {
            tree.insert(value);
        }
        assertEquals(List.of(-10, -5, -1, 0, 5), tree.inorder());
    }

    @Test
    void randomInsertsAndDeletesKeepTheTreeValid() {
        Random random = new Random(7);
        for (int round = 0; round < 100; round++) {
            BSTModel tree = new BSTModel();
            List<Integer> expected = new ArrayList<>();
            for (int i = 0; i < 30; i++) {
                int value = random.nextInt(60);
                if (!expected.contains(value)) {
                    tree.insert(value);
                    expected.add(value);
                }
            }
            Collections.shuffle(expected, random);
            for (int i = 0; i < expected.size(); i++) {
                int value = expected.get(i);
                tree.delete(value);
                List<Integer> remaining = new ArrayList<>(expected.subList(i + 1, expected.size()));
                Collections.sort(remaining);
                assertEquals(remaining, tree.inorder());
                assertEquals(remaining.size(), tree.size());
                assertEquals(remaining.size(), tree.levelOrder().size());
            }
            assertTrue(tree.isEmpty());
        }
    }
}
