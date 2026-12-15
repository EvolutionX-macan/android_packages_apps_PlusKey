/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.PowerManager;
import android.provider.MediaStore;

import com.oplus.pluskey.Settings;

import java.util.List;

/**
 * Opens the chosen camera app, or the default one. Over the lock screen it
 * uses the secure camera intent, so the camera opens without unlocking.
 */
public class CameraAction implements SimpleAction {
    private static final String OPLUS_CAMERA = "com.oplus.camera";
    // The Oplus camera answers STILL_IMAGE_CAMERA with its capture-for-result
    // activity, so open its main camera with its own action instead.
    private static final String OPLUS_CAMERA_ACTION = "com.oplus.action.CAMERA";

    @Override
    public void run(Context ctx) {
        Feedback.click(ctx);
        Launcher.wake(ctx, PowerManager.WAKE_REASON_CAMERA_LAUNCH);

        boolean locked = Launcher.isLocked(ctx);
        String pkg = Settings.getCameraApp(ctx);
        if (pkg == null) pkg = defaultCamera(ctx, locked);

        Intent intent = cameraIntent(ctx, pkg, locked);
        if (intent != null) {
            Launcher.startOverLockscreen(ctx, intent);
            return;
        }
        // The app has no camera intent we can use: open it normally.
        Intent launch = pkg == null ? null
                : ctx.getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch != null) Launcher.startUnlocked(ctx, launch);
    }

    private static Intent cameraIntent(Context ctx, String pkg, boolean locked) {
        Intent intent;
        if (locked) {
            intent = new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA_SECURE);
        } else if (OPLUS_CAMERA.equals(pkg)) {
            intent = new Intent(OPLUS_CAMERA_ACTION);
        } else {
            intent = new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);
        }
        if (pkg != null) intent.setPackage(pkg);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return intent.resolveActivity(ctx.getPackageManager()) != null ? intent : null;
    }

    /** The user's default camera, else the Oplus camera, else the first one found. */
    public static String defaultCamera(Context ctx, boolean locked) {
        PackageManager pm = ctx.getPackageManager();
        Intent probe = new Intent(locked ? MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA_SECURE
                : MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);
        ResolveInfo preferred = pm.resolveActivity(probe, PackageManager.MATCH_DEFAULT_ONLY);
        if (preferred != null && preferred.activityInfo != null
                && !"android".equals(preferred.activityInfo.packageName)) {
            return preferred.activityInfo.packageName;
        }
        List<ResolveInfo> all = pm.queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY);
        for (ResolveInfo ri : all) {
            if (OPLUS_CAMERA.equals(ri.activityInfo.packageName)) return OPLUS_CAMERA;
        }
        return all.isEmpty() ? null : all.get(0).activityInfo.packageName;
    }
}
