package com.example.lines.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.lines.util.AppLogger;

/** Persists the best score between application launches. */
public final class ScoreStorage {

    private static final AppLogger LOG = AppLogger.getLogger(ScoreStorage.class);

    private static final String PREFS_NAME = "lines_prefs";
    private static final String KEY_BEST_SCORE = "best_score";

    private final SharedPreferences prefs;

    public ScoreStorage(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public int getBestScore() {
        return prefs.getInt(KEY_BEST_SCORE, 0);
    }

    /** Stores {@code score} if it is higher than the current record. */
    public boolean saveIfBest(int score) {
        if (score <= getBestScore()) {
            return false;
        }
        prefs.edit().putInt(KEY_BEST_SCORE, score).apply();
        LOG.i("New best score saved: %d", score);
        return true;
    }
}
