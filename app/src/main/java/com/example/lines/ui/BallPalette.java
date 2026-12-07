package com.example.lines.ui;

import android.content.Context;
import android.content.res.TypedArray;

import com.example.lines.R;

/** Loads ball colours from resources. Colour {@code n} (1-based) is at index {@code n - 1}. */
final class BallPalette {

    private BallPalette() {
    }

    static int[] load(Context context) {
        TypedArray array = context.getResources().obtainTypedArray(R.array.ball_colors);
        try {
            int[] colors = new int[array.length()];
            for (int i = 0; i < colors.length; i++) {
                colors[i] = array.getColor(i, 0);
            }
            return colors;
        } finally {
            array.recycle();
        }
    }
}
