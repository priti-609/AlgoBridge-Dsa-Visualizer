package com.dsavisualizer.visualization;

import java.util.Map;

/**
 * SVG path data (24 x 24 grid) for every icon. Kept free of JavaFX so the data can be unit-tested.
 * Icons are outlines: the colour comes from the stroke, set in CSS (.icon).
 */
public final class IconPaths {

    private IconPaths() {
    }

    private static String circle(double cx, double cy, double r) {
        return "M" + (cx - r) + " " + cy + " a" + r + " " + r + " 0 1 0 " + (2 * r) + " 0 a" + r + " " + r
                + " 0 1 0 " + (-2 * r) + " 0 z ";
    }

    private static final Map<String, String> PATHS = Map.ofEntries(
            Map.entry("dashboard", "M4 4h6v6H4z M14 4h6v6h-6z M4 14h6v6H4z M14 14h6v6h-6z"),
            Map.entry("array", "M3 8h18v8H3z M9 8v8 M15 8v8"),
            Map.entry("stack", "M12 3 L3 8 l9 5 l9 -5 z M3 13 l9 5 l9 -5"),
            Map.entry("queue", "M3 7h18v10H3z M8 7v10 M13 7v10"),
            Map.entry("list", circle(5, 12, 2.5) + circle(19, 12, 2.5) + "M7.5 12h9"),
            Map.entry("tree", circle(12, 5, 2.2) + circle(6, 18, 2.2) + circle(18, 18, 2.2)
                    + "M10.9 6.9 L7.1 15.9 M13.1 6.9 l3.8 9"),
            Map.entry("bars", "M5 20V12 M10 20V6 M15 20V10 M20 20V4"),
            Map.entry("search", circle(11, 11, 6.5) + "M16 16l4.5 4.5"),
            Map.entry("book", "M5 4h13v16H7 a2 2 0 0 1 -2 -2 z M9 8h6"),
            Map.entry("moon", "M21 12.79 A9 9 0 1 1 11.21 3 A7 7 0 0 0 21 12.79 z"),
            Map.entry("sun", circle(12, 12, 4) + "M12 2v2 M12 20v2 M2 12h2 M20 12h2 M4.9 4.9l1.4 1.4 "
                    + "M17.7 17.7l1.4 1.4 M4.9 19.1l1.4 -1.4 M17.7 6.3l1.4 -1.4"),
            Map.entry("chevron", "M6 9l6 6 6 -6"),
            // AI assistant icons
            Map.entry("sparkle", "M12 3 L13.8 9.2 L20 11 L13.8 12.8 L12 19 L10.2 12.8 L4 11 L10.2 9.2 z "
                    + "M19 3 L19.6 5 L21.5 5.6 L19.6 6.2 L19 8.2 L18.4 6.2 L16.5 5.6 L18.4 5 z"),
            Map.entry("send", "M21 3 L10 14 M21 3 L14 21 L10 14 L3 10 z"),
            Map.entry("code", "M8 7 L3 12 L8 17 M16 7 L21 12 L16 17 M14 4 L10 20"),
            Map.entry("compare", "M4 8 H17 M13 4 L17 8 L13 12 M20 16 H7 M11 12 L7 16 L11 20"),
            Map.entry("chat", "M4 5 H20 V16 H10 L5 20 V16 H4 z"),
            Map.entry("copy", "M9 9 H20 V20 H9 z M5 15 V4 H16"),
            Map.entry("clock", circle(12, 12, 9) + "M12 7 V12 L15 14"),
            Map.entry("alert", "M12 3 L22 20 H2 z M12 9 V14 M12 17 V17.5"),
            Map.entry("check", "M5 12 L10 17 L20 7"),
            Map.entry("stop", "M6 6 H18 V18 H6 z"),
            Map.entry("trash", "M4 7 H20 M9 7 V4 H15 V7 M6 7 L7 20 H17 L18 7"),
            Map.entry("key", circle(8, 15, 4) + "M11 12 L20 3 M16 7 L18 9"));

    public static String of(String name) {
        String path = PATHS.get(name);
        if (path == null) {
            throw new IllegalArgumentException("Unknown icon: " + name);
        }
        return path.trim();
    }

    public static Iterable<String> names() {
        return PATHS.keySet();
    }
}
