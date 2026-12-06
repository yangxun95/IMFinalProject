package com.sportmap.app.stats;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.sportmap.app.R;
import com.sportmap.app.common.ui.Ui;

/**
 * 單一折線圖（統計儀表板「進步趨勢」的配速）。2dp 線、資料點可點選，選中的點放大。
 * 數值越小畫越低（配速越低越快）。
 *
 * Single-series line chart (pace on the stats dashboard). 2dp line; points are tappable and the
 * selected one is enlarged. Smaller values are drawn lower (a lower pace is faster).
 */
public class LineChartView extends View {

    /** 選到某個點 / A point was selected */
    public interface OnPointSelectedListener {
        void onPointSelected(int index);
    }

    private String[] labels = new String[0];
    private double[] values = new double[0];
    private double minValue;
    private double maxValue;
    private String minLabel = "";
    private String maxLabel = "";
    private int selected = -1;
    private int lineColor;
    private OnPointSelectedListener listener;

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float padLeft;
    private final float padRight;
    private final float padTop;
    private final float labelHeight;

    public LineChartView(Context context) {
        this(context, null);
    }

    public LineChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        lineColor = Ui.color(context, R.color.sport_run);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(Ui.dp(context, 2));
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        pointPaint.setStyle(Paint.Style.FILL);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(Ui.dp(context, 2));
        ringPaint.setColor(Ui.color(context, R.color.surface));
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(Ui.dp(context, 1));
        gridPaint.setColor(Ui.color(context, R.color.border));
        gridPaint.setPathEffect(new DashPathEffect(new float[]{Ui.dp(context, 3), Ui.dp(context, 3)}, 0));
        axisPaint.setStrokeWidth(Ui.dp(context, 1));
        axisPaint.setColor(Ui.color(context, R.color.switch_off));
        labelPaint.setColor(Ui.color(context, R.color.text_secondary));
        labelPaint.setTextSize(Ui.dp(context, 10));
        padLeft = Ui.dp(context, 40);
        padRight = Ui.dp(context, 16);
        padTop = Ui.dp(context, 14);
        labelHeight = Ui.dp(context, 18);
    }

    public void setOnPointSelectedListener(OnPointSelectedListener listener) {
        this.listener = listener;
    }

    /**
     * 設定資料與上下刻度（minLabel 畫在下方格線、maxLabel 畫在上方格線）。
     * Sets the data and the axis range; minLabel goes on the bottom line, maxLabel on the top line.
     */
    public void setData(String[] labels, double[] values, double minValue, double maxValue,
                        String minLabel, String maxLabel, int selectedIndex) {
        this.labels = labels;
        this.values = values;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.minLabel = minLabel;
        this.maxLabel = maxLabel;
        this.selected = selectedIndex;
        setContentDescription("進步趨勢折線圖，共 " + values.length + " 個月");
        invalidate();
    }

    private float bottom() {
        return getHeight() - labelHeight;
    }

    private float x(int i) {
        float span = getWidth() - padLeft - padRight;
        return values.length <= 1 ? padLeft + span / 2 : padLeft + span * i / (values.length - 1);
    }

    private float y(double v) {
        float plot = bottom() - padTop;
        return (float) (bottom() - (v - minValue) / (maxValue - minValue) * plot);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float bottom = bottom();
        canvas.drawLine(padLeft, padTop, getWidth(), padTop, gridPaint);
        canvas.drawLine(padLeft, bottom, getWidth(), bottom, axisPaint);
        canvas.drawText(maxLabel, 0, padTop + Ui.dp(getContext(), 4), labelPaint);
        canvas.drawText(minLabel, 0, bottom, labelPaint);
        if (values.length == 0) {
            return;
        }
        linePaint.setColor(lineColor);
        Path path = new Path();
        for (int i = 0; i < values.length; i++) {
            if (i == 0) {
                path.moveTo(x(i), y(values[i]));
            } else {
                path.lineTo(x(i), y(values[i]));
            }
        }
        canvas.drawPath(path, linePaint);
        pointPaint.setColor(lineColor);
        for (int i = 0; i < values.length; i++) {
            float r = Ui.dp(getContext(), i == selected ? 7 : 5);
            canvas.drawCircle(x(i), y(values[i]), r, pointPaint);
            canvas.drawCircle(x(i), y(values[i]), r, ringPaint);
            String label = labels[i];
            canvas.drawText(label, x(i) - labelPaint.measureText(label) / 2, getHeight() - Ui.dp(getContext(), 4), labelPaint);
        }
    }

    // 點圖表時選最近的資料點 / A tap selects the nearest point
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (values.length == 0) {
            return false;
        }
        int action = event.getAction();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_UP) {
            int nearest = 0;
            for (int i = 1; i < values.length; i++) {
                if (Math.abs(event.getX() - x(i)) < Math.abs(event.getX() - x(nearest))) {
                    nearest = i;
                }
            }
            if (nearest != selected) {
                selectPoint(nearest);
            }
            if (action == MotionEvent.ACTION_UP) {
                performClick();
            }
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    /** 選中某個點（測試也會用）/ Select a point (also used by tests) */
    public void selectPoint(int index) {
        selected = index;
        invalidate();
        if (listener != null) {
            listener.onPointSelected(index);
        }
    }
}
