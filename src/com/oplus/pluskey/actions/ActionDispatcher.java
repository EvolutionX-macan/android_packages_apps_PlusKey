/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;
import android.util.Log;

import com.oplus.pluskey.Constants;

import java.util.concurrent.atomic.AtomicBoolean;

public final class ActionDispatcher {
    private ActionDispatcher() {}

    public static void dispatch(Context ctx, int actionId, Runnable done) {
        final AtomicBoolean finished = new AtomicBoolean();
        final Runnable once = () -> {
            if (finished.compareAndSet(false, true)) done.run();
        };
        try {
            Actions.get(actionId).factory.get().run(ctx, once);
        } catch (RuntimeException e) {
            Log.e(Constants.TAG, "action " + actionId + " failed", e);
            once.run();
        }
    }
}
