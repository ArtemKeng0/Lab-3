package com.example.lines.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.lines.R;
import com.example.lines.game.Board;
import com.example.lines.game.Position;
import com.example.lines.util.AppLogger;

import java.util.ArrayList;
import java.util.List;

/** Custom view that draws the game board and reports taps on cells. */
public class BoardView extends View {

    /** Receives taps on board cells. */
    public interface OnCellClickListener {
        void onCellClick(int row, int col);
    }

    private static final AppLogger LOG = AppLogger.getLogger(BoardView.class);

    private static final float BALL_RADIUS_RATIO = 0.38f;
    private static final long STEP_DURATION_MS = 60L;
    private static final long MAX_ANIMATION_MS = 600L;

    private final Paint backgroundPaint = new Paint();
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectedPaint = new Paint();
    private final Paint ballPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int[] palette;

    private Board board;
    private Position selected;
    private OnCellClickListener listener;
    private float cellSize;

    private ValueAnimator animator;
    private List<Position> animPath;
    private int animColor;
    private float animProgress;

    public BoardView(Context context) {
        this(context, null);
    }

    public BoardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        palette = BallPalette.load(context);

        backgroundPaint.setColor(ContextCompat.getColor(context, R.color.board_background));
        gridPaint.setColor(ContextCompat.getColor(context, R.color.board_grid));
        gridPaint.setStrokeWidth(1.5f * getResources().getDisplayMetrics().density);
        selectedPaint.setColor(ContextCompat.getColor(context, R.color.board_selected));
        shinePaint.setColor(0x66FFFFFF);
    }

    public void setBoard(Board board) {
        this.board = board;
        invalidate();
    }

    public void setSelectedCell(@Nullable Position selected) {
        this.selected = selected;
        invalidate();
    }

    public void setOnCellClickListener(OnCellClickListener listener) {
        this.listener = listener;
    }

    public boolean isAnimating() {
        return animator != null;
    }

    /**
     * Animates a ball along {@code path}. The ball at the last cell of the path is hidden
     * while the animation is running. {@code onEnd} is called when the animation finishes;
     * it is not called if the animation is cancelled because the view was detached.
     */
    public void animateMove(List<Position> path, int color, Runnable onEnd) {
        cancelAnimation();
        if (path.size() < 2) {
            onEnd.run();
            return;
        }
        animPath = new ArrayList<>(path);
        animColor = color;
        animProgress = 0f;

        int steps = path.size() - 1;
        animator = ValueAnimator.ofFloat(0f, (float) steps);
        animator.setDuration(Math.min(MAX_ANIMATION_MS, STEP_DURATION_MS * steps));
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            animProgress = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                animator = null;
                animPath = null;
                invalidate();
                onEnd.run();
            }
        });
        LOG.d("Animation started: %d steps", steps);
        animator.start();
    }

    private void cancelAnimation() {
        if (animator != null) {
            animator.removeAllListeners();
            animator.cancel();
            animator = null;
            animPath = null;
            invalidate();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAnimation();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int height = MeasureSpec.getSize(heightSpec);
        int size = MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED
                ? width : Math.min(width, height);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        cellSize = Math.min(w, h) / (float) Board.SIZE;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (board == null) {
            return;
        }
        float total = cellSize * Board.SIZE;
        canvas.drawRect(0, 0, total, total, backgroundPaint);

        if (selected != null) {
            canvas.drawRect(selected.col * cellSize, selected.row * cellSize,
                    (selected.col + 1) * cellSize, (selected.row + 1) * cellSize, selectedPaint);
        }

        for (int i = 0; i <= Board.SIZE; i++) {
            float offset = i * cellSize;
            canvas.drawLine(offset, 0, offset, total, gridPaint);
            canvas.drawLine(0, offset, total, offset, gridPaint);
        }

        Position hidden = animPath != null ? animPath.get(animPath.size() - 1) : null;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                int color = board.get(r, c);
                if (color == Board.EMPTY || (hidden != null && hidden.row == r && hidden.col == c)) {
                    continue;
                }
                drawBall(canvas, (c + 0.5f) * cellSize, (r + 0.5f) * cellSize, color);
            }
        }

        if (animPath != null) {
            int segments = animPath.size() - 1;
            int index = Math.min((int) animProgress, segments - 1);
            float fraction = animProgress - index;
            Position from = animPath.get(index);
            Position to = animPath.get(index + 1);
            float col = from.col + (to.col - from.col) * fraction;
            float row = from.row + (to.row - from.row) * fraction;
            drawBall(canvas, (col + 0.5f) * cellSize, (row + 0.5f) * cellSize, animColor);
        }
    }

    private void drawBall(Canvas canvas, float cx, float cy, int color) {
        if (color < 1 || color > palette.length) {
            LOG.w("Unknown ball colour: %d", color);
            return;
        }
        float radius = cellSize * BALL_RADIUS_RATIO;
        ballPaint.setColor(palette[color - 1]);
        canvas.drawCircle(cx, cy, radius, ballPaint);
        canvas.drawCircle(cx - radius * 0.3f, cy - radius * 0.3f, radius * 0.3f, shinePaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                return true;
            case MotionEvent.ACTION_UP:
                if (cellSize > 0 && listener != null) {
                    int col = (int) (event.getX() / cellSize);
                    int row = (int) (event.getY() / cellSize);
                    if (Board.inBounds(row, col)) {
                        listener.onCellClick(row, col);
                    }
                }
                performClick();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
