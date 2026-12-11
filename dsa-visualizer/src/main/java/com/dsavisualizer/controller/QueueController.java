package com.dsavisualizer.controller;

import com.dsavisualizer.model.CircularQueueModel;
import com.dsavisualizer.model.QueueModel;
import com.dsavisualizer.model.QueueOperations;
import com.dsavisualizer.util.InputValidator;
import com.dsavisualizer.visualization.AbstractVisualizer;
import com.dsavisualizer.visualization.CircularQueueVisualizer;
import com.dsavisualizer.visualization.QueueVisualizer;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

/**
 * Queue page with a switch between the Linear Queue and the Circular Queue.
 * Both models implement QueueOperations, so the buttons work the same for both.
 */
public class QueueController extends AbstractStructureController {

    private static final int DEFAULT_CAPACITY = 6;

    private QueueModel linearModel = new QueueModel(DEFAULT_CAPACITY);
    private CircularQueueModel circularModel = new CircularQueueModel(DEFAULT_CAPACITY);
    private final QueueVisualizer linearViz = new QueueVisualizer();
    private final CircularQueueVisualizer circularViz = new CircularQueueVisualizer();
    private final TextField valueField = inputField("Value (-999 to 999)", 170);
    private final TextField capacityField = inputField("Capacity (1-10)", 130);
    private boolean circular;

    public QueueController() {
        ToggleButton linearButton = new ToggleButton("Linear Queue");
        ToggleButton circularButton = new ToggleButton("Circular Queue");
        linearButton.getStyleClass().addAll("segment-button", "segment-left");
        circularButton.getStyleClass().addAll("segment-button", "segment-right");
        ToggleGroup group = new ToggleGroup();
        group.getToggles().addAll(linearButton, circularButton);
        linearButton.setSelected(true);
        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);   // one mode must always stay selected
            } else {
                setMode(newToggle == circularButton);
            }
        });

        valueField.setOnAction(e -> enqueue());
        capacityField.setOnAction(e -> applyCapacity());

        StackPane host = new StackPane(linearViz, circularViz);
        Node panel = controlPanel(
                panelSection("Queue type",
                        new HBox(linearButton, circularButton),
                        hint("Linear: FRONT is always slot 0. Circular: FRONT and REAR wrap around the array.")),
                panelSection("Operations",
                        fieldGroup("Value to enqueue", valueField),
                        buttonGrid(primaryButton("Enqueue", this::enqueue), primaryButton("Dequeue", this::dequeue),
                                primaryButton("Front", this::peekFront), primaryButton("Rear", this::peekRear))),
                panelSection("Setup",
                        inputRow("Capacity (1 - 10)", capacityField, secondaryButton("Set capacity", this::applyCapacity)),
                        dangerButton("Clear", this::clear)));
        assemble(panel, host, legend("ds-element-new", "New", "ds-element-highlight", "Highlighted", "ds-element-removed", "Removed"));

        linearViz.show(linearModel.toList(), linearModel.capacity());
        circularViz.show(circularModel);
        circularViz.setVisible(false);
        circularViz.setManaged(false);
        addLearningCard("About Queues",
                "A queue is FIFO: values enter at the REAR and leave from the FRONT.",
                "Enqueue: O(1) in both queues.",
                "Dequeue: O(n) in the linear queue shown here (the remaining values shift left), O(1) in the circular queue.",
                "Front / Rear: O(1).",
                "The circular queue reuses freed slots by wrapping FRONT and REAR around with the modulo operator, so it only overflows when it is really full.",
                "Space: O(n).");
        status.info("Linear queue is empty. Type a value and press Enqueue.");
        refreshInfo();
    }

    private QueueOperations active() {
        return circular ? circularModel : linearModel;
    }

    private AbstractVisualizer activeViz() {
        if (circular) {
            return circularViz;
        }
        return linearViz;
    }

    private void setMode(boolean useCircular) {
        circular = useCircular;
        linearViz.setVisible(!circular);
        linearViz.setManaged(!circular);
        circularViz.setVisible(circular);
        circularViz.setManaged(circular);
        status.info(circular
                ? "Circular queue: FRONT and REAR wrap around the array, so freed slots are reused."
                : "Linear queue: FRONT is always slot 0; dequeue shifts the other elements left.");
        refreshInfo();
    }

    private void enqueue() {
        run(() -> {
            int value = InputValidator.parseValue(valueField.getText());
            QueueOperations queue = active();
            queue.enqueue(value);
            if (circular) {
                circularViz.animateEnqueue(circularModel);
            } else {
                linearViz.animateEnqueue(linearModel.toList(), linearModel.capacity());
            }
            status.success("Enqueued " + value + " at the REAR (index " + queue.getRearIndex() + ").");
            valueField.clear();
            valueField.requestFocus();
            refreshInfo();
        }, this::shakeActive);
    }

    private void dequeue() {
        run(() -> {
            QueueOperations queue = active();
            int value = queue.dequeue();
            if (circular) {
                circularViz.animateDequeue(circularModel);
            } else {
                linearViz.animateDequeue(linearModel.toList(), linearModel.capacity());
            }
            status.success("Dequeued " + value + " from the FRONT."
                    + (queue.isEmpty() ? " The queue is now empty."
                    : " New FRONT is " + queue.front() + " (index " + queue.getFrontIndex() + ")."));
            refreshInfo();
        }, this::shakeActive);
    }

    private void peekFront() {
        run(() -> {
            QueueOperations queue = active();
            int value = queue.front();
            animatePeek(true);
            status.info("FRONT element is " + value + " (index " + queue.getFrontIndex()
                    + "). The queue was not changed.");
        }, this::shakeActive);
    }

    private void peekRear() {
        run(() -> {
            QueueOperations queue = active();
            int value = queue.rear();
            animatePeek(false);
            status.info("REAR element is " + value + " (index " + queue.getRearIndex()
                    + "). The queue was not changed.");
        }, this::shakeActive);
    }

    private void animatePeek(boolean front) {
        if (circular) {
            circularViz.animatePeek(front);
        } else {
            linearViz.animatePeek(front);
        }
    }

    private void clear() {
        linearModel.clear();
        circularModel.clear();
        linearViz.show(linearModel.toList(), linearModel.capacity());
        circularViz.show(circularModel);
        status.info("Both queues were cleared.");
        refreshInfo();
    }

    private void applyCapacity() {
        run(() -> {
            int capacity = InputValidator.parseCapacity(capacityField.getText());
            linearModel = new QueueModel(capacity);
            circularModel = new CircularQueueModel(capacity);
            linearViz.show(linearModel.toList(), capacity);
            circularViz.show(circularModel);
            status.info("New empty queues with capacity " + capacity + " were created.");
            capacityField.clear();
            refreshInfo();
        });
    }

    private void shakeActive() {
        activeViz().shake();
    }

    private void refreshInfo() {
        QueueOperations queue = active();
        String text = "Size: " + queue.size() + " / " + queue.capacity()
                + "     FRONT index: " + queue.getFrontIndex()
                + "     REAR index: " + queue.getRearIndex()
                + "     State: " + stateText(queue.isEmpty(), queue.isFull());
        if (circular) {
            text += "\nArray slots: " + slotsText();
        }
        elementsLabel.setText("Elements (front \u2192 rear): " + queue.toList());
        detailsLabel.setText(text);
    }

    private String slotsText() {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < circularModel.capacity(); i++) {
            Integer value = circularModel.slotValue(i);
            builder.append(i == 0 ? "" : ", ").append(value == null ? "_" : String.valueOf(value));
        }
        return builder.append("]").toString();
    }
}
