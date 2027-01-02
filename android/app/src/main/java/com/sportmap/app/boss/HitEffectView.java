package com.sportmap.app.boss;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

import com.sportmap.app.R;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;

/**
 * 打中魔王時的特效，每種動物不同：黑熊是 V 字斬、綠蠵龜是水波、石虎是三道爪痕、藍鵲是羽毛。
 * The effect drawn on the boss when hit, one per animal: the bear's V, the turtle's ripples, the cat's three claw
 * marks and the magpie's feathers.
 */
class HitEffectView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final String species;
    private final boolean perfect;
    private float t;        // 播到哪裡，0～1 / Progress, 0 to 1

    HitEffectView(Context c, String species, boolean perfect) {
        super(c);
        this.species = species;
        this.perfect = perfect;
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void play(long ms) {
        ValueAnimator a = ValueAnimator.ofFloat(0, 1);
        a.setDuration(ms);
        a.addUpdateListener(v -> show((float) v.getAnimatedValue()));
        a.start();
    }

    void show(float progress) {
        t = progress;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (t <= 0 || t >= 1) {
            return;
        }
        // 先畫粗的運動色，再畫細的白色，暗的背景上才清楚 / A thick sport color under a thin white line stays clear on the dark room
        float size = Math.min(getWidth(), getHeight()) * (perfect ? 0.5f : 0.36f);
        int alpha = Math.round(255 * Math.min(1, (1 - t) * 2));
        canvas.save();
        canvas.translate(getWidth() / 2f, getHeight() / 2f);
        drawLayer(canvas, size, Ui.color(getContext(), Sports.color(species)), perfect ? 14 : 10, alpha);
        drawLayer(canvas, size, Ui.color(getContext(), R.color.text_on_dark), perfect ? 6 : 4, alpha);
        canvas.restore();
    }

    private void drawLayer(Canvas canvas, float size, int color, int widthDp, int alpha) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(color);
        paint.setAlpha(alpha);
        paint.setStrokeWidth(Ui.dp(getContext(), widthDp));
        float grow = Math.min(1, t * 2.5f);     // 線條很快劃過去 / The strokes sweep across quickly
        path.reset();
        switch (species) {
            case "WATER":
                canvas.drawCircle(0, 0, size * t, paint);
                canvas.drawCircle(0, 0, size * t * 0.6f, paint);
                return;
            case "RUN":
                for (int i = -1; i <= 1; i++) {
                    float x = i * size * 0.45f;
                    path.moveTo(x + size * 0.35f, -size);
                    path.quadTo(x + size * 0.25f, -size + size * grow, x + size * 0.35f - size * 0.7f * grow, -size + size * 2 * grow);
                }
                break;
            case "BIKE":
                // 六根羽毛往外飛 / Six feathers flying outwards
                for (int i = 0; i < 6; i++) {
                    double angle = Math.PI * i / 3 + t;
                    float cos = (float) Math.cos(angle);
                    float sin = (float) Math.sin(angle);
                    path.moveTo(cos * size * (0.3f + t * 0.7f), sin * size * (0.3f + t * 0.7f));
                    path.lineTo(cos * size * (0.6f + t * 0.7f), sin * size * (0.6f + t * 0.7f));
                }
                break;
            default:
                path.moveTo(-size * 0.8f, -size * 0.8f);
                path.lineTo(-size * 0.8f + size * 0.8f * grow, -size * 0.8f + size * 1.6f * grow);
                path.moveTo(size * 0.8f, -size * 0.8f);
                path.lineTo(size * 0.8f - size * 0.8f * grow, -size * 0.8f + size * 1.6f * grow);
                break;
        }
        canvas.drawPath(path, paint);
    }
}
