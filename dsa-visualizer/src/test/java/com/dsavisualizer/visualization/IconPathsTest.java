package com.dsavisualizer.visualization;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** Checks every icon's SVG path syntax, so a typo cannot silently produce a broken icon. */
class IconPathsTest {

    private static final Pattern TOKEN = Pattern.compile("[MmLlHhVvAaZz]|-?\\d+\\.?\\d*|-?\\.\\d+");

    private static int argumentCount(char command) {
        switch (Character.toUpperCase(command)) {
            case 'M':
            case 'L':
                return 2;
            case 'H':
            case 'V':
                return 1;
            case 'A':
                return 7;
            case 'Z':
                return 0;
            default:
                throw new IllegalArgumentException("Unexpected command " + command);
        }
    }

    /** Returns null when the path is valid, otherwise a description of the problem. */
    private static String validate(String path) {
        String leftover = TOKEN.matcher(path).replaceAll(" ").replaceAll("[\\s,]+", "");
        if (!leftover.isEmpty()) {
            return "unexpected characters: " + leftover;
        }
        Matcher matcher = TOKEN.matcher(path);
        List<String> tokens = new ArrayList<>();
        while (matcher.find()) {
            tokens.add(matcher.group());
        }
        if (tokens.isEmpty()) {
            return "empty path";
        }
        if (Character.toUpperCase(tokens.get(0).charAt(0)) != 'M') {
            return "must start with a move command";
        }
        char command = 0;
        int index = 0;
        while (index < tokens.size()) {
            String token = tokens.get(index);
            if (Character.isLetter(token.charAt(0))) {
                command = token.charAt(0);
                index++;
                if (Character.toUpperCase(command) == 'Z') {
                    continue;
                }
            } else if (command == 0 || Character.toUpperCase(command) == 'Z') {
                return "number without a command: " + token;
            }
            int needed = argumentCount(command);
            if (index + needed > tokens.size()) {
                return "command " + command + " is missing arguments";
            }
            for (int k = 0; k < needed; k++) {
                if (Character.isLetter(tokens.get(index + k).charAt(0))) {
                    return "command " + command + " has too few numbers";
                }
            }
            if (Character.toUpperCase(command) == 'A') {
                String largeArc = tokens.get(index + 3);
                String sweep = tokens.get(index + 4);
                if (!(largeArc.equals("0") || largeArc.equals("1")) || !(sweep.equals("0") || sweep.equals("1"))) {
                    return "arc flags must be 0 or 1";
                }
            }
            index += needed;
        }
        return null;
    }

    @Test
    void everyIconHasValidPathData() {
        for (String name : IconPaths.names()) {
            assertNull(validate(IconPaths.of(name)));
        }
    }

    @Test
    void theValidatorCatchesBrokenPaths() {
        assertTrue(validate("M3 4h") != null);
        assertTrue(validate("M3 4 l5") != null);
        assertTrue(validate("M3 4 a2 2 0 2 1 5 5") != null);
        assertTrue(validate("3 4 h5") != null);
        assertTrue(validate("M3 4 x5") != null);
    }

    @Test
    void allIconsNeededByTheAppExist() {
        for (String name : new String[] {"dashboard", "array", "stack", "queue", "list", "tree", "bars", "search",
                "book", "moon", "sun", "chevron", "sparkle", "send", "code", "compare", "chat", "copy", "clock", "alert",
                "check", "stop", "trash", "key"}) {
            assertFalse(IconPaths.of(name).isEmpty());
        }
        assertThrows(IllegalArgumentException.class, () -> IconPaths.of("nope"));
    }
}
