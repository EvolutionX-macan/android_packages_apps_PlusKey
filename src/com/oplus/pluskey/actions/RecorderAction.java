/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;
import android.content.Intent;
import android.provider.MediaStore;

import com.oplus.pluskey.R;

/** Opens the sound recorder. */
class RecorderAction implements SimpleAction {
    // Google Recorder starts recording straight away with this action.
    private static final String GOOGLE_RECORDER_START =
            "com.google.android.apps.recorder.VOICE_COMMAND_START_RECORDING";

    @Override
    public void run(Context ctx) {
        Intent google = new Intent(GOOGLE_RECORDER_START)
                .setPackage("com.google.android.apps.recorder");
        Intent generic = new Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION);
        for (Intent intent : new Intent[] { google, generic }) {
            if (intent.resolveActivity(ctx.getPackageManager()) != null) {
                Feedback.click(ctx);
                Launcher.startUnlocked(ctx, intent);
                return;
            }
        }
        Feedback.toast(ctx, R.string.feedback_no_recorder);
    }
}
