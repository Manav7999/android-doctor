package com.androiddoctor.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

public class TouchTestActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        final TextView info = new TextView(this);
        info.setText("Drag across all tiles. Pointers: 0");
        info.setTextColor(Color.WHITE);
        info.setTextSize(13f);
        info.setPadding(24, 28, 120, 16);
        info.setBackgroundColor(Color.parseColor("#AA0D1117"));

        final TouchGridView grid = new TouchGridView(this, info);
        root.addView(grid);
        root.addView(info, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT));

        Button btnClose = new Button(this);
        btnClose.setText("Exit");
        btnClose.setAllCaps(false);
        btnClose.setTextColor(Color.WHITE);
        btnClose.setBackgroundColor(Color.parseColor("#C62828"));
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = android.view.Gravity.TOP | android.view.Gravity.RIGHT;
        lp.setMargins(0, 14, 14, 0);
        root.addView(btnClose, lp);

        setContentView(root);
    }

    private static class TouchGridView extends View {
        private static final int COLS = 5;
        private static final int ROWS = 9;
        private final boolean[][] touched = new boolean[ROWS][COLS];
        private final Paint paintLine = new Paint();
        private final Paint paintHit = new Paint();
        private final Paint paintDot = new Paint();
        private final TextView info;
        private float lastX = -1, lastY = -1;
        private int hitCount = 0;

        TouchGridView(Context ctx, TextView info) {
            super(ctx);
            this.info = info;
            paintLine.setColor(Color.parseColor("#2A3542"));
            paintLine.setStrokeWidth(2f);
            paintLine.setStyle(Paint.Style.STROKE);
            paintHit.setColor(Color.parseColor("#00897B"));
            paintHit.setStyle(Paint.Style.FILL);
            paintDot.setColor(Color.parseColor("#00E676"));
            paintDot.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.drawColor(Color.parseColor("#0D1117"));
            int w = getWidth();
            int h = getHeight();
            float cw = w / (float) COLS;
            float ch = h / (float) ROWS;

            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    float left = c * cw;
                    float top = r * ch;
                    if (touched[r][c]) {
                        canvas.drawRect(left, top, left + cw, top + ch, paintHit);
                    }
                    canvas.drawRect(left, top, left + cw, top + ch, paintLine);
                }
            }
            if (lastX >= 0 && lastY >= 0) {
                canvas.drawCircle(lastX, lastY, 22f, paintDot);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            int pointers = event.getPointerCount();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_POINTER_DOWN) {
                for (int i = 0; i < pointers; i++) {
                    float x = event.getX(i);
                    float y = event.getY(i);
                    lastX = x;
                    lastY = y;
                    int c = Math.min(COLS - 1, Math.max(0, (int) (x / (getWidth() / (float) COLS))));
                    int r = Math.min(ROWS - 1, Math.max(0, (int) (y / (getHeight() / (float) ROWS))));
                    if (!touched[r][c]) {
                        touched[r][c] = true;
                        hitCount++;
                    }
                }
                int total = COLS * ROWS;
                String status = "Tiles: " + hitCount + "/" + total + " | Pointers: " + pointers;
                if (pointers > 1) status += " (multi)";
                if (hitCount >= total) status = "ALL TILES OK! Touch healthy.";
                info.setText(status);
                invalidate();
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                lastX = -1;
                lastY = -1;
                info.setText("Tiles: " + hitCount + "/" + (COLS * ROWS) + " | Pointers: 0");
                invalidate();
                return true;
            }
            return super.onTouchEvent(event);
        }
    }
}
