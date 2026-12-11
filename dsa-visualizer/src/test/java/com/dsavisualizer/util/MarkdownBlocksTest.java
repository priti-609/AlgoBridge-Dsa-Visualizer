package com.dsavisualizer.util;

import com.dsavisualizer.util.MarkdownBlocks.Block;
import com.dsavisualizer.util.MarkdownBlocks.Span;
import com.dsavisualizer.util.MarkdownBlocks.Type;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MarkdownBlocksTest {

    @Test
    void parsesParagraphsListsHeadingsAndCode() {
        String text = "## Stack\nA stack is LIFO.\nIt has push and pop.\n\n- push adds\n* pop removes\n\n"
                + "1. First\n2) Second\n\n```java\nstack.push(1);\n\nstack.pop();\n```\nDone.";
        List<Block> blocks = MarkdownBlocks.parse(text);

        assertEquals(new Block(Type.HEADING, "Stack", ""), blocks.get(0));
        assertEquals(new Block(Type.PARAGRAPH, "A stack is LIFO. It has push and pop.", ""), blocks.get(1));
        assertEquals(new Block(Type.BULLET, "push adds", ""), blocks.get(2));
        assertEquals(new Block(Type.BULLET, "pop removes", ""), blocks.get(3));
        assertEquals(new Block(Type.NUMBERED, "First", "1."), blocks.get(4));
        assertEquals(new Block(Type.NUMBERED, "Second", "2."), blocks.get(5));
        assertEquals(new Block(Type.CODE, "stack.push(1);\n\nstack.pop();", "java"), blocks.get(6));
        assertEquals(new Block(Type.PARAGRAPH, "Done.", ""), blocks.get(7));
        assertEquals(8, blocks.size());
    }

    @Test
    void anUnclosedCodeFenceStillShowsTheCode() {
        List<Block> blocks = MarkdownBlocks.parse("Look:\n```\nint a = 1;");
        assertEquals(Type.CODE, blocks.get(1).type());
        assertEquals("int a = 1;", blocks.get(1).text());
    }

    @Test
    void emptyAndNullInputGiveNoBlocks() {
        assertTrue(MarkdownBlocks.parse(null).isEmpty());
        assertTrue(MarkdownBlocks.parse("  \n\n").isEmpty());
    }

    @Test
    void inlineBoldAndCode() {
        List<Span> spans = MarkdownBlocks.inline("Use **push** to add and `pop()` to remove.");
        assertEquals(List.of(new Span("Use ", false, false), new Span("push", true, false),
                new Span(" to add and ", false, false), new Span("pop()", false, true),
                new Span(" to remove.", false, false)), spans);
    }

    @Test
    void unmatchedMarkersStayAsText() {
        assertEquals(List.of(new Span("2 ** 3 and a ` tick", false, false)), MarkdownBlocks.inline("2 ** 3 and a ` tick"));
        assertTrue(MarkdownBlocks.inline("").isEmpty());
    }
}
