package com.androiddoctor.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class ScoreRingView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private float animatedScore = 0f;
    private int targetScore = 0;
    private int arcColor = Color.parseColor("#4CAF50");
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
        trackPaint.setStrokeWidth(6f * d);
        trackPaint.setColor(Color.parseColor("#3B3B3B"));

        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(6f * d);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcPaint.setColor(arcColor);

        textPaint.setColor(Color.parseColor("#F0F0F0"));
        textPaint.setTextSize(23f * d);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setScore(int score, int color) {
        this.targetScore = Math.max(0, Math.min(100, score));
        this.arcColor = color;
        arcPaint.setColor(color);
        textPaint.setColor(color);

        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(0f, targetScore);
        animator.setDuration(650);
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
        float d = getResources().getDisplayMetrics().density;
        float pad = 5f * d;
        oval.set(pad, pad, getWidth() - pad, getHeight() - pad);

        // Background track ring
        canvas.drawOval(oval, trackPaint);

        // Proportional colored progress arc starting at top (-90 deg)
        float sweep = (animatedScore / 100f) * 360f;
        canvas.drawArc(oval, -90f, sweep, false, arcPaint);

        // Centered numeric score
        String label = String.valueOf(Math.round(animatedScore));
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float textY = (getHeight() / 2f) - ((fm.ascent + fm.descent) / 2f);
        canvas.drawText(label, getWidth() / 2f, textY, textPaint);
    }
}
