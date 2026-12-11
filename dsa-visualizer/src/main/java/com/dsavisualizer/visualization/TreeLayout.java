package com.dsavisualizer.visualization;

import com.dsavisualizer.model.TreeNode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Decides where every tree node goes. x comes from the in-order position (rank) and y from the depth.
 * Two neighbouring nodes in in-order are always on different levels, so nodes can never overlap.
 * This class has no JavaFX code, so it is unit-tested.
 */
public final class TreeLayout {

    /** rank = position in in-order (0 = leftmost), depth = level (0 = root), parent = parent value or null. */
    public record Placed(int value, int rank, int depth, Integer parent) {
    }

    private TreeLayout() {
    }

    /** In-order walk with an explicit stack (no recursion), remembering each node's depth and parent. */
    public static Map<Integer, Placed> compute(TreeNode root) {
        Map<Integer, Placed> layout = new LinkedHashMap<>();
        List<TreeNode> nodeStack = new ArrayList<>();
        List<Integer> depthStack = new ArrayList<>();
        List<Integer> parentStack = new ArrayList<>();
        TreeNode current = root;
        int depth = 0;
        Integer parent = null;
        int rank = 0;
        while (current != null || !nodeStack.isEmpty()) {
            while (current != null) {
                nodeStack.add(current);
                depthStack.add(depth);
                parentStack.add(parent);
                parent = current.getValue();
                depth++;
                current = current.getLeft();
            }
            int top = nodeStack.size() - 1;
            TreeNode node = nodeStack.remove(top);
            int nodeDepth = depthStack.remove(top);
            Integer nodeParent = parentStack.remove(top);
            layout.put(node.getValue(), new Placed(node.getValue(), rank++, nodeDepth, nodeParent));
            current = node.getRight();
            parent = node.getValue();
            depth = nodeDepth + 1;
        }
        return layout;
    }

    public static int maxDepth(Map<Integer, Placed> layout) {
        int max = 0;
        for (Placed placed : layout.values()) {
            max = Math.max(max, placed.depth());
        }
        return max;
    }

}
