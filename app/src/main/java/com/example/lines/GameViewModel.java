package com.example.lines;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.example.lines.game.GameEngine;
import com.example.lines.game.Position;

/**
 * Keeps the game state alive across configuration changes
 * (screen rotation, in-app language switch).
 */
public class GameViewModel extends ViewModel {

    private final GameEngine engine = new GameEngine();
    private Position selected;

    public GameEngine getEngine() {
        return engine;
    }

    @Nullable
    public Position getSelected() {
        return selected;
    }

    public void setSelected(@Nullable Position selected) {
        this.selected = selected;
    }
}
