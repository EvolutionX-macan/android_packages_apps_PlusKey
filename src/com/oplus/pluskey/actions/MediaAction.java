/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;
import android.media.AudioManager;
import android.os.SystemClock;
import android.view.KeyEvent;

/** Plays or pauses the current media. */
class MediaAction implements SimpleAction {
    @Override
    public void run(Context ctx) {
        AudioManager am = ctx.getSystemService(AudioManager.class);
        long now = SystemClock.uptimeMillis();
        KeyEvent down = new KeyEvent(now, now, KeyEvent.ACTION_DOWN,
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, 0);
        am.dispatchMediaKeyEvent(down);
        am.dispatchMediaKeyEvent(KeyEvent.changeAction(down, KeyEvent.ACTION_UP));
        Feedback.click(ctx);
    }
}
