/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;

/** An action that has finished when {@link #run(Context)} returns. */
public interface SimpleAction extends Action {
    void run(Context ctx);

    @Override
    default void run(Context ctx, Runnable done) {
        try {
            run(ctx);
        } finally {
            done.run();
        }
    }
}
