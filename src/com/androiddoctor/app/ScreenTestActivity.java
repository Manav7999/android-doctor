package com.androiddoctor.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

public class ScreenTestActivity extends Activity {

    private int colorIndex = 0;
    private final int[] colors = new int[] {
            Color.RED,
            Color.GREEN,
            Color.BLUE,
            Color.WHITE,
            Color.BLACK
    };
    private final String[] names = new String[] {
            "RED - Tap for next (check dead pixels)",
            "GREEN - Tap for next",
            "BLUE - Tap for next",
            "WHITE - Tap for next (check yellow spots)",
            "BLACK - Tap to exit"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(colors[0]);

        final TextView tv = new TextView(this);
        tv.setText(names[0]);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(14f);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(24, 24, 24, 24);
        tv.setShadowLayer(4f, 0f, 1f, Color.BLACK);
        root.addView(tv, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM));

        root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                colorIndex++;
                if (colorIndex >= colors.length) {
                    finish();
                    return;
                }
                root.setBackgroundColor(colors[colorIndex]);
                tv.setText(names[colorIndex]);
                tv.setTextColor(colors[colorIndex] == Color.WHITE ? Color.BLACK : Color.WHITE);
            }
        });

        setContentView(root);
    }
}
