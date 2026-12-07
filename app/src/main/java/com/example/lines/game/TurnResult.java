package com.example.lines.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable summary of everything that happened at the end of a turn. */
public final class TurnResult {

    private final List<Position> removed;
    private final List<Position> spawned;
    private final int scoreGained;
    private final boolean gameOver;

    public TurnResult(List<Position> removed, List<Position> spawned,
                      int scoreGained, boolean gameOver) {
        this.removed = Collections.unmodifiableList(new ArrayList<>(removed));
        this.spawned = Collections.unmodifiableList(new ArrayList<>(spawned));
        this.scoreGained = scoreGained;
        this.gameOver = gameOver;
    }

    /** Cells whose balls were removed because they formed a line. */
    public List<Position> getRemoved() {
        return removed;
    }

    /** Cells where new balls appeared at the end of the turn. */
    public List<Position> getSpawned() {
        return spawned;
    }

    public int getScoreGained() {
        return scoreGained;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
