package com.example.lines.game;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Finds all lines of at least {@link #MIN_LINE} balls of the same colour. */
public final class LineDetector {

    public static final int MIN_LINE = 5;

    /** Directions: horizontal, vertical, diagonal and anti-diagonal. */
    private static final int[][] DIRECTIONS = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

    private LineDetector() {
    }

    /** Returns every cell that belongs to at least one complete line. */
    public static Set<Position> findLines(Board board) {
        Set<Position> result = new LinkedHashSet<>();
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int color = board.get(r, c);
                if (color == Board.EMPTY) {
                    continue;
                }
                for (int[] direction : DIRECTIONS) {
                    collectRun(board, r, c, direction[0], direction[1], color, result);
                }
            }
        }
        return result;
    }

    private static void collectRun(Board board, int row, int col, int dRow, int dCol,
                                   int color, Set<Position> result) {
        // Process each run only once: start from its first cell.
        int prevRow = row - dRow;
        int prevCol = col - dCol;
        if (Board.inBounds(prevRow, prevCol) && board.get(prevRow, prevCol) == color) {
            return;
        }

        List<Position> run = new ArrayList<>();
        int r = row;
        int c = col;
        while (Board.inBounds(r, c) && board.get(r, c) == color) {
            run.add(new Position(r, c));
            r += dRow;
            c += dCol;
        }
        if (run.size() >= MIN_LINE) {
            result.addAll(run);
        }
    }
}
