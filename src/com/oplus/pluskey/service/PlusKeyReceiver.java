/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.util.Log;

import com.oplus.pluskey.Constants;
import com.oplus.pluskey.Settings;
import com.oplus.pluskey.actions.ActionDispatcher;
import com.oplus.pluskey.actions.Launcher;
import com.oplus.pluskey.ui.PlusKeyActivity;

/**
 * Receives Plus Key presses from PhoneWindowManager.
 *
 * The framework already tells a short press from a long press (a short press
 * arrives on key up, a long press while the key is still held), so actions
 * run as soon as the broadcast arrives.
 */
public class PlusKeyReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context ctx, Intent intent) {
        final String action = intent.getAction();
        final boolean longPress = Constants.ACTION_LONG_PRESS.equals(action);
        if (!longPress && !Constants.ACTION_SHORT_PRESS.equals(action)) return;

        final boolean interactive = intent.getBooleanExtra(Constants.EXTRA_INTERACTIVE, true);
        // With the screen off a press can just wake it, like the power key.
        // Press and hold always runs its action and leaves the screen off.
        if (!longPress && !interactive) {
            int choice = Settings.getScreenOffPress(ctx);
            if (choice == Settings.SCREEN_OFF_WAKE) {
                Log.i(Constants.TAG, "short press, screen was off -> wake");
                Launcher.wake(ctx, PowerManager.WAKE_REASON_WAKE_KEY);
                return;
            }
            if (choice == Settings.SCREEN_OFF_NOTHING) {
                Log.i(Constants.TAG, "short press ignored, screen was off");
                return;
            }
        }

        final int actionId = Settings.getAction(ctx, longPress);
        Log.i(Constants.TAG, (longPress ? "long" : "short") + " press -> action " + actionId);
        PlusKeyActivity.notifyKeyPressed(longPress);

        final PendingResult result = goAsync();
        ActionDispatcher.dispatch(ctx.getApplicationContext(), actionId, result::finish);
    }
}
