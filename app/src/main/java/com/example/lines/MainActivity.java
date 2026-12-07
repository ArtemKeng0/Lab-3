package com.example.lines;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.lines.data.ScoreStorage;
import com.example.lines.game.Board;
import com.example.lines.game.GameEngine;
import com.example.lines.game.Position;
import com.example.lines.game.TurnResult;
import com.example.lines.ui.BoardView;
import com.example.lines.ui.NextBallsView;
import com.example.lines.util.AppLogger;

import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements BoardView.OnCellClickListener {

    private static final AppLogger LOG = AppLogger.getLogger(MainActivity.class);

    /** Language tags matching the order of the {@code language_names} string array. */
    private static final String[] LANGUAGE_TAGS = {"", "en", "uk", "de"};

    private GameViewModel viewModel;
    private GameEngine engine;
    private ScoreStorage scoreStorage;

    private BoardView boardView;
    private NextBallsView nextBallsView;
    private TextView scoreText;
    private TextView bestText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        LOG.d("onCreate, savedInstanceState=%s", savedInstanceState != null);

        viewModel = new ViewModelProvider(this).get(GameViewModel.class);
        engine = viewModel.getEngine();
        scoreStorage = new ScoreStorage(this);

        boardView = findViewById(R.id.board);
        nextBallsView = findViewById(R.id.next_balls);
        scoreText = findViewById(R.id.text_score);
        bestText = findViewById(R.id.text_best);

        boardView.setBoard(engine.getBoard());
        boardView.setSelectedCell(viewModel.getSelected());
        boardView.setOnCellClickListener(this);
        findViewById(R.id.button_new_game).setOnClickListener(v -> startNewGame());

        if (engine.hasPendingTurn()) {
            // The activity was recreated while a ball was moving: complete that turn.
            applyTurn(engine.finishTurn());
        } else {
            refreshUi();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_new_game) {
            startNewGame();
            return true;
        }
        if (id == R.id.action_language) {
            showLanguageDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCellClick(int row, int col) {
        if (boardView.isAnimating() || engine.isGameOver() || engine.hasPendingTurn()) {
            return;
        }
        Position tapped = new Position(row, col);
        Board board = engine.getBoard();

        if (!board.isEmpty(tapped)) {
            toggleSelection(tapped);
            return;
        }

        Position from = viewModel.getSelected();
        if (from == null) {
            return;
        }
        List<Position> path = engine.moveBall(from, tapped);
        if (path.isEmpty()) {
            LOG.i("Move %s -> %s is not possible", from, tapped);
            Toast.makeText(this, R.string.msg_no_path, Toast.LENGTH_SHORT).show();
            return;
        }

        viewModel.setSelected(null);
        boardView.setSelectedCell(null);
        int color = board.get(tapped);
        boardView.animateMove(path, color, () -> applyTurn(engine.finishTurn()));
    }

    private void toggleSelection(Position tapped) {
        Position newSelection = tapped.equals(viewModel.getSelected()) ? null : tapped;
        viewModel.setSelected(newSelection);
        boardView.setSelectedCell(newSelection);
        LOG.d("Selection: %s", newSelection);
    }

    private void applyTurn(TurnResult result) {
        refreshUi();
        int removed = result.getRemoved().size();
        if (removed > 0) {
            String message = getResources().getQuantityString(
                    R.plurals.msg_balls_removed, removed, removed, result.getScoreGained());
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
        if (result.isGameOver()) {
            showGameOverDialog();
        }
    }

    private void startNewGame() {
        scoreStorage.saveIfBest(engine.getScore());
        engine.newGame();
        viewModel.setSelected(null);
        boardView.setSelectedCell(null);
        refreshUi();
    }

    private void refreshUi() {
        scoreText.setText(getString(R.string.score_format, engine.getScore()));
        bestText.setText(getString(R.string.best_format,
                Math.max(scoreStorage.getBestScore(), engine.getScore())));
        nextBallsView.setColors(engine.getNextColors());
        boardView.invalidate();
    }

    private void showGameOverDialog() {
        int score = engine.getScore();
        boolean newBest = scoreStorage.saveIfBest(score);
        refreshUi();
        int messageRes = newBest ? R.string.game_over_new_best : R.string.game_over_message;
        new AlertDialog.Builder(this)
                .setTitle(R.string.game_over_title)
                .setMessage(getString(messageRes, score))
                .setPositiveButton(R.string.new_game, (dialog, which) -> startNewGame())
                .setNegativeButton(R.string.close, null)
                .show();
    }

    private void showLanguageDialog() {
        String[] names = getResources().getStringArray(R.array.language_names);
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_language)
                .setSingleChoiceItems(names, currentLanguageIndex(), (dialog, which) -> {
                    dialog.dismiss();
                    applyLanguage(which);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private int currentLanguageIndex() {
        LocaleListCompat locales = AppCompatDelegate.getApplicationLocales();
        if (locales.isEmpty() || locales.get(0) == null) {
            return 0;
        }
        String language = locales.get(0).getLanguage();
        for (int i = 1; i < LANGUAGE_TAGS.length; i++) {
            if (LANGUAGE_TAGS[i].equals(language.toLowerCase(Locale.ROOT))) {
                return i;
            }
        }
        return 0;
    }

    private void applyLanguage(int index) {
        LOG.i("Language changed to '%s'", LANGUAGE_TAGS[index]);
        LocaleListCompat locales = index == 0
                ? LocaleListCompat.getEmptyLocaleList()
                : LocaleListCompat.forLanguageTags(LANGUAGE_TAGS[index]);
        // The activity is recreated automatically; the game state survives in the ViewModel.
        AppCompatDelegate.setApplicationLocales(locales);
    }
}
