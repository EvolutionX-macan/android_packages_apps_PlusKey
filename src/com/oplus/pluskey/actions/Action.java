/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;

/** Something the Plus Key can do. */
public interface Action {
    /** Runs the action. {@code done} must be called once it has finished. */
    void run(Context ctx, Runnable done);
}
