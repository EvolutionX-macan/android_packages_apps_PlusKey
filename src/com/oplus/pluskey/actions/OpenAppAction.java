/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;
import android.content.Intent;

import com.oplus.pluskey.R;
import com.oplus.pluskey.Settings;

/** Opens the app the user picked. */
class OpenAppAction implements SimpleAction {
    @Override
    public void run(Context ctx) {
        String pkg = Settings.getOpenApp(ctx);
        Intent launch = pkg == null ? null
                : ctx.getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch == null) {
            Feedback.toast(ctx, R.string.feedback_no_app);
            return;
        }
        Feedback.click(ctx);
        Launcher.startUnlocked(ctx, launch.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
    }
}
