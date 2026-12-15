/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.os.SystemClock;
import android.os.UserHandle;
import android.util.Log;

import com.oplus.pluskey.Constants;
import com.oplus.pluskey.ui.UnlockActivity;

/** Starts activities for actions, waking the screen and unlocking first when needed. */
public final class Launcher {
    private Launcher() {}

    public static boolean isLocked(Context ctx) {
        KeyguardManager km = ctx.getSystemService(KeyguardManager.class);
        return km != null && km.isKeyguardLocked();
    }

    public static void wake(Context ctx, int reason) {
        PowerManager pm = ctx.getSystemService(PowerManager.class);
        if (pm != null && !pm.isInteractive()) {
            pm.wakeUp(SystemClock.uptimeMillis(), reason, "PlusKey");
        }
    }

    /** Starts the activity as is, for intents that are allowed over the lock screen. */
    public static boolean startOverLockscreen(Context ctx, Intent intent) {
        wake(ctx, PowerManager.WAKE_REASON_GESTURE);
        return start(ctx, intent);
    }

    /** Starts the activity, asking the user to unlock first if the device is locked. */
    public static boolean startUnlocked(Context ctx, Intent intent) {
        wake(ctx, PowerManager.WAKE_REASON_GESTURE);
        if (isLocked(ctx)) {
            return start(ctx, new Intent(ctx, UnlockActivity.class)
                    .putExtra(Intent.EXTRA_INTENT, intent));
        }
        return start(ctx, intent);
    }

    private static boolean start(Context ctx, Intent intent) {
        try {
            ctx.startActivityAsUser(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    UserHandle.CURRENT);
            return true;
        } catch (RuntimeException e) {
            Log.w(Constants.TAG, "can't start " + intent, e);
            return false;
        }
    }
}
