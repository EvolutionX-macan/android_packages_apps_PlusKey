/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;
import android.media.AudioManager;
import android.os.Vibrator;

import com.oplus.pluskey.R;

/**
 * Cycles Ring, Vibrate and Silent, like the alert slider it replaces.
 *
 * Uses the internal ringer mode, as the Oplus KeyHandler does, so Silent
 * doesn't turn on Do Not Disturb and alarms still sound.
 */
class SoundModeAction implements SimpleAction {
    @Override
    public void run(Context ctx) {
        AudioManager am = ctx.getSystemService(AudioManager.class);
        Vibrator vibrator = ctx.getSystemService(Vibrator.class);
        boolean canVibrate = vibrator != null && vibrator.hasVibrator();

        switch (am.getRingerModeInternal()) {
            case AudioManager.RINGER_MODE_NORMAL:
                if (canVibrate) {
                    am.setRingerModeInternal(AudioManager.RINGER_MODE_VIBRATE);
                    Feedback.doubleClick(ctx);
                    Feedback.toast(ctx, R.string.feedback_vibrate);
                    break;
                }
                // Fall through to Silent on devices without a vibrator.
            case AudioManager.RINGER_MODE_VIBRATE:
                am.setRingerModeInternal(AudioManager.RINGER_MODE_SILENT);
                Feedback.tick(ctx);
                Feedback.toast(ctx, R.string.feedback_silent);
                break;
            default:
                am.setRingerModeInternal(AudioManager.RINGER_MODE_NORMAL);
                Feedback.heavyClick(ctx);
                Feedback.toast(ctx, R.string.feedback_ring);
                break;
        }
    }
}
