package com.androiddoctor.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class ScoreRingView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint statusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private float animatedScore = 0f;
    private int targetScore = 0;
    private int arcColor = Color.parseColor("#3B82F6");
    private String statusText = "Good Health";
    private String subText = "Your device is running smoothly";
    private ValueAnimator animator;

    public ScoreRingView(Context context) {
        super(context);
        init(context);
    }

    public ScoreRingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        float d = context.getResources().getDisplayMetrics().density;
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(16f * d);
        trackPaint.setColor(Color.parseColor("#242424"));

        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(16f * d);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcPaint.setColor(arcColor);

        scorePaint.setColor(Color.parseColor("#FFFFFF"));
        scorePaint.setTextSize(50f * d);
        scorePaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        scorePaint.setTextAlign(Paint.Align.CENTER);

        statusPaint.setColor(arcColor);
        statusPaint.setTextSize(15f * d);
        statusPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        statusPaint.setTextAlign(Paint.Align.CENTER);

        subPaint.setColor(Color.parseColor("#9A9AA0"));
        subPaint.setTextSize(11f * d);
        subPaint.setTextAlign(Paint.Align.CENTER);
    }

    private boolean lightMode = false;

    public void setLightMode(boolean light) {
        this.lightMode = light;
        trackPaint.setColor(Color.parseColor(light ? "#E2E2E8" : "#242424"));
        scorePaint.setColor(Color.parseColor(light ? "#111111" : "#FFFFFF"));
        subPaint.setColor(Color.parseColor(light ? "#66666E" : "#9A9AA0"));
        invalidate();
    }

    public void setScore(int score, int color) {
        this.targetScore = Math.max(0, Math.min(100, score));
        this.arcColor = color;
        statusPaint.setColor(color);
        if (score >= 80) {
            statusText = "Good Health";
            subText = "Your device is running smoothly";
        } else if (score >= 55) {
            statusText = "Needs Attention";
            subText = "Review suggested fixes below";
        } else {
            statusText = "Action Needed";
            subText = "Optimize your phone now";
        }

        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(0f, targetScore);
        animator.setDuration(750);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                animatedScore = (Float) animation.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float d = getResources().getDisplayMetrics().density;
        float size = Math.min(w, h) - 24f * d;
        float left = (w - size) / 2f;
        float top = (h - size) / 2f;
        oval.set(left, top, left + size, top + size);

        // Background track ring
        canvas.drawOval(oval, trackPaint);

        // Liquid-matched gradient arc (frosted white-blue top -> royal blue -> deep navy)
        arcPaint.setShader(new LinearGradient(
                0, top, 0, top + size,
                new int[] {
                        Color.parseColor("#E8F1FF"),
                        Color.parseColor("#3B82F6"),
                        Color.parseColor("#1D4ED8"),
                        Color.parseColor(lightMode ? "#60A5FA" : "#0B1A3D")
                },
                new float[] { 0.0f, 0.22f, 0.58f, 1.0f },
                Shader.TileMode.CLAMP));
        float sweep = (animatedScore / 100f) * 360f;
        canvas.drawArc(oval, -90f, sweep, false, arcPaint);
        arcPaint.setShader(null);

        // Center Score + Status + 2-line Subtext cleanly inside the ring above the overlapping pill
        float cx = w / 2f;
        float cy = h / 2f;
        canvas.drawText(String.valueOf(Math.round(animatedScore)), cx, cy - 10f * d, scorePaint);
        canvas.drawText(statusText, cx, cy + 16f * d, statusPaint);
        if (targetScore >= 80) {
            canvas.drawText("Your device is running", cx, cy + 34f * d, subPaint);
            canvas.drawText("smoothly", cx, cy + 49f * d, subPaint);
        } else if (targetScore >= 55) {
            canvas.drawText("Review suggested", cx, cy + 34f * d, subPaint);
            canvas.drawText("fixes below", cx, cy + 49f * d, subPaint);
        } else {
            canvas.drawText("Optimize your", cx, cy + 34f * d, subPaint);
            canvas.drawText("phone now", cx, cy + 49f * d, subPaint);
        }
    }
}
