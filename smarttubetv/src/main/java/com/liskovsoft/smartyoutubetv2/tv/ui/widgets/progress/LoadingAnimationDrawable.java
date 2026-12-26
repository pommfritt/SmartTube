package com.liskovsoft.smartyoutubetv2.tv.ui.widgets.progress;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData.LoadingAnimation;

/** ProgressBar drives the level from 0 to 10000 and stops when hidden. */
final class LoadingAnimationDrawable extends Drawable {
    private static final float HALF_SIZE = 24f;
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mArc = new RectF(-17, -17, 17, 17);
    private final RectF mShape = new RectF();
    private final RectF mRadar = new RectF(-17.5f, -17.5f, 17.5f, 17.5f);
    private final LoadingAnimation mStyle;
    private final int mSize;

    LoadingAnimationDrawable(LoadingAnimation style, int color, int size) {
        mStyle = style;
        mSize = size;
        mPaint.setColor(color);
        mPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected boolean onLevelChange(int level) {
        invalidateSelf();
        return true;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }

        int save = canvas.save();
        float scale = Math.min(bounds.width(), bounds.height()) / (2 * HALF_SIZE);
        canvas.translate(bounds.exactCenterX(), bounds.exactCenterY());
        canvas.scale(scale, scale);

        float phase = getLevel() / 10000f;
        switch (mStyle) {
            case MODERN:
                drawModern(canvas, phase);
                break;
            case ORBIT:
                drawOrbit(canvas, phase);
                break;
            case PULSE:
                drawPulse(canvas, phase);
                break;
            case WAVE:
                drawWave(canvas, phase);
                break;
            case PENDULUM:
                drawPendulum(canvas, phase);
                break;
            case RADAR:
                drawRadar(canvas, phase);
                break;
        }
        canvas.restoreToCount(save);
    }

    private void drawModern(Canvas canvas, float phase) {
        float sweep = 150f - 110f * (float) Math.cos(4 * Math.PI * phase);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeWidth(3.2f);
        canvas.drawArc(mArc, 1080f * phase - 90f - sweep / 2, sweep, false, mPaint);
    }

    private void drawOrbit(Canvas canvas, float phase) {
        canvas.rotate(1080f * phase);
        for (int i = 0; i < 6; i++) {
            canvas.drawCircle(0, -16, 4.5f - i * 0.6f, mPaint);
            canvas.rotate(-45);
        }
    }

    private void drawPulse(Canvas canvas, float phase) {
        float wave = 0.5f - 0.5f * (float) Math.cos(6 * Math.PI * phase);
        mPaint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(0, 0, 5 + 5 * wave, mPaint);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeWidth(2.6f - wave);
        canvas.drawCircle(0, 0, 12 + 8 * wave, mPaint);
    }

    private void drawWave(Canvas canvas, float phase) {
        mPaint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 5; i++) {
            float x = (i - 2) * 9f;
            float halfHeight = 3.2f + 6.4f * (1f + (float) Math.cos(6 * Math.PI * phase - i * .92f));
            mShape.set(x - 2.5f, -halfHeight, x + 2.5f, halfHeight);
            canvas.drawRoundRect(mShape, 2.5f, 2.5f, mPaint);
        }
    }

    private void drawPendulum(Canvas canvas, float phase) {
        mPaint.setStyle(Paint.Style.FILL);
        int alpha = mPaint.getAlpha();
        mPaint.setAlpha(Math.round(alpha * .18f));
        mPaint.setStrokeWidth(1.3f);
        canvas.drawLine(-20, 0, 20, 0, mPaint);
        mPaint.setAlpha(Math.round(alpha * .3f));
        canvas.drawCircle(-20, 0, 1.5f, mPaint);
        canvas.drawCircle(20, 0, 1.5f, mPaint);
        mPaint.setAlpha(alpha);
        float x = -20f * (float) Math.cos(4 * Math.PI * phase);
        canvas.drawCircle(x, 0, 5, mPaint);
    }

    private void drawRadar(Canvas canvas, float phase) {
        int alpha = mPaint.getAlpha();
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeWidth(1.25f);
        mPaint.setAlpha(Math.round(alpha * .28f));
        canvas.drawOval(mRadar, mPaint);

        mPaint.setAlpha(Math.round(alpha * .26f));
        mPaint.setStrokeWidth(.8f);
        for (int radius = 6; radius <= 14; radius += 4) {
            canvas.drawCircle(0, 0, radius, mPaint);
        }
        mPaint.setAlpha(Math.round(alpha * .22f));
        mPaint.setStrokeWidth(.65f);
        canvas.drawLine(-17.5f, 0, 17.5f, 0, mPaint);
        canvas.drawLine(0, -17.5f, 0, 17.5f, mPaint);

        int save = canvas.save();
        canvas.rotate(720f * phase);
        mPaint.setStyle(Paint.Style.FILL);
        float segmentAngle = 55f / 6f;
        for (int i = 0; i < 6; i++) {
            mPaint.setAlpha(Math.round(alpha * (.88f - .14f * i)));
            canvas.drawArc(mRadar, -90 - (i + 1) * segmentAngle, segmentAngle, true, mPaint);
        }
        mPaint.setAlpha(alpha);
        canvas.drawCircle(0, 0, 2, mPaint);
        canvas.restoreToCount(save);
    }

    @Override
    public int getIntrinsicWidth() {
        return mSize;
    }

    @Override
    public int getIntrinsicHeight() {
        return mSize;
    }

    @Override
    public void setAlpha(int alpha) {
        mPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
        mPaint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
