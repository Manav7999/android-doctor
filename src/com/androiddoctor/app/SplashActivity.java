package com.androiddoctor.app;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

public class SplashActivity extends Activity {

    private ValueAnimator animator;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean launched = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        boolean isLight = getSharedPreferences("ad_prefs", MODE_PRIVATE).getBoolean("light_theme", false);
        int bgCol = Color.parseColor(isLight ? "#F4F4F6" : "#0D0D0D");
        int textCol = Color.parseColor(isLight ? "#111111" : "#EAEAEA");

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(bgCol);

        final HeartbeatView pulseView = new HeartbeatView(this, bgCol);
        float d = getResources().getDisplayMetrics().density;
        LinearLayout.LayoutParams pvParams = new LinearLayout.LayoutParams((int) (180 * d), (int) (88 * d));
        root.addView(pulseView, pvParams);

        TextView label = new TextView(this);
        label.setText("Android Doctor");
        label.setTextColor(textCol);
        label.setTextSize(17f);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, (int) (14 * d), 0, 0);
        root.addView(label);

        setContentView(root);

        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(1900);
        animator.setInterpolator(new LinearInterpolator());
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                pulseView.setProgress((Float) animation.getAnimatedValue());
            }
        });
        animator.start();

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                openMain();
            }
        }, 1450);
    }

    private void openMain() {
        if (launched) return;
        launched = true;
        startActivity(new Intent(SplashActivity.this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (animator != null) animator.cancel();
        super.onDestroy();
    }

    private static class HeartbeatView extends View {
        // Exact polyline points from the web heartbeat ECG loader (viewBox 0 0 150 73)
        private static final float[] PTS_X = new float[] {
                0f, 38.514f, 44.595f, 50.676f, 57.771f, 62.838f, 71.959f, 80.067f,
                84.122f, 97.297f, 103.379f, 110.473f, 150f
        };
        private static final float[] PTS_Y = new float[] {
                45.486f, 45.486f, 33.324f, 45.486f, 45.486f, 55.622f, 9f, 63.729f,
                45.486f, 45.486f, 40.419f, 45.486f, 45.486f
        };

        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint maskPaint = new Paint();
        private final Path path = new Path();
        private float progress = 0f;

        private final int bgColor;

        HeartbeatView(Context ctx, int bgColor) {
            super(ctx);
            this.bgColor = bgColor;
            float d = ctx.getResources().getDisplayMetrics().density;
            linePaint.setColor(Color.parseColor("#3B82F6"));
            linePaint.setStyle(Paint.Style.STROKE);
            linePaint.setStrokeWidth(3.2f * d);
            linePaint.setStrokeJoin(Paint.Join.ROUND);
            linePaint.setStrokeCap(Paint.Cap.ROUND);
            maskPaint.setColor(bgColor);
            maskPaint.setStyle(Paint.Style.FILL);
        }

        void setProgress(float p) {
            this.progress = p;
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            path.reset();
            float sx = w / 150f;
            float sy = h / 73f;
            path.moveTo(PTS_X[0] * sx, PTS_Y[0] * sy);
            for (int i = 1; i < PTS_X.length; i++) {
                path.lineTo(PTS_X[i] * sx, PTS_Y[i] * sy);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            canvas.drawColor(bgColor);
            canvas.drawPath(path, linePaint);

            float w = getWidth();
            float h = getHeight();

            // Fade-in mask (reveals left -> right during first 50%)
            float inFrac = Math.min(1f, progress / 0.5f);
            float inLeft = w * inFrac;
            if (inLeft < w) {
                canvas.drawRect(inLeft, 0f, w, h, maskPaint);
            }

            // Fade-out mask (hides left -> right from 30% -> 100%)
            if (progress > 0.30f) {
                float outFrac = (progress - 0.30f) / 0.70f;
                float outRight = w * outFrac;
                canvas.drawRect(0f, 0f, outRight, h, maskPaint);
            }
        }
    }
}
