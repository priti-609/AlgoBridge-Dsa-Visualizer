package com.dsavisualizer.visualization;

import com.dsavisualizer.model.BSTModel;
import com.dsavisualizer.visualization.TreeLayout.Placed;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TreeLayoutTest {

    @Test
    void emptyTreeHasEmptyLayout() {
        assertTrue(TreeLayout.compute(new BSTModel().getRoot()).isEmpty());
    }

    @Test
    void ranksFollowInorderAndDepthsFollowLevels() {
        BSTModel tree = new BSTModel();
        for (int value : new int[] {50, 30, 70, 20, 40, 60, 80}) {
            tree.insert(value);
        }
        Map<Integer, Placed> layout = TreeLayout.compute(tree.getRoot());
        assertEquals(0, layout.get(20).rank());
        assertEquals(3, layout.get(50).rank());
        assertEquals(6, layout.get(80).rank());
        assertEquals(0, layout.get(50).depth());
        assertEquals(1, layout.get(70).depth());
        assertEquals(2, layout.get(60).depth());
        assertEquals(2, TreeLayout.maxDepth(layout));
        assertNull(layout.get(50).parent());
        assertEquals(30, layout.get(20).parent());
    }

    @Test
    void noTwoNodesEverShareAPosition() {
        Random random = new Random(3);
        for (int round = 0; round < 100; round++) {
            BSTModel tree = new BSTModel();
            for (int i = 0; i < 15; i++) {
                try {
                    tree.insert(random.nextInt(100));
                } catch (IllegalArgumentException duplicate) {
                    // skip duplicates
                }
            }
            Map<Integer, Placed> layout = TreeLayout.compute(tree.getRoot());
            Set<String> spots = new HashSet<>();
            Set<Integer> ranks = new HashSet<>();
            for (Placed placed : layout.values()) {
                assertTrue(spots.add(placed.rank() + "," + placed.depth()));
                assertTrue(ranks.add(placed.rank()));
            }
            assertEquals(tree.size(), layout.size());
        }
    }

    @Test
    void consecutiveInorderNodesAreOnDifferentLevels() {
        BSTModel tree = new BSTModel();
        for (int value : new int[] {8, 3, 10, 1, 6, 14, 4, 7, 13}) {
            tree.insert(value);
        }
        Map<Integer, Placed> layout = TreeLayout.compute(tree.getRoot());
        Placed[] byRank = new Placed[layout.size()];
        for (Placed placed : layout.values()) {
            byRank[placed.rank()] = placed;
        }
        for (int i = 1; i < byRank.length; i++) {
            assertTrue(byRank[i - 1].depth() != byRank[i].depth());
        }
    }
}
