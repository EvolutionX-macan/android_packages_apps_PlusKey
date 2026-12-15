/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;

import com.oplus.pluskey.R;

/**
 * Opens Google Translate, or its store page when it isn't installed and an
 * app store can open it.
 */
class TranslateAction implements SimpleAction {
    private static final String TRANSLATE = "com.google.android.apps.translate";

    @Override
    public void run(Context ctx) {
        Intent intent = intent(ctx);
        if (intent == null) {
            Feedback.toast(ctx, R.string.feedback_no_translate);
            return;
        }
        Feedback.click(ctx);
        Launcher.startUnlocked(ctx, intent);
    }

    /** Whether Google Translate is installed, or an app store can install it. */
    static boolean isAvailable(Context ctx) {
        return intent(ctx) != null;
    }

    private static Intent intent(Context ctx) {
        PackageManager pm = ctx.getPackageManager();
        Intent launch = pm.getLaunchIntentForPackage(TRANSLATE);
        if (launch != null) return launch;
        Intent store = new Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=" + TRANSLATE));
        return store.resolveActivity(pm) != null ? store : null;
    }
}
