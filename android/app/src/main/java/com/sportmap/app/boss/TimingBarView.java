package com.sportmap.app.boss;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

import com.sportmap.app.R;
import com.sportmap.app.common.ui.Ui;

/**
 * 出招的時機條：指針左右來回跑，停在中間綠色傷害最高。
 * The timing bar: a needle sweeps back and forth; stopping it in the green centre deals the most damage.
 */
public class TimingBarView extends View {

    private static final long SWEEP_MS = 2300;      // 來回一趟 / One sweep there and back

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final android.graphics.Path clip = new android.graphics.Path();
    private final int edge;
    private final int good;
    private final int best;
    private final int needle;

    public TimingBarView(Context c) {
        super(c);
        edge = Ui.color(c, R.color.border);
        good = Ui.color(c, R.color.boss_gold);
        best = Ui.color(c, R.color.sport_hike);
        needle = Ui.color(c, R.color.text_primary);
        setContentDescription("出招時機，指針在中間時傷害最高");
    }

    /** 指針現在的位置 0～1 / The needle's position now, 0 to 1 */
    private static double position() {
        double phase = (SystemClock.uptimeMillis() % SWEEP_MS) / (double) SWEEP_MS;
        return (1 - Math.cos(phase * 2 * Math.PI)) / 2;
    }

    /** 離正中央多遠，0～0.5 / Distance from the centre, 0 to 0.5 */
    public double offset() {
        return Math.abs(position() - 0.5);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        box.set(0, 0, w, h);
        clip.reset();
        clip.addRoundRect(box, h / 2, h / 2, android.graphics.Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        paint.setColor(edge);
        canvas.drawRect(0, 0, w, h, paint);
        paint.setColor(good);
        canvas.drawRect(w * 0.3f, 0, w * 0.7f, h, paint);
        paint.setColor(best);
        canvas.drawRect(w * 0.43f, 0, w * 0.57f, h, paint);
        canvas.restore();
        paint.setColor(needle);
        float x = (float) (position() * w);
        float half = Ui.dp(getContext(), 3);
        box.set(x - half, 0, x + half, h);
        canvas.drawRoundRect(box, half, half, paint);
        postInvalidateOnAnimation();
    }
}
