/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;

import java.util.Arrays;

/**
 * The stadium-shaped ring around the focused action, in the action's colours.
 *
 * Two of these are stacked: the one tagged "glow" is blurred on the GPU and
 * sits underneath as the halo, the other draws the sharp ring. Both share one
 * {@link Ring}, which owns the animations, so they always match.
 */
public class RingView extends View {
    private static final float WIDTH_OF_STAGE = 0.74f;
    private static final float ASPECT = 1.95f;     // long side / short side, upright
    private static final float ASPECT_WIDE = 1.6f; // long side / short side, lying down
    private static final float STROKE_OF_WIDTH = 0.13f; // of the short side

    private final boolean mGlow;
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mRect = new RectF();
    private final Matrix mMatrix = new Matrix();
    private Ring mRing;
    private float mStroke;
    private boolean mWide;

    public RingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mGlow = "glow".equals(getTag());
        mPaint.setStyle(Paint.Style.STROKE);
        if (mGlow) {
            float r = 36 * getResources().getDisplayMetrics().density;
            setRenderEffect(RenderEffect.createBlurEffect(r, r, Shader.TileMode.DECAL));
            setAlpha(0.7f);
        }
    }

    void setRing(Ring ring) {
        mRing = ring;
        ring.attach(this);
    }

    /**
     * Width available for content inside the ring. Lying down, that is the
     * straight part plus some of the rounded ends, which still clears the ring
     * for content no taller than {@link #innerHeight()}.
     */
    int innerWidth() {
        if (!mWide) return (int) (mRect.width() - 2 * mStroke);
        float hole = mRect.height() - mStroke;
        return (int) (mRect.width() - mRect.height() + 0.6f * hole);
    }

    /** Height available for content inside the ring. */
    int innerHeight() {
        float hole = (mWide ? mRect.height() : mRect.height() - mRect.width()) - mStroke;
        return (int) (mWide ? 0.85f * hole : hole + 0.6f * (mRect.width() - mStroke));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        float margin = 24 * getResources().getDisplayMetrics().density;
        // Upright like the key on a phone held normally; lying down when the
        // stage is wider than tall, as it is in landscape.
        mWide = w > h;
        float ringW;
        float ringH;
        if (mWide) {
            ringH = Math.min(h - 2 * margin, (w - 2 * margin) / ASPECT_WIDE);
            ringW = ringH * ASPECT_WIDE;
            mStroke = ringH * STROKE_OF_WIDTH;
        } else {
            ringW = Math.min(w * WIDTH_OF_STAGE, (h - 2 * margin) / ASPECT);
            ringH = ringW * ASPECT;
            mStroke = ringW * STROKE_OF_WIDTH;
        }
        float left = (w - ringW) / 2f;
        float top = (h - ringH) / 2f;
        mRect.set(left, top, left + ringW, top + ringH);
        mRect.inset(mStroke / 2, mStroke / 2);
        mPaint.setStrokeWidth(mGlow ? mStroke * 1.15f : mStroke);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (mRing == null) return;
        float cx = mRect.centerX();
        float cy = mRect.centerY();
        float scale = mRing.mScale;
        canvas.save();
        canvas.scale(scale, scale, cx, cy);
        if (mRing.mMix < 1f && mRing.mFrom != null) {
            drawRing(canvas, mRing.mFrom, 1f - mRing.mMix);
        }
        drawRing(canvas, mRing.mTo, mRing.mMix);
        canvas.restore();
    }

    private void drawRing(Canvas canvas, int[] colors, float alpha) {
        float cx = mRect.centerX();
        float cy = mRect.centerY();
        Shader shader = new SweepGradient(cx, cy, gradient(colors), null);
        mMatrix.setRotate(mRing.mRotation, cx, cy);
        shader.setLocalMatrix(mMatrix);
        mPaint.setShader(shader);
        mPaint.setAlpha(Math.min(255,
                Math.round(255 * alpha * (mGlow ? mRing.mGlowBoost : 1f))));
        float r = Math.min(mRect.width(), mRect.height()) / 2f;
        canvas.drawRoundRect(mRect, r, r, mPaint);
    }

    /** A single colour gets soft light and shade so it reads as a solid ring. */
    private static int[] gradient(int[] colors) {
        if (colors.length > 1) {
            int[] loop = Arrays.copyOf(colors, colors.length + 1);
            loop[colors.length] = colors[0];
            return loop;
        }
        int c = colors[0];
        return new int[] { c, blend(c, Color.WHITE, 0.22f), c, blend(c, Color.BLACK, 0.18f), c };
    }

    private static int blend(int a, int b, float f) {
        return Color.rgb(
                Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * f),
                Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * f),
                Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f));
    }

    /** Colours and animation state shared by the glow and the ring. */
    static final class Ring {
        private final RingView[] mViews = new RingView[2];
        private int[] mFrom;
        private int[] mTo = { Color.GRAY };
        private float mMix = 1f;
        private float mRotation;
        private float mScale = 1f;
        private float mGlowBoost = 1f;
        private ValueAnimator mMixAnim;
        private ValueAnimator mPulseAnim;
        private final ValueAnimator mSpin;

        Ring() {
            mSpin = ValueAnimator.ofFloat(0f, 360f);
            mSpin.setDuration(9000);
            mSpin.setRepeatCount(ValueAnimator.INFINITE);
            mSpin.setInterpolator(new LinearInterpolator());
            mSpin.addUpdateListener(a -> {
                mRotation = (float) a.getAnimatedValue();
                invalidate();
            });
        }

        private void attach(RingView view) {
            mViews[mViews[0] == null ? 0 : 1] = view;
        }

        /** Crossfades to new colours; gradients slowly rotate. */
        void setColors(int[] colors, boolean animate) {
            if (Arrays.equals(colors, mTo)) return;
            if (mMixAnim != null) mMixAnim.cancel();
            mFrom = mTo;
            mTo = colors;
            if (animate) {
                mMixAnim = ValueAnimator.ofFloat(0f, 1f);
                mMixAnim.setDuration(350);
                mMixAnim.addUpdateListener(a -> {
                    mMix = (float) a.getAnimatedValue();
                    invalidate();
                });
                mMixAnim.start();
            } else {
                mMix = 1f;
            }
            boolean spin = colors.length > 1;
            if (spin && !mSpin.isStarted()) mSpin.start();
            if (!spin && mSpin.isStarted()) {
                mSpin.cancel();
                mRotation = 0f;
            }
            invalidate();
        }

        /** A quick bump and brighter glow, for when the key is pressed. */
        void pulse(boolean longPress) {
            if (mPulseAnim != null) mPulseAnim.cancel();
            mPulseAnim = ValueAnimator.ofFloat(0f, 1f, 0f);
            mPulseAnim.setDuration(longPress ? 700 : 380);
            mPulseAnim.setInterpolator(new DecelerateInterpolator());
            mPulseAnim.addUpdateListener(a -> {
                float f = (float) a.getAnimatedValue();
                mScale = 1f + 0.035f * f;
                mGlowBoost = 1f + 0.43f * f;
                invalidate();
            });
            mPulseAnim.start();
        }

        void stop() {
            mSpin.cancel();
            if (mMixAnim != null) mMixAnim.cancel();
            if (mPulseAnim != null) mPulseAnim.cancel();
        }

        private void invalidate() {
            for (RingView v : mViews) {
                if (v != null) v.invalidate();
            }
        }
    }
}
