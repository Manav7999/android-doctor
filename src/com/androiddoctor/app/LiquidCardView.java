package com.androiddoctor.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

public class LiquidCardView extends FrameLayout {

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wavePaintBack = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint crestPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bubblePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final Path wavePath = new Path();
    private final Path crestPath = new Path();
    private final RectF rect = new RectF();

    private float fillPercent = 0.5f; // 0.0 -> 1.0
    private float phase = 0f;
    private ValueAnimator animator;

    public LiquidCardView(Context context) {
        super(context);
        init();
    }

    public LiquidCardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setWillNotDraw(false);
        bgPaint.setColor(Color.parseColor("#141414"));
        bgPaint.setStyle(Paint.Style.FILL);

        borderPaint.setColor(Color.parseColor("#262626"));
        borderPaint.setStyle(Paint.Style.STROKE);

        wavePaintBack.setColor(Color.parseColor("#132852"));
        wavePaintBack.setStyle(Paint.Style.FILL);

        wavePaint.setStyle(Paint.Style.FILL);

        crestPaint.setStyle(Paint.Style.STROKE);
        crestPaint.setStrokeCap(Paint.Cap.ROUND);
        crestPaint.setColor(Color.argb(140, 255, 255, 255));

        bubblePaint.setStyle(Paint.Style.FILL);
        bubblePaint.setColor(Color.argb(65, 255, 255, 255));

        animator = ValueAnimator.ofFloat(0f, (float) (2.0 * Math.PI));
        animator.setDuration(2600);
        animator.setInterpolator(new LinearInterpolator());
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator animation) {
                phase = (Float) animation.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
    }

    private boolean lightMode = false;

    public void setLightMode(boolean light) {
        this.lightMode = light;
        bgPaint.setColor(Color.parseColor(light ? "#FFFFFF" : "#141414"));
        borderPaint.setColor(Color.parseColor(light ? "#E2E2E8" : "#262626"));
        wavePaintBack.setColor(Color.parseColor(light ? "#BFDBFE" : "#132852"));
        invalidate();
    }

    public void setFillPercent(float pct0to100) {
        float clamped = Math.max(0.08f, Math.min(0.95f, pct0to100 / 100f));
        this.fillPercent = clamped;
        invalidate();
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
        float h = getHeight();
        if (w <= 0 || h <= 0) return;
        float d = getResources().getDisplayMetrics().density;
        float r = 20f * d;

        rect.set(0, 0, w, h);
        clipPath.reset();
        clipPath.addRoundRect(rect, r, r, Path.Direction.CW);

        // Dark card base
        canvas.drawRoundRect(rect, r, r, bgPaint);

        // Clipped animated liquid waves
        canvas.save();
        canvas.clipPath(clipPath);

        float waterY = h * (1f - fillPercent);
        float amp = 5f * d;

        // Back wave (slower, deeper ember)
        drawWave(canvas, w, h, waterY + 2f * d, amp, phase + 1.8f, wavePaintBack);

        // Front wave (deep dark blue gradient fading into dark/light card)
        LinearGradient grad = new LinearGradient(
                0, waterY, 0, h,
                Color.parseColor("#1D4ED8"),
                Color.parseColor(lightMode ? "#60A5FA" : "#0B1A3D"),
                Shader.TileMode.CLAMP);
        wavePaint.setShader(grad);
        drawWave(canvas, w, h, waterY, amp, phase, wavePaint);
        wavePaint.setShader(null);

        // White glossy foam crest along the top edge of the front wave
        crestPaint.setStrokeWidth(1.8f * d);
        crestPath.reset();
        float step = 8f;
        boolean first = true;
        for (float x = 0; x <= w + step; x += step) {
            float y = waterY + (float) Math.sin((x / w) * 2.2 * Math.PI + phase) * amp;
            if (first) { crestPath.moveTo(x, y); first = false; }
            else crestPath.lineTo(x, y);
        }
        canvas.drawPath(crestPath, crestPaint);

        // Subtle rising white micro-bubbles inside the fluid for depth & texture
        float fluidH = Math.max(1f, h - waterY);
        float pNorm = (float) (phase / (2.0 * Math.PI));
        float[] bxFracs = new float[] { 0.16f, 0.34f, 0.56f, 0.74f, 0.87f };
        float[] brDp    = new float[] { 2.6f,  1.8f,  3.1f,  2.1f,  1.6f };
        float[] bOff    = new float[] { 0.0f,  0.35f, 0.62f, 0.18f, 0.80f };
        for (int i = 0; i < bxFracs.length; i++) {
            float prog = (pNorm + bOff[i]) % 1f;
            float by = h - prog * fluidH * 0.92f;
            float bx = w * bxFracs[i] + (float) Math.sin(phase + i * 1.4) * (3.5f * d);
            int alpha = (int) (Math.sin(prog * Math.PI) * 85);
            bubblePaint.setAlpha(alpha);
            canvas.drawCircle(bx, by, brDp[i] * d, bubblePaint);
        }

        canvas.restore();

        // Crisp subtle rim border
        borderPaint.setStrokeWidth(1f * d);
        rect.set(0.5f * d, 0.5f * d, w - 0.5f * d, h - 0.5f * d);
        canvas.drawRoundRect(rect, r, r, borderPaint);

        super.onDraw(canvas);
    }

    private void drawWave(Canvas canvas, float w, float h, float baseY, float amp, float ph, Paint paint) {
        wavePath.reset();
        wavePath.moveTo(0, h);
        float step = 8f;
        for (float x = 0; x <= w + step; x += step) {
            float y = baseY + (float) Math.sin((x / w) * 2.2 * Math.PI + ph) * amp;
            wavePath.lineTo(x, y);
        }
        wavePath.lineTo(w, h);
        wavePath.close();
        canvas.drawPath(wavePath, paint);
    }
}
