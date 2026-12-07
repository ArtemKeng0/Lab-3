package com.example.lines.game;

import com.example.lines.util.AppLogger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Rules of the "Lines" game.
 *
 * <p>A turn consists of two phases so that the UI can animate the movement in between:
 * <ol>
 *   <li>{@link #moveBall(Position, Position)} moves a ball along the shortest free path;</li>
 *   <li>{@link #finishTurn()} removes completed lines and, if nothing was removed,
 *       adds new balls to the board.</li>
 * </ol>
 */
public final class GameEngine {

    /** Number of ball colours. Must match the size of the {@code ball_colors} resource array. */
    public static final int COLORS = 7;
    public static final int INITIAL_BALLS = 5;
    public static final int BALLS_PER_TURN = 3;

    private static final AppLogger LOG = AppLogger.getLogger(GameEngine.class);

    private final Board board = new Board();
    private final Random random;
    private final int[] nextColors = new int[BALLS_PER_TURN];

    private int score;
    private boolean gameOver;
    private Position pendingMove;

    public GameEngine() {
        this(new Random());
    }

    /** Constructor with an injectable random source, which makes the engine testable. */
    public GameEngine(Random random) {
        this.random = random;
        newGame();
    }

    /** Resets the board and the score and starts a new game. */
    public void newGame() {
        board.clear();
        score = 0;
        gameOver = false;
        pendingMove = null;
        for (int i = 0; i < INITIAL_BALLS; i++) {
            placeRandomBall(randomColor());
        }
        generateNextColors();
        LOG.i("New game started, %d balls on the board", board.countBalls());
    }

    /**
     * Moves the ball from {@code from} to {@code to}.
     *
     * @return the path of the ball, or an empty list if the move is not allowed
     */
    public List<Position> moveBall(Position from, Position to) {
        if (gameOver || pendingMove != null) {
            LOG.w("Move rejected: gameOver=%b, pendingTurn=%b", gameOver, pendingMove != null);
            return Collections.emptyList();
        }
        if (board.isEmpty(from)) {
            LOG.w("Move rejected: no ball at %s", from);
            return Collections.emptyList();
        }
        List<Position> path = PathFinder.findPath(board, from, to);
        if (path.isEmpty()) {
            LOG.d("No path from %s to %s", from, to);
            return path;
        }
        int color = board.get(from);
        board.set(from, Board.EMPTY);
        board.set(to, color);
        pendingMove = to;
        LOG.d("Ball (color %d) moved %s -> %s in %d steps", color, from, to, path.size() - 1);
        return path;
    }

    /** {@code true} if a ball has been moved but {@link #finishTurn()} was not called yet. */
    public boolean hasPendingTurn() {
        return pendingMove != null;
    }

    /** Completes the turn started by {@link #moveBall(Position, Position)}. */
    public TurnResult finishTurn() {
        if (pendingMove == null) {
            throw new IllegalStateException("There is no move to finish");
        }
        pendingMove = null;

        List<Position> removed = new ArrayList<>();
        List<Position> spawned = new ArrayList<>();

        int gained = removeLines(removed);
        if (removed.isEmpty()) {
            spawnBalls(spawned);
            gained += removeLines(removed);
            generateNextColors();
            if (board.isFull()) {
                gameOver = true;
                LOG.i("Game over, final score: %d", score);
            }
        }
        LOG.d("Turn finished: removed=%d, spawned=%d, +%d points",
                removed.size(), spawned.size(), gained);
        return new TurnResult(removed, spawned, gained, gameOver);
    }

    /** Points awarded for removing {@code balls} balls at once. */
    public static int pointsFor(int balls) {
        return balls * (balls - 3);
    }

    public Board getBoard() {
        return board;
    }

    public int getScore() {
        return score;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    /** Colours of the balls that will appear after the next move. */
    public int[] getNextColors() {
        return nextColors.clone();
    }

    private int removeLines(List<Position> removedOut) {
        Set<Position> lines = LineDetector.findLines(board);
        if (lines.isEmpty()) {
            return 0;
        }
        for (Position position : lines) {
            board.set(position, Board.EMPTY);
            removedOut.add(position);
        }
        int points = pointsFor(lines.size());
        score += points;
        LOG.i("Line removed: %d balls, +%d points", lines.size(), points);
        return points;
    }

    private void spawnBalls(List<Position> spawnedOut) {
        for (int color : nextColors) {
            Position position = placeRandomBall(color);
            if (position != null) {
                spawnedOut.add(position);
            }
        }
    }

    private Position placeRandomBall(int color) {
        List<Position> empty = board.emptyCells();
        if (empty.isEmpty()) {
            return null;
        }
        Position position = empty.get(random.nextInt(empty.size()));
        board.set(position, color);
        return position;
    }

    private void generateNextColors() {
        for (int i = 0; i < nextColors.length; i++) {
            nextColors[i] = randomColor();
        }
    }

    private int randomColor() {
        return random.nextInt(COLORS) + 1;
    }
}
