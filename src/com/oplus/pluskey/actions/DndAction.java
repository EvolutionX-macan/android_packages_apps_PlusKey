/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.app.NotificationManager;
import android.content.Context;
import android.provider.Settings;

import com.oplus.pluskey.Constants;
import com.oplus.pluskey.R;

/** Turns Do Not Disturb (priority only) on or off. */
class DndAction implements SimpleAction {
    @Override
    public void run(Context ctx) {
        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        boolean on = nm.getZenMode() != Settings.Global.ZEN_MODE_OFF;
        nm.setZenMode(on ? Settings.Global.ZEN_MODE_OFF
                : Settings.Global.ZEN_MODE_IMPORTANT_INTERRUPTIONS, null, Constants.TAG);
        Feedback.click(ctx);
        Feedback.toast(ctx, on ? R.string.feedback_dnd_off : R.string.feedback_dnd_on);
    }
}
