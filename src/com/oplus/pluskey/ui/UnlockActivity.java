/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.ui;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.oplus.pluskey.Constants;

/**
 * Asks the user to unlock, then starts the activity in {@link Intent#EXTRA_INTENT}.
 * Invisible; it only exists to show the bouncer over the lock screen.
 *
 * The request waits until this window has focus. Shown over the lock screen,
 * it occludes the keyguard, and SystemUI cancels any dismiss request still
 * pending when that occlusion lands; asked for in onCreate, the bouncer
 * flashed up and the request was cancelled straight away.
 */
public class UnlockActivity extends Activity {
    private static final long FALLBACK_MS = 600;

    private Intent mTarget;
    private boolean mRequested;
    private final Runnable mFallback = this::requestUnlock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mTarget = getIntent().getParcelableExtra(Intent.EXTRA_INTENT, Intent.class);
        if (mTarget == null) {
            finish();
            return;
        }
        // Unlocked meanwhile (face unlock as the screen woke): just go.
        if (!getSystemService(KeyguardManager.class).isKeyguardLocked()) {
            launch();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Normally focus arrives first; this covers a window that never gets it.
        getWindow().getDecorView().postDelayed(mFallback, FALLBACK_MS);
    }

    @Override
    protected void onPause() {
        getWindow().getDecorView().removeCallbacks(mFallback);
        super.onPause();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) requestUnlock();
    }

    private void requestUnlock() {
        if (mRequested || isFinishing()) return;
        mRequested = true;
        getSystemService(KeyguardManager.class).requestDismissKeyguard(this,
                new KeyguardManager.KeyguardDismissCallback() {
                    @Override
                    public void onDismissSucceeded() {
                        launch();
                    }

                    @Override
                    public void onDismissCancelled() {
                        finish();
                    }

                    @Override
                    public void onDismissError() {
                        Log.w(Constants.TAG, "couldn't ask to unlock for " + mTarget);
                        finish();
                    }
                });
    }

    private void launch() {
        try {
            startActivity(mTarget);
        } catch (RuntimeException e) {
            Log.w(Constants.TAG, "can't start " + mTarget, e);
        }
        finish();
    }
}
