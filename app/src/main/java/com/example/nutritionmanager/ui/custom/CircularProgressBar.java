package com.example.nutritionmanager.ui.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class CircularProgressBar extends View {

    private Paint backgroundPaint;
    private Paint progressPaint;
    private Paint textPaint;
    private Paint labelPaint;

    private int progress = 0;       
    private float strokeWidth = 28f;
    private RectF ovalRect;

    private static final int COLOR_BACKGROUND = Color.parseColor("#2A2A3E");
    private static final int COLOR_PROGRESS   = Color.parseColor("#6C63FF");
    private static final int COLOR_OVER       = Color.parseColor("#FF4757");
    private static final int COLOR_TEXT       = Color.parseColor("#FFFFFF");
    private static final int COLOR_LABEL      = Color.parseColor("#A0A0B0");

    public CircularProgressBar(Context context) {
        super(context);
        init();
    }

    public CircularProgressBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CircularProgressBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setStyle(Paint.Style.STROKE);
        backgroundPaint.setColor(COLOR_BACKGROUND);
        backgroundPaint.setStrokeWidth(strokeWidth);

        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setColor(COLOR_PROGRESS);
        progressPaint.setStrokeWidth(strokeWidth);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(COLOR_TEXT);
        textPaint.setTextAlign(Paint.Align.CENTER);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(COLOR_LABEL);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        ovalRect = new RectF();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        float cx = width / 2f;
        float cy = height / 2f;
        float radius = Math.min(cx, cy) - strokeWidth;

        ovalRect.set(cx - radius, cy - radius, cx + radius, cy + radius);

        canvas.drawCircle(cx, cy, radius, backgroundPaint);

        float sweepAngle = (progress / 100f) * 360f;
        progressPaint.setColor(progress >= 100 ? COLOR_OVER : COLOR_PROGRESS);
        canvas.drawArc(ovalRect, -90f, sweepAngle, false, progressPaint);

        textPaint.setTextSize(radius * 0.40f);
        canvas.drawText(progress + "%", cx, cy + textPaint.getTextSize() / 3, textPaint);

        labelPaint.setTextSize(radius * 0.18f);
        canvas.drawText("CALO", cx, cy + textPaint.getTextSize() * 0.9f + labelPaint.getTextSize(), labelPaint);
    }

    private android.animation.ValueAnimator progressAnimator = null;

    public void setProgress(int targetProgress) {
        int finalProgress = Math.max(0, targetProgress);
        if (progressAnimator != null) {
            progressAnimator.cancel();
        }

        int startProgress = this.progress;
        progressAnimator = android.animation.ValueAnimator.ofInt(startProgress, finalProgress);
        progressAnimator.setDuration(850); 
        progressAnimator.setInterpolator(new android.view.animation.DecelerateInterpolator());
        progressAnimator.addUpdateListener(animation -> {
            this.progress = (int) animation.getAnimatedValue();
            invalidate();
        });
        progressAnimator.start();
    }

    public int getProgress() {
        return progress;
    }
}
