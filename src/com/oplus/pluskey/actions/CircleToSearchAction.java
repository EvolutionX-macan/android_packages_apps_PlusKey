/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.app.contextualsearch.ContextualSearchManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.text.TextUtils;

import com.oplus.pluskey.R;

/** Starts Circle to Search on the current screen. */
class CircleToSearchAction implements SimpleAction {
    @Override
    public void run(Context ctx) {
        ContextualSearchManager csm = ctx.getSystemService(ContextualSearchManager.class);
        if (csm == null || !isAvailable(ctx)) {
            Feedback.toast(ctx, R.string.feedback_circle_to_search_unavailable);
            return;
        }
        if (Launcher.isLocked(ctx)) {
            Feedback.toast(ctx, R.string.feedback_circle_to_search_locked);
            return;
        }
        csm.startContextualSearch(ContextualSearchManager.ENTRYPOINT_SYSTEM_ACTION);
    }

    /**
     * Whether the app the system starts for Circle to Search (the Google app)
     * is installed and can handle it, checked the same way the system does.
     */
    static boolean isAvailable(Context ctx) {
        if (ctx.getSystemService(ContextualSearchManager.class) == null) return false;
        String pkg = ctx.getString(
                com.android.internal.R.string.config_defaultContextualSearchPackageName);
        if (TextUtils.isEmpty(pkg)) return false;
        Intent intent = new Intent(ContextualSearchManager.ACTION_LAUNCH_CONTEXTUAL_SEARCH)
                .setPackage(pkg);
        return ctx.getPackageManager().resolveActivity(intent,
                PackageManager.MATCH_DIRECT_BOOT_AWARE
                        | PackageManager.MATCH_DIRECT_BOOT_UNAWARE) != null;
    }
}
