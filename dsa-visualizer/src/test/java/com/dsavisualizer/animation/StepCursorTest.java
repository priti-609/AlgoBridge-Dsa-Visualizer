package com.dsavisualizer.animation;

import com.dsavisualizer.algorithms.AlgorithmStep;
import com.dsavisualizer.algorithms.BubbleSort;
import com.dsavisualizer.algorithms.StepRecorder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StepCursorTest {

    private List<AlgorithmStep> sampleSteps() {
        StepRecorder rec = new StepRecorder(true);
        new BubbleSort().sort(new int[] {3, 1, 2}, rec);
        return rec.getSteps();
    }

    @Test
    void newCursorHasNoSteps() {
        StepCursor cursor = new StepCursor();
        assertFalse(cursor.hasSteps());
        assertFalse(cursor.hasNext());
        assertFalse(cursor.hasPrevious());
        assertFalse(cursor.isAtEnd());
        assertThrows(IllegalStateException.class, cursor::next);
        assertThrows(IllegalStateException.class, cursor::previous);
    }

    @Test
    void walksForwardToTheEnd() {
        StepCursor cursor = new StepCursor();
        List<AlgorithmStep> steps = sampleSteps();
        cursor.load(steps);
        assertEquals(-1, cursor.getIndex());
        int count = 0;
        while (cursor.hasNext()) {
            cursor.next();
            count++;
        }
        assertEquals(steps.size(), count);
        assertTrue(cursor.isAtEnd());
        assertThrows(IllegalStateException.class, cursor::next);
    }

    @Test
    void previousReturnsToEarlierStepsAndFinallyTheInitialPicture() {
        StepCursor cursor = new StepCursor();
        List<AlgorithmStep> steps = sampleSteps();
        cursor.load(steps);
        AlgorithmStep first = cursor.next();
        AlgorithmStep second = cursor.next();
        assertTrue(second == steps.get(1));
        assertTrue(cursor.previous() == first);
        assertTrue(cursor.previous() == null);   // back to the initial picture
        assertEquals(-1, cursor.getIndex());
        assertFalse(cursor.hasPrevious());
    }

    @Test
    void resetAndReloadGoBackToTheStart() {
        StepCursor cursor = new StepCursor();
        cursor.load(sampleSteps());
        cursor.next();
        cursor.next();
        cursor.reset();
        assertEquals(-1, cursor.getIndex());
        cursor.next();
        cursor.load(List.of());
        assertFalse(cursor.hasSteps());
        assertEquals(-1, cursor.getIndex());
    }
}
