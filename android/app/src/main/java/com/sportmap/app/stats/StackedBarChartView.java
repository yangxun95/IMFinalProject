package com.sportmap.app.stats;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.sportmap.app.R;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;

/**
 * 依運動類型堆疊的長條圖（統計儀表板「運動量」）。
 * 每根長條由下往上依「登山、水上、路跑、自行車」堆疊，段與段之間留 2dp，頂端 4dp 圓角；
 * 點長條會通知 OnBarSelectedListener，選中的長條後面有淡色底。
 *
 * Bar chart stacked by sport ("activity" on the stats dashboard).
 * Segments stack bottom-up in the fixed sport order with 2dp gaps and a 4dp rounded top;
 * tapping a bar notifies the listener, and the selected bar gets a light background.
 */
public class StackedBarChartView extends View {

    /** 選到某根長條 / A bar was selected */
    public interface OnBarSelectedListener {
        void onBarSelected(int index);
    }

    private String[] labels = new String[0];
    private double[][] rows = new double[0][];   // rows[i][j]：第 i 根、第 j 種運動 / bar i, sport j
    private double axisMax = 1;
    private int selected = -1;
    private OnBarSelectedListener listener;

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] sportColors = new int[4];
    private final float labelHeight;
    private final float topPad;

    public StackedBarChartView(Context context) {
        this(context, null);
    }

    public StackedBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        for (int j = 0; j < 4; j++) {
            sportColors[j] = Ui.color(context, Sports.color(Sports.ORDER[j]));
        }
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(Ui.dp(context, 1));
        gridPaint.setColor(Ui.color(context, R.color.border));
        gridPaint.setPathEffect(new DashPathEffect(new float[]{Ui.dp(context, 3), Ui.dp(context, 3)}, 0));
        axisPaint.setStrokeWidth(Ui.dp(context, 1));
        axisPaint.setColor(Ui.color(context, R.color.switch_off));
        labelPaint.setColor(Ui.color(context, R.color.text_secondary));
        labelPaint.setTextSize(Ui.dp(context, 10));
        highlightPaint.setColor(0xFFEFEADF);
        labelHeight = Ui.dp(context, 18);
        topPad = Ui.dp(context, 16);
    }

    public void setOnBarSelectedListener(OnBarSelectedListener listener) {
        this.listener = listener;
    }

    /**
     * 設定資料；selectedIndex 是預設選中的長條。
     * Sets the data; selectedIndex is the bar selected initially.
     */
    public void setData(String[] labels, double[][] rows, int selectedIndex) {
        this.labels = labels;
        this.rows = rows;
        double max = 0;
        for (double[] r : rows) {
            max = Math.max(max, total(r));
        }
        // 刻度取 10 的倍數 / Round the axis up to a multiple of 10
        axisMax = Math.max(10, Math.ceil(max / 10) * 10);
        selected = selectedIndex;
        setContentDescription("運動量長條圖，共 " + rows.length + " 根");
        invalidate();
    }

    public double getAxisMax() {
        return axisMax;
    }

    static double total(double[] r) {
        double t = 0;
        for (double v : r) {
            t += v;
        }
        return t;
    }

    private float plotBottom() {
        return getHeight() - labelHeight;
    }

    private float slotWidth() {
        return rows.length == 0 ? 0 : (float) getWidth() / rows.length;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float bottom = plotBottom();
        float plotHeight = bottom - topPad;
        float w = getWidth();

        // 格線與刻度 / Grid lines and axis labels
        canvas.drawLine(0, topPad, w, topPad, gridPaint);
        canvas.drawLine(0, topPad + plotHeight / 2, w, topPad + plotHeight / 2, gridPaint);
        canvas.drawLine(0, bottom, w, bottom, axisPaint);
        String maxText = (int) axisMax + " km";
        canvas.drawText(maxText, w - labelPaint.measureText(maxText), topPad - Ui.dp(getContext(), 4), labelPaint);

        float slot = slotWidth();
        float barWidth = Math.min(slot * 0.6f, Ui.dp(getContext(), 28));
        float gap = Ui.dp(getContext(), 2);
        float radius = Ui.dp(getContext(), 4);
        for (int i = 0; i < rows.length; i++) {
            float cx = slot * i + slot / 2;
            if (i == selected) {
                canvas.drawRoundRect(new RectF(cx - slot / 2 + gap, topPad, cx + slot / 2 - gap, bottom), radius, radius, highlightPaint);
            }
            // 由下往上堆 / Stack bottom-up
            float y = bottom;
            int lastNonZero = -1;
            for (int j = 0; j < rows[i].length; j++) {
                if (rows[i][j] > 0) {
                    lastNonZero = j;
                }
            }
            for (int j = 0; j < rows[i].length; j++) {
                double v = rows[i][j];
                if (v <= 0) {
                    continue;
                }
                float h = (float) (v / axisMax * plotHeight);
                barPaint.setColor(sportColors[j]);
                RectF rect = new RectF(cx - barWidth / 2, y - h, cx + barWidth / 2, y);
                if (j == lastNonZero) {
                    drawTopRounded(canvas, rect, radius);
                } else {
                    canvas.drawRect(rect, barPaint);
                }
                y -= h + gap;
            }
            String label = labels[i];
            canvas.drawText(label, cx - labelPaint.measureText(label) / 2, getHeight() - Ui.dp(getContext(), 4), labelPaint);
        }
    }

    // 只有上方兩角是圓的 / Only the two top corners are rounded
    private void drawTopRounded(Canvas canvas, RectF r, float radius) {
        float rr = Math.min(radius, r.height());
        Path p = new Path();
        p.addRoundRect(r, new float[]{rr, rr, rr, rr, 0, 0, 0, 0}, Path.Direction.CW);
        canvas.drawPath(p, barPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (rows.length == 0) {
            return false;
        }
        if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE
                || event.getAction() == MotionEvent.ACTION_UP) {
            int index = Math.max(0, Math.min(rows.length - 1, (int) (event.getX() / slotWidth())));
            if (index != selected) {
                selectBar(index);
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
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

    /** 選中某根長條（測試也會用）/ Select a bar (also used by tests) */
    public void selectBar(int index) {
        selected = index;
        invalidate();
        if (listener != null) {
            listener.onBarSelected(index);
        }
    }
}
