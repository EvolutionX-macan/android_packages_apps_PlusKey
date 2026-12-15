/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.app.SearchManager;
import android.content.Context;
import android.os.Bundle;
import android.os.PowerManager;

import com.android.internal.app.AssistUtils;
import com.oplus.pluskey.R;

/** Opens the default digital assistant, as the assist key normally does. */
class AssistantAction implements SimpleAction {
    @Override
    public void run(Context ctx) {
        if (!isAvailable(ctx)) {
            Feedback.toast(ctx, R.string.feedback_assistant_unavailable);
            return;
        }
        Launcher.wake(ctx, PowerManager.WAKE_REASON_GESTURE);
        Bundle args = new Bundle();
        args.putInt(AssistUtils.INVOCATION_TYPE_KEY, AssistUtils.INVOCATION_TYPE_ASSIST_BUTTON);
        ctx.getSystemService(SearchManager.class).launchAssist(args);
    }

    /** Whether a digital assistant app is set, such as the Google app. */
    static boolean isAvailable(Context ctx) {
        return new AssistUtils(ctx).getAssistComponentForUser(ctx.getUserId()) != null;
    }
}
