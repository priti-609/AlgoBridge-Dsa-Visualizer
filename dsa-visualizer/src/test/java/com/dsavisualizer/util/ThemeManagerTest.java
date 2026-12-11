package com.dsavisualizer.util;

import com.dsavisualizer.util.ThemeManager.Theme;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ThemeManagerTest {

    @Test
    void defaultThemeIsLight() {
        assertEquals(Theme.LIGHT, new ThemeManager().getTheme());
    }

    @Test
    void toggleSwitchesBetweenThemes() {
        ThemeManager manager = new ThemeManager();
        manager.toggle();
        assertEquals(Theme.DARK, manager.getTheme());
        manager.toggle();
        assertEquals(Theme.LIGHT, manager.getTheme());
    }

    @Test
    void allThemeStylesheetsExistOnClasspath() {
        for (Theme theme : Theme.values()) {
            assertTrue(theme.stylesheetUrl().endsWith(".css"));
        }
    }

    @Test
    void baseStylesheetExistsOnClasspath() {
        assertTrue(ThemeManager.baseStylesheetUrl().endsWith("base.css"));
    }
}
