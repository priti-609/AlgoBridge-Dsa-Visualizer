package com.dsavisualizer.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A very small Markdown reader for chat answers: paragraphs, headings, bullet and numbered lists, fenced code blocks,
 * and inline **bold** and `code`. No JavaFX here, so it can be unit-tested.
 */
public final class MarkdownBlocks {

    public enum Type { PARAGRAPH, HEADING, BULLET, NUMBERED, CODE }

    /** label: the list number for NUMBERED ("1."), the language for CODE, otherwise "". */
    public record Block(Type type, String text, String label) {
    }

    public record Span(String text, boolean bold, boolean code) {
    }

    private static final Pattern BULLET = Pattern.compile("^\\s*[-*•]\\s+(.*)$");
    private static final Pattern NUMBERED = Pattern.compile("^\\s*(\\d+)[.)]\\s+(.*)$");
    private static final Pattern HEADING = Pattern.compile("^\\s*#{1,6}\\s+(.*)$");

    private MarkdownBlocks() {
    }

    public static List<Block> parse(String markdown) {
        List<Block> blocks = new ArrayList<>();
        if (markdown == null) {
            return blocks;
        }
        StringBuilder paragraph = new StringBuilder();
        StringBuilder code = null;
        String language = "";
        for (String line : markdown.replace("\r\n", "\n").split("\n", -1)) {
            if (line.stripLeading().startsWith("```")) {
                if (code == null) {
                    flush(blocks, paragraph);
                    code = new StringBuilder();
                    language = line.strip().substring(3).strip();
                } else {
                    blocks.add(new Block(Type.CODE, stripTrailingNewline(code), language));
                    code = null;
                }
                continue;
            }
            if (code != null) {
                code.append(line).append('\n');
                continue;
            }
            Matcher heading = HEADING.matcher(line);
            Matcher bullet = BULLET.matcher(line);
            Matcher numbered = NUMBERED.matcher(line);
            if (line.isBlank()) {
                flush(blocks, paragraph);
            } else if (heading.matches()) {
                flush(blocks, paragraph);
                blocks.add(new Block(Type.HEADING, heading.group(1).strip(), ""));
            } else if (bullet.matches()) {
                flush(blocks, paragraph);
                blocks.add(new Block(Type.BULLET, bullet.group(1).strip(), ""));
            } else if (numbered.matches()) {
                flush(blocks, paragraph);
                blocks.add(new Block(Type.NUMBERED, numbered.group(2).strip(), numbered.group(1) + "."));
            } else {
                if (paragraph.length() > 0) {
                    paragraph.append(' ');
                }
                paragraph.append(line.strip());
            }
        }
        if (code != null) {   // an unclosed fence (the answer was cut off): still show what we have
            blocks.add(new Block(Type.CODE, stripTrailingNewline(code), language));
        }
        flush(blocks, paragraph);
        return blocks;
    }

    /** Splits one line of text into plain, **bold** and `code` pieces. Unmatched markers stay as normal text. */
    public static List<Span> inline(String text) {
        List<Span> spans = new ArrayList<>();
        StringBuilder plain = new StringBuilder();
        int i = 0;
        while (i < text.length()) {
            if (text.startsWith("**", i)) {
                int end = text.indexOf("**", i + 2);
                if (end > i + 2) {
                    flushPlain(spans, plain);
                    spans.add(new Span(text.substring(i + 2, end), true, false));
                    i = end + 2;
                    continue;
                }
            }
            if (text.charAt(i) == '`') {
                int end = text.indexOf('`', i + 1);
                if (end > i + 1) {
                    flushPlain(spans, plain);
                    spans.add(new Span(text.substring(i + 1, end), false, true));
                    i = end + 1;
                    continue;
                }
            }
            plain.append(text.charAt(i));
            i++;
        }
        flushPlain(spans, plain);
        return spans;
    }

    private static void flush(List<Block> blocks, StringBuilder paragraph) {
        if (paragraph.length() > 0) {
            blocks.add(new Block(Type.PARAGRAPH, paragraph.toString(), ""));
            paragraph.setLength(0);
        }
    }

    private static void flushPlain(List<Span> spans, StringBuilder plain) {
        if (plain.length() > 0) {
            spans.add(new Span(plain.toString(), false, false));
            plain.setLength(0);
        }
    }

    private static String stripTrailingNewline(StringBuilder code) {
        int length = code.length();
        return length > 0 && code.charAt(length - 1) == '\n' ? code.substring(0, length - 1) : code.toString();
    }
}
