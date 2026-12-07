package com.example.lines.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class LineDetectorTest {

    private Board board;

    @Before
    public void setUp() {
        board = new Board();
    }

    @Test
    public void detectsHorizontalLine() {
        for (int c = 0; c < 5; c++) {
            board.set(3, c, 2);
        }
        assertEquals(5, LineDetector.findLines(board).size());
    }

    @Test
    public void detectsLongerVerticalLine() {
        for (int r = 1; r < 7; r++) {
            board.set(r, 4, 5);
        }
        assertEquals(6, LineDetector.findLines(board).size());
    }

    @Test
    public void detectsDiagonalAndAntiDiagonalLines() {
        for (int i = 0; i < 5; i++) {
            board.set(i, i, 1);
            board.set(i, 8 - i, 2);
        }
        // The two diagonals cross at (4,4), which holds colour 2 after the second write.
        assertTrue(LineDetector.findLines(board).contains(new Position(0, 8)));
        assertTrue(LineDetector.findLines(board).contains(new Position(4, 4)));
    }

    @Test
    public void ignoresShortLines() {
        for (int c = 0; c < 4; c++) {
            board.set(0, c, 3);
        }
        assertTrue(LineDetector.findLines(board).isEmpty());
    }

    @Test
    public void ignoresLinesOfMixedColours() {
        for (int c = 0; c < 5; c++) {
            board.set(0, c, c % 2 == 0 ? 1 : 2);
        }
        assertTrue(LineDetector.findLines(board).isEmpty());
    }
}
