package com.androiddoctor.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

public class SkeletonView extends View {

    private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shimmerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float shift = -1f;
    private ValueAnimator animator;
    private int rowCount = 4;

    public SkeletonView(Context context) {
        super(context);
        init();
    }

    public SkeletonView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        cardPaint.setColor(Color.parseColor("#191919"));
        cardPaint.setStyle(Paint.Style.FILL);
        startShimmer();
    }

    public void setRowCount(int count) {
        this.rowCount = Math.max(1, count);
        invalidate();
    }

    private void startShimmer() {
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(-1f, 2f);
        animator.setDuration(1150);
        animator.setInterpolator(new LinearInterpolator());
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                shift = (Float) animation.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (animator == null) return;
        if (visibility == VISIBLE) {
            if (!animator.isRunning()) animator.start();
        } else {
            animator.cancel();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        if (w <= 0) return;
        float d = getResources().getDisplayMetrics().density;

        float gradStart = w * shift;
        float gradWidth = w * 0.55f;
        LinearGradient grad = new LinearGradient(
                gradStart, 0, gradStart + gradWidth, 0,
                new int[] {
                        Color.parseColor("#242424"),
                        Color.parseColor("#383838"),
                        Color.parseColor("#242424")
                },
                new float[] { 0f, 0.5f, 1f },
                Shader.TileMode.CLAMP);
        shimmerPaint.setShader(grad);

        float rowH = 74f * d;
        float gap = 10f * d;
        float rCard = 20f * d;
        float rPill = 6f * d;

        for (int i = 0; i < rowCount; i++) {
            float top = i * (rowH + gap);
            if (top > getHeight()) break;

            // Card container
            rect.set(0, top, w, top + rowH);
            canvas.drawRoundRect(rect, rCard, rCard, cardPaint);

            // Icon circle placeholder
            float icSize = 42f * d;
            float icLeft = 14f * d;
            float icTop = top + (rowH - icSize) / 2f;
            canvas.drawCircle(icLeft + icSize / 2f, icTop + icSize / 2f, icSize / 2f, shimmerPaint);

            // Title bar placeholder
            float tLeft = icLeft + icSize + 14f * d;
            float btnW = 68f * d;
            float tRight = w - btnW - 26f * d;
            rect.set(tLeft, top + 18f * d, Math.max(tLeft + 60f * d, tRight * 0.85f), top + 31f * d);
            canvas.drawRoundRect(rect, rPill, rPill, shimmerPaint);

            // Subtitle bar placeholder
            rect.set(tLeft, top + 39f * d, Math.max(tLeft + 40f * d, tRight * 0.58f), top + 49f * d);
            canvas.drawRoundRect(rect, rPill, rPill, shimmerPaint);

            // Action button pill placeholder
            rect.set(w - btnW - 14f * d, top + 20f * d, w - 14f * d, top + 54f * d);
            canvas.drawRoundRect(rect, 14f * d, 14f * d, shimmerPaint);
        }
    }
}
