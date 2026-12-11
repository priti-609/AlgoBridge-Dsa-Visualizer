package com.dsavisualizer.controller;

import com.dsavisualizer.model.StackModel;
import com.dsavisualizer.util.InputValidator;
import com.dsavisualizer.visualization.StackVisualizer;
import javafx.scene.Node;
import javafx.scene.control.TextField;

/** Stack page: connects the buttons to StackModel and StackVisualizer. */
public class StackController extends AbstractStructureController {

    private static final int DEFAULT_CAPACITY = 6;

    private StackModel model = new StackModel(DEFAULT_CAPACITY);
    private final StackVisualizer visualizer = new StackVisualizer();
    private final TextField valueField = inputField("Value (-999 to 999)", 170);
    private final TextField capacityField = inputField("Capacity (1-10)", 130);

    public StackController() {
        valueField.setOnAction(e -> push());
        capacityField.setOnAction(e -> applyCapacity());

        Node panel = controlPanel(
                panelSection("Operations",
                        fieldGroup("Value to push", valueField),
                        buttonGrid(primaryButton("Push", this::push), primaryButton("Pop", this::pop),
                                primaryButton("Peek", this::peek))),
                panelSection("Setup",
                        inputRow("Capacity (1 - 10)", capacityField, secondaryButton("Set capacity", this::applyCapacity)),
                        dangerButton("Clear", this::clear)));
        assemble(panel, visualizer, legend("ds-element-new", "New", "ds-element-highlight", "Highlighted", "ds-element-removed", "Removed"));

        visualizer.show(model.toList(), model.capacity());
        addLearningCard("About the Stack",
                "A stack is a LIFO structure: the last value pushed is the first value popped. All access happens at the TOP.",
                "Push: O(1)", "Pop: O(1)", "Peek: O(1)", "Space: O(n) for n stored values",
                "Overflow means pushing onto a full stack; underflow means popping or peeking an empty one.");
        status.info("The stack is empty. Type a value and press Push.");
        refreshInfo();
    }

    private void push() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            model.push(value);
            visualizer.animatePush(model.toList(), model.capacity());
            status.success("Pushed " + value + ". TOP is now index " + model.getTopIndex() + ".");
            valueField.clear();
            valueField.requestFocus();
            refreshInfo();
        }, visualizer::shake);
    }

    private void pop() {
        run(() -> {
            int value = model.pop();
            visualizer.animatePop(model.toList(), model.capacity());
            status.success("Popped " + value + " from the top."
                    + (model.isEmpty() ? " The stack is now empty." : " New TOP is " + model.peek() + "."));
            refreshInfo();
        }, visualizer::shake);
    }

    private void peek() {
        run(() -> {
            int value = model.peek();
            visualizer.animatePeek();
            status.info("Peek: the TOP element is " + value + " (index " + model.getTopIndex()
                    + "). The stack was not changed.");
        }, visualizer::shake);
    }

    private void clear() {
        model.clear();
        visualizer.show(model.toList(), model.capacity());
        status.info("The stack was cleared.");
        refreshInfo();
    }

    private void applyCapacity() {
        run(() -> {
            int capacity = InputValidator.parseCapacity(capacityField.getText());
            model = new StackModel(capacity);
            visualizer.show(model.toList(), capacity);
            status.info("A new empty stack with capacity " + capacity + " was created.");
            capacityField.clear();
            refreshInfo();
        });
    }

    private void refreshInfo() {
        elementsLabel.setText("Elements (bottom \u2192 top): " + model.toList());
        detailsLabel.setText("Size: " + model.size() + " / " + model.capacity()
                + "     TOP index: " + model.getTopIndex()
                + "     State: " + stateText(model.isEmpty(), model.isFull()));
    }
}
