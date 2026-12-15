/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.widget.Toast;

/** Toasts and haptics for actions that change state without opening anything. */
public final class Feedback {
    private Feedback() {}

    // Hardware feedback still vibrates when the ringer is silent.
    private static final VibrationAttributes ATTRS =
            VibrationAttributes.createForUsage(VibrationAttributes.USAGE_HARDWARE_FEEDBACK);

    private static Toast sToast;

    /** Shows a toast, replacing the previous one so quick presses don't queue up. */
    public static void toast(Context ctx, int resId) {
        if (sToast != null) sToast.cancel();
        sToast = Toast.makeText(ctx, resId, Toast.LENGTH_SHORT);
        sToast.show();
    }

    public static void click(Context ctx) {
        vibrate(ctx, VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK));
    }

    public static void doubleClick(Context ctx) {
        vibrate(ctx, VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK));
    }

    public static void heavyClick(Context ctx) {
        vibrate(ctx, VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK));
    }

    public static void tick(Context ctx) {
        vibrate(ctx, VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK));
    }

    /**
     * Haptics for touches in the settings page. Predefined effects, not
     * View#performHapticFeedback: those become primitives and texture ticks,
     * while predefined effects play as the device's tuned RichTap taps.
     * Touch usage, so they follow the user's touch feedback setting.
     */
    public static void touchTick(Context ctx) {
        vibrate(ctx, VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK), TOUCH);
    }

    public static void touchClick(Context ctx) {
        vibrate(ctx, VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK), TOUCH);
    }

    private static final VibrationAttributes TOUCH =
            VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH);

    private static void vibrate(Context ctx, VibrationEffect effect) {
        vibrate(ctx, effect, ATTRS);
    }

    private static void vibrate(Context ctx, VibrationEffect effect, VibrationAttributes attrs) {
        Vibrator v = ctx.getSystemService(Vibrator.class);
        if (v != null && v.hasVibrator()) v.vibrate(effect, attrs);
    }
}
