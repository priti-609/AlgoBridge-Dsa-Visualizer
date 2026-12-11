package com.dsavisualizer.controller;

import com.dsavisualizer.model.BSTModel.DeleteResult;
import com.dsavisualizer.model.BSTModel;
import com.dsavisualizer.util.InputValidator;
import com.dsavisualizer.util.TextFormat;
import com.dsavisualizer.visualization.TreeVisualizer;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import java.util.ArrayList;
import java.util.List;

/** Binary Search Tree page: insert, search, delete and the four traversals, all animated. */
public class BSTController extends AbstractStructureController {

    private final BSTModel model = new BSTModel();
    private final TreeVisualizer visualizer = new TreeVisualizer();
    private final TextField valueField = inputField("Value (-999 to 999)", 170);

    public BSTController() {
        valueField.setOnAction(e -> insert());

        Node panel = controlPanel(
                panelSection("Operations",
                        fieldGroup("Value", valueField),
                        buttonGrid(primaryButton("Insert", this::insert), primaryButton("Search", this::search),
                                primaryButton("Delete", this::delete))),
                panelSection("Traversals",
                        buttonGrid(secondaryButton("Inorder", () -> traverse("Inorder", "Left, Root, Right", model.inorder())),
                                secondaryButton("Preorder", () -> traverse("Preorder", "Root, Left, Right", model.preorder())),
                                secondaryButton("Postorder", () -> traverse("Postorder", "Left, Right, Root", model.postorder())),
                                secondaryButton("Level order", () -> traverse("Level order", "row by row", model.levelOrder())))),
                panelSection("Setup",
                        buttonGrid(secondaryButton("Load sample tree", this::loadSample),
                                dangerButton("Clear", this::clear))));
        assemble(panel, visualizer, legend("ds-element-visiting", "Visiting", "ds-element-visited", "Visited",
                "ds-element-found", "Found", "ds-element-removed", "Removed"));

        addLearningCard("About the Binary Search Tree",
                "In a binary search tree every value in a node's left subtree is smaller than the node, and every value in its right subtree is bigger. "
                        + "That is what makes searching fast.",
                "Search, insert, delete: O(log n) on average when the tree is reasonably balanced, O(n) in the worst case "
                        + "(inserting 1, 2, 3, 4 ... makes a long chain). This tree does not balance itself.",
                "Traversals visit every node: O(n).",
                "Inorder (Left, Root, Right) gives the values in sorted order. Preorder is Root, Left, Right. "
                        + "Postorder is Left, Right, Root. Level order goes row by row using a queue.",
                "Deleting a node with two children copies its in-order successor (the smallest value of its right subtree) into its place.",
                "Space: O(n) for the nodes; the recursive traversals also use O(height) stack space.",
                "This tree does not store duplicate values.");

        visualizer.show(model);
        status.info("The tree is empty. Type a value and press Insert to create the root.");
        refreshInfo();
    }

    private void insert() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            if (model.size() >= TreeVisualizer.MAX_NODES) {
                throw new IllegalStateException("The visualizer shows at most " + TreeVisualizer.MAX_NODES
                        + " nodes. Delete a value before inserting another.");
            }
            List<Integer> path = model.pathTo(value);
            model.insert(value);   // throws if the value is already in the tree
            visualizer.animateInsert(model, path, value);
            if (path.isEmpty()) {
                status.success("Inserted " + value + " as the root of the tree.");
            } else {
                int parent = path.get(path.size() - 1);
                status.success("Inserted " + value + " as the " + (value < parent ? "left" : "right")
                        + " child of " + parent + " after " + path.size() + " comparison"
                        + (path.size() == 1 ? "" : "s") + ".");
            }
            valueField.clear();
            refreshInfo();
        }, visualizer::shake);
    }

    private void search() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            if (model.isEmpty()) {
                throw new IllegalStateException("The tree is empty: there is nothing to search.");
            }
            List<Integer> path = model.pathTo(value);
            boolean found = model.contains(value);
            status.info("Searching for " + value + " from the root: smaller values go left, bigger values go right ...");
            visualizer.animateVisit(path, found ? value : null, false, null, () -> {
                if (found) {
                    status.success("Found " + value + " after " + path.size() + " comparison"
                            + (path.size() == 1 ? "" : "s") + ".");
                } else {
                    status.error(value + " was not found. The search ended after " + path.size()
                            + " comparison" + (path.size() == 1 ? "" : "s") + " at an empty child.");
                }
            });
        }, visualizer::shake);
    }

    private void delete() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            List<Integer> path = model.pathTo(value);
            DeleteResult result = model.delete(value);   // throws if the tree is empty or the value is missing
            visualizer.animateDelete(model, path, value);
            status.success(describeDelete(result));
            valueField.clear();
            refreshInfo();
        }, visualizer::shake);
    }

    private String describeDelete(DeleteResult result) {
        switch (result.children()) {
            case 0:
                return "Deleted " + result.value() + ": it was a leaf, so it was simply removed.";
            case 1:
                return "Deleted " + result.value() + ": it had one child, which took its place.";
            default:
                return "Deleted " + result.value() + ": it had two children, so it was replaced by its in-order successor "
                        + result.successor() + " (the smallest value in its right subtree).";
        }
    }

    private void traverse(String name, String rule, List<Integer> order) {
        if (model.isEmpty()) {
            status.info("The tree is empty. Insert some values first.");
            return;
        }
        List<Integer> outputSoFar = new ArrayList<>();
        status.info(name + " traversal (" + rule + ") ...");
        elementsLabel.setText(name + " output: ");
        visualizer.animateVisit(order, null, true, value -> {
            outputSoFar.add(value);
            elementsLabel.setText(name + " output: " + TextFormat.arrows(outputSoFar));
        }, () -> status.success(name + " traversal complete: " + TextFormat.arrows(order)));
    }

    private void loadSample() {
        model.clear();
        for (int value : new int[] {50, 30, 70, 20, 40, 60, 80}) {
            model.insert(value);
        }
        visualizer.show(model);
        status.info("A sample tree with 7 values was loaded. Try the traversals.");
        refreshInfo();
    }

    private void clear() {
        model.clear();
        visualizer.show(model);
        status.info("The tree was cleared.");
        refreshInfo();
    }

    private void refreshInfo() {
        elementsLabel.setText("Inorder (sorted): " + (model.isEmpty() ? "-" : TextFormat.arrows(model.inorder())));
        detailsLabel.setText("Nodes: " + model.size() + " / " + TreeVisualizer.MAX_NODES + " (visualizer limit)"
                + "     Height: " + model.height() + " level" + (model.height() == 1 ? "" : "s"));
    }
}
