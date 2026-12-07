package com.example.lines.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Before;
import org.junit.Test;

public class PathFinderTest {

    private Board board;

    @Before
    public void setUp() {
        board = new Board();
    }

    @Test
    public void findsStraightPathOnEmptyBoard() {
        List<Position> path = PathFinder.findPath(board, new Position(0, 0), new Position(0, 3));
        assertEquals(4, path.size());
        assertEquals(new Position(0, 0), path.get(0));
        assertEquals(new Position(0, 3), path.get(3));
    }

    @Test
    public void goesAroundObstacle() {
        for (int r = 0; r < Board.SIZE - 1; r++) {
            board.set(r, 4, 1);
        }
        List<Position> path = PathFinder.findPath(board, new Position(0, 0), new Position(0, 8));
        assertTrue(path.size() > 9);
        assertEquals(new Position(0, 8), path.get(path.size() - 1));
    }

    @Test
    public void returnsEmptyPathWhenWallBlocksTheWay() {
        for (int r = 0; r < Board.SIZE; r++) {
            board.set(r, 4, 1);
        }
        assertTrue(PathFinder.findPath(board, new Position(0, 0), new Position(0, 8)).isEmpty());
    }

    @Test
    public void returnsEmptyPathForOccupiedTarget() {
        board.set(2, 2, 3);
        assertTrue(PathFinder.findPath(board, new Position(0, 0), new Position(2, 2)).isEmpty());
    }

    @Test
    public void returnsEmptyPathWhenStartEqualsTarget() {
        assertTrue(PathFinder.findPath(board, new Position(1, 1), new Position(1, 1)).isEmpty());
    }
}
