package com.example.nutritionmanager.ui.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Custom View: Bar Chart for 7-day calorie history.
 * Pure Java/Canvas implementation.
 */
public class BarChartView extends View {

    private Paint barPaint;
    private Paint goalLinePaint;
    private Paint labelPaint;
    private Paint valuePaint;
    private Paint axisPaint;

    private List<Float> values = new ArrayList<>();
    private List<String> labels = new ArrayList<>();
    private float goalLine = 0f;

    private static final int COLOR_BAR      = Color.parseColor("#6C63FF");
    private static final int COLOR_BAR_OVER = Color.parseColor("#FF4757");
    private static final int COLOR_GOAL     = Color.parseColor("#FFC107");
    private static final int COLOR_LABEL    = Color.parseColor("#A0A0B0");
    private static final int COLOR_VALUE    = Color.parseColor("#FFFFFF");
    private static final int COLOR_AXIS     = Color.parseColor("#3A3A5C");

    private float paddingLeft   = 20f;
    private float paddingRight  = 20f;
    private float paddingTop    = 40f;
    private float paddingBottom = 60f;

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setStyle(Paint.Style.FILL);

        goalLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        goalLinePaint.setColor(COLOR_GOAL);
        goalLinePaint.setStyle(Paint.Style.STROKE);
        goalLinePaint.setStrokeWidth(3f);
        goalLinePaint.setPathEffect(new android.graphics.DashPathEffect(new float[]{10f, 8f}, 0f));

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(COLOR_LABEL);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(28f);

        valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        valuePaint.setColor(COLOR_VALUE);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setTextSize(24f);

        axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        axisPaint.setColor(COLOR_AXIS);
        axisPaint.setStyle(Paint.Style.STROKE);
        axisPaint.setStrokeWidth(2f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values.isEmpty()) return;

        float width = getWidth();
        float height = getHeight();
        float chartWidth = width - paddingLeft - paddingRight;
        float chartHeight = height - paddingTop - paddingBottom;

        // Find max value for scaling
        float maxVal = goalLine;
        for (Float v : values) {
            if (v > maxVal) maxVal = v;
        }
        if (maxVal == 0) maxVal = 2000f;

        // Draw axis
        canvas.drawLine(paddingLeft, height - paddingBottom,
                width - paddingRight, height - paddingBottom, axisPaint);

        // Draw goal line
        if (goalLine > 0) {
            float goalY = paddingTop + chartHeight * (1 - goalLine / maxVal);
            canvas.drawLine(paddingLeft, goalY, width - paddingRight, goalY, goalLinePaint);
        }

        // Draw bars
        int n = values.size();
        float barWidth = chartWidth / (n * 2f);
        float gap = barWidth;

        for (int i = 0; i < n; i++) {
            float val = values.get(i);
            float barHeight = (val / maxVal) * chartHeight;
            float left = paddingLeft + gap / 2f + i * (barWidth + gap);
            float top = paddingTop + chartHeight - barHeight;
            float right = left + barWidth;
            float bottom = paddingTop + chartHeight;

            // Color based on goal
            barPaint.setColor(val >= goalLine && goalLine > 0 ? COLOR_BAR_OVER : COLOR_BAR);

            RectF barRect = new RectF(left, top, right, bottom);
            canvas.drawRoundRect(barRect, 8f, 8f, barPaint);

            // Draw value above bar
            if (val > 0) {
                String valStr = String.format("%.0f", val);
                canvas.drawText(valStr, left + barWidth / 2f, top - 8f, valuePaint);
            }

            // Draw label below bar
            String label = (i < labels.size()) ? labels.get(i) : "";
            canvas.drawText(label, left + barWidth / 2f, height - paddingBottom + 36f, labelPaint);
        }
    }

    public void setData(List<Float> values, List<String> labels, float goalLine) {
        this.values = new ArrayList<>(values);
        this.labels = new ArrayList<>(labels);
        this.goalLine = goalLine;
        invalidate();
    }
}
