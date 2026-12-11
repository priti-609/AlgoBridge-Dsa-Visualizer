package com.dsavisualizer.controller;

import com.dsavisualizer.model.ArrayModel;
import com.dsavisualizer.util.InputValidator;
import com.dsavisualizer.visualization.ArraySlotsVisualizer;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import java.util.List;
import java.util.Random;

/** Array page: create, insert, append, delete, update, search and display with animation. */
public class ArrayController extends AbstractStructureController {

    private static final int DEFAULT_CAPACITY = 8;

    private ArrayModel model = new ArrayModel(DEFAULT_CAPACITY);
    private final ArraySlotsVisualizer visualizer = new ArraySlotsVisualizer();
    private final Random random = new Random();
    private final TextField valueField = inputField("Value (-999 to 999)", 170);
    private final TextField indexField = inputField("Index (0, 1, 2 ...)", 150);
    private final TextField capacityField = inputField("Capacity (1-10)", 130);

    public ArrayController() {
        valueField.setOnAction(e -> append());
        capacityField.setOnAction(e -> createArray());

        Node panel = controlPanel(
                panelSection("Setup",
                        inputRow("Capacity (1 - 10)", capacityField, secondaryButton("Create array", this::createArray)),
                        buttonGrid(secondaryButton("Fill with random", this::fillRandom),
                                dangerButton("Clear", this::clear))),
                panelSection("Inputs",
                        fieldRow(fieldGroup("Value", valueField), fieldGroup("Index (0 = first)", indexField))),
                panelSection("Change the array",
                        buttonGrid(primaryButton("Insert at index", this::insertAtIndex),
                                primaryButton("Append (at end)", this::append),
                                primaryButton("Delete at index", this::deleteAtIndex),
                                primaryButton("Update at index", this::updateAtIndex))),
                panelSection("Find and show",
                        buttonGrid(secondaryButton("Search value", this::search),
                                secondaryButton("Display (traverse)", this::display))));
        assemble(panel, visualizer, legend("ds-element-highlight", "Selected", "ds-element-new", "New",
                "ds-element-removed", "Removed", "ds-element-visiting", "Visiting"));

        addLearningCard("About the Array",
                "An array keeps its elements in consecutive slots, so any element can be reached directly by its index.",
                "Access or update by index: O(1)",
                "Search in an unsorted array (linear): O(n)",
                "Insert at an index: O(n) - the elements after it shift one place right (inserting at the end is O(1) when there is free space)",
                "Delete at an index: O(n) - the elements after it shift one place left",
                "Space: O(n) for the capacity of the array",
                "This array has a fixed capacity: inserting into a full array is refused (overflow).");

        visualizer.show(model.slots(), -1);
        status.info("The array is empty (capacity " + model.capacity() + "). Type a value and press Append, or Insert at an index.");
        refreshInfo();
    }

    private void insertAtIndex() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            int index = InputValidator.parseIndex(indexField.getText());
            doInsert(index, value);
        }, visualizer::shake);
    }

    private void append() {
        run(() -> doInsert(model.size(), InputValidator.parseValue(valueField.getText())), visualizer::shake);
    }

    private void doInsert(int index, int value) {
        model.insert(index, value);
        visualizer.animateInsert(model.slots(), index);
        int shifted = model.size() - 1 - index;
        status.success("Inserted " + value + " at index " + index + "."
                + (shifted > 0 ? " " + shifted + " element" + (shifted == 1 ? "" : "s") + " shifted right." : ""));
        valueField.clear();
        refreshInfo();
    }

    private void deleteAtIndex() {
        run(() -> {
            int index = InputValidator.parseIndex(indexField.getText());
            int removed = model.deleteAt(index);
            visualizer.animateDelete(model.slots(), index);
            int shifted = model.size() - index;
            status.success("Deleted " + removed + " from index " + index + "."
                    + (shifted > 0 ? " " + shifted + " element" + (shifted == 1 ? "" : "s") + " shifted left." : ""));
            refreshInfo();
        }, visualizer::shake);
    }

    private void updateAtIndex() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            int index = InputValidator.parseIndex(indexField.getText());
            int old = model.update(index, value);
            visualizer.animateUpdate(model.slots(), index);
            status.success("Updated index " + index + ": " + old + " \u2192 " + value + ".");
            refreshInfo();
        }, visualizer::shake);
    }

    private void search() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            if (model.isEmpty()) {
                throw new IllegalStateException("The array is empty: there is nothing to search.");
            }
            List<Integer> path = model.getSearchPath(value);
            int found = model.search(value);
            status.info("Searching for " + value + " from index 0 ...");
            visualizer.animateVisit(path, found, () -> {
                if (found >= 0) {
                    status.success("Found " + value + " at index " + found + " after " + path.size()
                            + " comparison" + (path.size() == 1 ? "" : "s") + ".");
                } else {
                    status.error(value + " was not found. All " + path.size() + " elements were checked.");
                }
            });
        }, visualizer::shake);
    }

    private void display() {
        run(() -> {
            if (model.isEmpty()) {
                status.info("The array is empty. There is nothing to display.");
                return;
            }
            List<Integer> path = model.getTraversalPath();
            status.info("Visiting every element from index 0 ...");
            visualizer.animateVisit(path, -1, () -> status.success("Array: " + model.toList()));
        });
    }

    private void fillRandom() {
        model.clear();
        for (int i = 0; i < model.capacity(); i++) {
            model.append(1 + random.nextInt(99));
        }
        visualizer.show(model.slots(), -1);
        status.info("The array was filled with " + model.capacity() + " random numbers.");
        refreshInfo();
    }

    private void clear() {
        model.clear();
        visualizer.show(model.slots(), -1);
        status.info("The array was cleared.");
        refreshInfo();
    }

    private void createArray() {
        run(() -> {
            int capacity = InputValidator.parseCapacity(capacityField.getText());
            model = new ArrayModel(capacity);
            visualizer.show(model.slots(), -1);
            status.info("A new empty array with capacity " + capacity + " was created.");
            capacityField.clear();
            refreshInfo();
        });
    }

    private void refreshInfo() {
        elementsLabel.setText("Array: " + model.toList());
        detailsLabel.setText("Size: " + model.size() + " / " + model.capacity()
                + "     State: " + stateText(model.isEmpty(), model.isFull())
                + "     Indices start at 0.");
    }
}
