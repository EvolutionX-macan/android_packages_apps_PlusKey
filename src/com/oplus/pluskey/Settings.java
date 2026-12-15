/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings.System;
import android.text.TextUtils;

import lineageos.providers.LineageSettings;

/** Plus Key preferences, stored in Settings.System and LineageSettings.System. */
public final class Settings {
    private Settings() {}

    public static int getAction(Context ctx, boolean longPress) {
        return System.getInt(ctx.getContentResolver(),
                longPress ? Constants.KEY_LONG_ACTION : Constants.KEY_SHORT_ACTION,
                longPress ? Constants.DEFAULT_LONG_ACTION : Constants.DEFAULT_SHORT_ACTION);
    }

    public static void setAction(Context ctx, boolean longPress, int action) {
        System.putInt(ctx.getContentResolver(),
                longPress ? Constants.KEY_LONG_ACTION : Constants.KEY_SHORT_ACTION, action);
    }

    /** What a press does while the screen is off. Press and hold always runs its action. */
    public static final int SCREEN_OFF_WAKE = 0;
    public static final int SCREEN_OFF_RUN = 1;
    public static final int SCREEN_OFF_NOTHING = 2;

    /**
     * Stored as before, so nothing is lost: "wake the screen" is Lineage's
     * assist key setting, "do nothing" is the old screen-on-only switch.
     */
    public static int getScreenOffPress(Context ctx) {
        if (getLineage(ctx, LineageSettings.System.ASSIST_WAKE_SCREEN)) return SCREEN_OFF_WAKE;
        return System.getInt(ctx.getContentResolver(), Constants.KEY_SHORT_SCREEN_ON_ONLY, 0) == 1
                ? SCREEN_OFF_NOTHING : SCREEN_OFF_RUN;
    }

    public static void setScreenOffPress(Context ctx, int choice) {
        putLineage(ctx, LineageSettings.System.ASSIST_WAKE_SCREEN, choice == SCREEN_OFF_WAKE);
        System.putInt(ctx.getContentResolver(), Constants.KEY_SHORT_SCREEN_ON_ONLY,
                choice == SCREEN_OFF_NOTHING ? 1 : 0);
    }

    /** Package of the app the Camera action opens, or null for the default camera. */
    public static String getCameraApp(Context ctx) {
        return emptyToNull(System.getString(ctx.getContentResolver(), Constants.KEY_CAMERA_APP));
    }

    public static void setCameraApp(Context ctx, String pkg) {
        System.putString(ctx.getContentResolver(), Constants.KEY_CAMERA_APP, pkg);
    }

    /** Package of the app the Open app action opens, or null when none was chosen. */
    public static String getOpenApp(Context ctx) {
        return emptyToNull(System.getString(ctx.getContentResolver(), Constants.KEY_OPEN_APP));
    }

    public static void setOpenApp(Context ctx, String pkg) {
        System.putString(ctx.getContentResolver(), Constants.KEY_OPEN_APP, pkg);
    }

    // The framework handles the shutter itself (PhoneWindowManager), so it
    // lives in LineageSettings next to the other assist key options.

    public static boolean isCameraShutter(Context ctx) {
        return getLineage(ctx, LineageSettings.System.ASSIST_CAMERA_SHUTTER);
    }

    public static void setCameraShutter(Context ctx, boolean enabled) {
        putLineage(ctx, LineageSettings.System.ASSIST_CAMERA_SHUTTER, enabled);
    }

    private static boolean getLineage(Context ctx, String key) {
        return LineageSettings.System.getInt(ctx.getContentResolver(), key, 0) == 1;
    }

    private static void putLineage(Context ctx, String key, boolean enabled) {
        ContentResolver cr = ctx.getContentResolver();
        LineageSettings.System.putInt(cr, key, enabled ? 1 : 0);
    }

    private static String emptyToNull(String s) {
        return TextUtils.isEmpty(s) ? null : s;
    }
}
