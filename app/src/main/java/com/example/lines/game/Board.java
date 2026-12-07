package com.example.lines.game;

import java.util.ArrayList;
import java.util.List;

/**
 * Square game board. Each cell is either {@link #EMPTY} or holds a ball
 * whose colour is a number in the range {@code 1..GameEngine.COLORS}.
 */
public final class Board {

    public static final int SIZE = 9;
    public static final int EMPTY = 0;

    private final int[][] cells = new int[SIZE][SIZE];

    public static boolean inBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public int get(int row, int col) {
        return cells[row][col];
    }

    public int get(Position position) {
        return cells[position.row][position.col];
    }

    public void set(int row, int col, int color) {
        cells[row][col] = color;
    }

    public void set(Position position, int color) {
        cells[position.row][position.col] = color;
    }

    public boolean isEmpty(int row, int col) {
        return cells[row][col] == EMPTY;
    }

    public boolean isEmpty(Position position) {
        return isEmpty(position.row, position.col);
    }

    public List<Position> emptyCells() {
        List<Position> result = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (cells[r][c] == EMPTY) {
                    result.add(new Position(r, c));
                }
            }
        }
        return result;
    }

    public int countBalls() {
        int count = 0;
        for (int[] row : cells) {
            for (int cell : row) {
                if (cell != EMPTY) {
                    count++;
                }
            }
        }
        return count;
    }

    public boolean isFull() {
        return countBalls() == SIZE * SIZE;
    }

    public void clear() {
        for (int[] row : cells) {
            java.util.Arrays.fill(row, EMPTY);
        }
    }
}
