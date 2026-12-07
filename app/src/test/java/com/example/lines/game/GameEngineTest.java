package com.example.lines.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.Before;
import org.junit.Test;

public class GameEngineTest {

    private GameEngine engine;
    private Board board;

    @Before
    public void setUp() {
        engine = new GameEngine(new Random(42));
        board = engine.getBoard();
    }

    @Test
    public void newGameStartsWithInitialBalls() {
        assertEquals(GameEngine.INITIAL_BALLS, board.countBalls());
        assertEquals(0, engine.getScore());
        assertFalse(engine.isGameOver());
        assertEquals(GameEngine.BALLS_PER_TURN, engine.getNextColors().length);
    }

    @Test
    public void moveWithoutLineSpawnsNewBalls() {
        board.clear();
        board.set(0, 0, 1);

        List<Position> path = engine.moveBall(new Position(0, 0), new Position(0, 1));
        assertEquals(2, path.size());

        TurnResult result = engine.finishTurn();
        assertTrue(result.getRemoved().isEmpty());
        assertEquals(GameEngine.BALLS_PER_TURN, result.getSpawned().size());
        assertEquals(1 + GameEngine.BALLS_PER_TURN, board.countBalls());
    }

    @Test
    public void completingLineRemovesBallsScoresAndSkipsSpawn() {
        board.clear();
        for (int c = 0; c < 4; c++) {
            board.set(0, c, 1);
        }
        board.set(5, 5, 1);

        assertFalse(engine.moveBall(new Position(5, 5), new Position(0, 4)).isEmpty());
        TurnResult result = engine.finishTurn();

        assertEquals(5, result.getRemoved().size());
        assertTrue(result.getSpawned().isEmpty());
        assertEquals(GameEngine.pointsFor(5), engine.getScore());
        assertEquals(0, board.countBalls());
    }

    @Test
    public void invalidMoveIsRejected() {
        board.clear();
        board.set(0, 0, 1);
        assertTrue(engine.moveBall(new Position(4, 4), new Position(5, 5)).isEmpty());
        assertFalse(engine.hasPendingTurn());
    }

    @Test(expected = IllegalStateException.class)
    public void finishingTurnWithoutMoveFails() {
        engine.finishTurn();
    }

    @Test
    public void gameEndsWhenBoardIsFull() {
        // A pattern in which no two neighbouring cells (in any direction) share a colour.
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                board.set(r, c, (r * 3 + c) % GameEngine.COLORS + 1);
            }
        }
        board.set(8, 8, Board.EMPTY);

        assertFalse(engine.moveBall(new Position(8, 7), new Position(8, 8)).isEmpty());
        TurnResult result = engine.finishTurn();

        assertTrue(result.isGameOver());
        assertTrue(engine.isGameOver());
        assertTrue(board.isFull());
        assertTrue(engine.moveBall(new Position(0, 0), new Position(0, 1)).isEmpty());
    }
}
