package com.dsavisualizer.util;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import java.net.URL;

/**
 * Owns the current theme and applies the matching stylesheets to a Scene.
 * Uses a JavaFX property so any UI part can listen for theme changes.
 */
public final class ThemeManager {

    /** The available themes, each linked to its CSS file. */
    public enum Theme {
        LIGHT("/css/light-theme.css"),
        DARK("/css/dark-theme.css");

        private final String path;

        Theme(String path) {
            this.path = path;
        }

        public String stylesheetUrl() {
            return resourceUrl(path);
        }

        public Theme other() {
            return this == LIGHT ? DARK : LIGHT;
        }
    }

    private static final String BASE_CSS = "/css/base.css";

    private final ObjectProperty<Theme> theme = new SimpleObjectProperty<>(Theme.LIGHT);
    private Scene scene;

    public ThemeManager() {
        theme.addListener((observable, oldTheme, newTheme) -> refresh());
    }

    public ObjectProperty<Theme> themeProperty() {
        return theme;
    }

    public Theme getTheme() {
        return theme.get();
    }

    public void toggle() {
        theme.set(theme.get().other());
    }

    /** Attaches this manager to a scene and loads the current theme into it. */
    public void apply(Scene scene) {
        this.scene = scene;
        refresh();
    }

    public static String baseStylesheetUrl() {
        return resourceUrl(BASE_CSS);
    }

    private void refresh() {
        if (scene != null) {
            scene.getStylesheets().setAll(baseStylesheetUrl(), theme.get().stylesheetUrl());
        }
    }

    private static String resourceUrl(String path) {
        URL url = ThemeManager.class.getResource(path);
        if (url == null) {
            throw new IllegalStateException("Missing resource: " + path);
        }
        return url.toExternalForm();
    }
}
