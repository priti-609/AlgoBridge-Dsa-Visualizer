package com.dsavisualizer.visualization;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

/**
 * Two-part page body: a fixed-width control panel on the left and the stage (visualization) on the right.
 * When the window is too narrow the panel is placed above the stage instead.
 */
public class WorkbenchLayout extends Pane {

    private final Node panel;
    private final Node stage;
    private final double panelWidth;
    private final double breakpoint;
    private final double gap;

    public WorkbenchLayout(Node panel, Node stage, double panelWidth, double breakpoint, double gap) {
        this.panel = panel;
        this.stage = stage;
        this.panelWidth = panelWidth;
        this.breakpoint = breakpoint;
        this.gap = gap;
        getChildren().addAll(panel, stage);
    }

    @Override
    public Orientation getContentBias() {
        return Orientation.HORIZONTAL;
    }

    @Override
    protected double computeMinWidth(double height) {
        return 300;
    }

    @Override
    protected double computePrefWidth(double height) {
        return 300;
    }

    @Override
    protected double computePrefHeight(double width) {
        return arrange(width > 0 ? width : 300, false);
    }

    @Override
    protected double computeMinHeight(double width) {
        return computePrefHeight(width);
    }

    @Override
    protected void layoutChildren() {
        arrange(getWidth(), true);
    }

    private double arrange(double width, boolean apply) {
        if (GridMath.sideBySide(width, breakpoint)) {
            double stageWidth = width - panelWidth - gap;
            double panelHeight = panel.prefHeight(panelWidth);
            double stageHeight = stage.prefHeight(stageWidth);
            if (apply) {
                panel.resizeRelocate(0, 0, panelWidth, panelHeight);
                stage.resizeRelocate(panelWidth + gap, 0, stageWidth, stageHeight);
            }
            return Math.max(panelHeight, stageHeight);
        }
        double panelHeight = panel.prefHeight(width);
        double stageHeight = stage.prefHeight(width);
        if (apply) {
            panel.resizeRelocate(0, 0, width, panelHeight);
            stage.resizeRelocate(0, panelHeight + gap, width, stageHeight);
        }
        return panelHeight + gap + stageHeight;
    }
}
