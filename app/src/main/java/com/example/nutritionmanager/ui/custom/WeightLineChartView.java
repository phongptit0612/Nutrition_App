package com.example.nutritionmanager.ui.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class WeightLineChartView extends View {

    private Paint linePaint;
    private Paint dotPaint;
    private Paint dotBorderPaint;
    private Paint labelPaint;
    private Paint valuePaint;
    private Paint axisPaint;

    private List<Float> values = new ArrayList<>();
    private List<String> labels = new ArrayList<>();

    private static final int COLOR_LINE      = Color.parseColor("#45B7D1"); 
    private static final int COLOR_DOT       = Color.parseColor("#FFFFFF"); 
    private static final int COLOR_LABEL     = Color.parseColor("#A0A0B0");
    private static final int COLOR_VALUE     = Color.parseColor("#FFFFFF");
    private static final int COLOR_AXIS      = Color.parseColor("#3A3A5C");

    private float paddingLeft   = 40f;
    private float paddingRight  = 40f;
    private float paddingTop    = 50f;
    private float paddingBottom = 65f;

    public WeightLineChartView(Context context) {
        super(context);
        init();
    }

    public WeightLineChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(COLOR_LINE);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(5f);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setColor(COLOR_DOT);
        dotPaint.setStyle(Paint.Style.FILL);

        dotBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotBorderPaint.setColor(COLOR_LINE);
        dotBorderPaint.setStyle(Paint.Style.STROKE);
        dotBorderPaint.setStrokeWidth(4f);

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

        float maxVal = Float.MIN_VALUE;
        float minVal = Float.MAX_VALUE;
        for (Float v : values) {
            if (v > maxVal) maxVal = v;
            if (v < minVal) minVal = v;
        }

        if (maxVal == Float.MIN_VALUE) {
            maxVal = 80f;
            minVal = 50f;
        } else {
            float diff = maxVal - minVal;
            if (diff < 2f) {
                
                maxVal += 2f;
                minVal = Math.max(0f, minVal - 2f);
            } else {
                maxVal += diff * 0.25f;
                minVal = Math.max(0f, minVal - diff * 0.25f);
            }
        }

        canvas.drawLine(paddingLeft, height - paddingBottom,
                width - paddingRight, height - paddingBottom, axisPaint);

        int n = values.size();
        float stepX = n > 1 ? chartWidth / (n - 1) : chartWidth;

        float[] pointsX = new float[n];
        float[] pointsY = new float[n];

        for (int i = 0; i < n; i++) {
            pointsX[i] = paddingLeft + i * stepX;
            float val = values.get(i);
            pointsY[i] = paddingTop + chartHeight * (1 - (val - minVal) / (maxVal - minVal));
        }

        if (n > 1) {
            Path path = new Path();
            path.moveTo(pointsX[0], pointsY[0]);
            for (int i = 1; i < n; i++) {
                path.lineTo(pointsX[i], pointsY[i]);
            }
            canvas.drawPath(path, linePaint);
        }

        for (int i = 0; i < n; i++) {
            float cx = pointsX[i];
            float cy = pointsY[i];
            float val = values.get(i);

            canvas.drawCircle(cx, cy, 8f, dotPaint);
            canvas.drawCircle(cx, cy, 8f, dotBorderPaint);

            String valStr = String.format(java.util.Locale.US, "%.1f", val);
            canvas.drawText(valStr, cx, cy - 16f, valuePaint);

            String label = (i < labels.size()) ? labels.get(i) : "";
            canvas.drawText(label, cx, height - paddingBottom + 36f, labelPaint);
        }
    }

    public void setData(List<Float> values, List<String> labels) {
        this.values = new ArrayList<>(values);
        this.labels = new ArrayList<>(labels);
        invalidate();
    }
}
