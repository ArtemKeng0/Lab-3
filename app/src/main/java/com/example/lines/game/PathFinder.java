package com.example.lines.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/** Breadth-first search for the shortest path between two cells through empty cells. */
public final class PathFinder {

    private static final int[] DELTA_ROW = {-1, 1, 0, 0};
    private static final int[] DELTA_COL = {0, 0, -1, 1};

    private PathFinder() {
    }

    /**
     * Finds the shortest 4-directional path from {@code from} to {@code to}.
     *
     * @return the path including both end points, or an empty list if the target
     *         is occupied, equals the start, or cannot be reached
     */
    public static List<Position> findPath(Board board, Position from, Position to) {
        if (from.equals(to) || !board.isEmpty(to)) {
            return Collections.emptyList();
        }

        Position[][] parent = new Position[Board.SIZE][Board.SIZE];
        boolean[][] visited = new boolean[Board.SIZE][Board.SIZE];
        Deque<Position> queue = new ArrayDeque<>();

        visited[from.row][from.col] = true;
        queue.add(from);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.equals(to)) {
                return buildPath(parent, from, to);
            }
            for (int d = 0; d < DELTA_ROW.length; d++) {
                int nextRow = current.row + DELTA_ROW[d];
                int nextCol = current.col + DELTA_COL[d];
                if (Board.inBounds(nextRow, nextCol)
                        && !visited[nextRow][nextCol]
                        && board.isEmpty(nextRow, nextCol)) {
                    visited[nextRow][nextCol] = true;
                    parent[nextRow][nextCol] = current;
                    queue.add(new Position(nextRow, nextCol));
                }
            }
        }
        return Collections.emptyList();
    }

    private static List<Position> buildPath(Position[][] parent, Position from, Position to) {
        List<Position> path = new ArrayList<>();
        Position step = to;
        while (step != null && !step.equals(from)) {
            path.add(step);
            step = parent[step.row][step.col];
        }
        path.add(from);
        Collections.reverse(path);
        return path;
    }
}
