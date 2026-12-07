package com.example.lines.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.lines.game.Board;

/** Shows the colours of the balls that will appear after the next move. */
public class NextBallsView extends View {

    private static final int CELL_DP = 36;
    private static final int MAX_BALLS = 3;
    private static final float BALL_RADIUS_RATIO = 0.38f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int[] palette;
    private int[] colors = new int[0];

    public NextBallsView(Context context) {
        this(context, null);
    }

    public NextBallsView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        palette = BallPalette.load(context);
    }

    public void setColors(int[] colors) {
        this.colors = colors.clone();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int cell = Math.round(CELL_DP * getResources().getDisplayMetrics().density);
        setMeasuredDimension(
                resolveSize(cell * MAX_BALLS, widthSpec),
                resolveSize(cell, heightSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cell = getHeight();
        float radius = cell * BALL_RADIUS_RATIO;
        for (int i = 0; i < colors.length; i++) {
            int color = colors[i];
            if (color == Board.EMPTY || color > palette.length) {
                continue;
            }
            paint.setColor(palette[color - 1]);
            canvas.drawCircle(cell * (i + 0.5f), cell / 2f, radius, paint);
        }
    }
}
