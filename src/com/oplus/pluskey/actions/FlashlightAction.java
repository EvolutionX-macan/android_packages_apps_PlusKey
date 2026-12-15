/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.oplus.pluskey.Constants;
import com.oplus.pluskey.R;

/**
 * Toggles the flashlight. The current torch state comes from a torch
 * callback, which reports it on registration, so the toggle stays right
 * when the torch was switched from Quick Settings.
 */
class FlashlightAction implements Action {
    private static final long TIMEOUT_MS = 1000;

    @Override
    public void run(Context ctx, Runnable done) {
        CameraManager cm = ctx.getSystemService(CameraManager.class);
        String cameraId = torchCamera(cm);
        if (cameraId == null) {
            Feedback.toast(ctx, R.string.feedback_flashlight_unavailable);
            done.run();
            return;
        }

        Handler handler = new Handler(Looper.getMainLooper());
        CameraManager.TorchCallback callback = new CameraManager.TorchCallback() {
            private boolean mHandled;

            @Override
            public void onTorchModeChanged(String id, boolean enabled) {
                if (mHandled || !cameraId.equals(id)) return;
                finish();
                try {
                    cm.setTorchMode(cameraId, !enabled);
                    Feedback.click(ctx);
                } catch (CameraAccessException e) {
                    Log.w(Constants.TAG, "can't set torch", e);
                    Feedback.toast(ctx, R.string.feedback_flashlight_unavailable);
                }
            }

            @Override
            public void onTorchModeUnavailable(String id) {
                if (mHandled || !cameraId.equals(id)) return;
                finish();
                // The camera is in use, so the torch can't be switched.
                Feedback.toast(ctx, R.string.feedback_flashlight_unavailable);
            }

            private void finish() {
                mHandled = true;
                handler.removeCallbacksAndMessages(null);
                cm.unregisterTorchCallback(this);
                done.run();
            }
        };
        cm.registerTorchCallback(callback, handler);
        handler.postDelayed(() -> {
            cm.unregisterTorchCallback(callback);
            done.run();
        }, TIMEOUT_MS);
    }

    private static String torchCamera(CameraManager cm) {
        try {
            for (String id : cm.getCameraIdList()) {
                CameraCharacteristics c = cm.getCameraCharacteristics(id);
                Integer facing = c.get(CameraCharacteristics.LENS_FACING);
                if (Boolean.TRUE.equals(c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))
                        && facing != null && facing == CameraCharacteristics.LENS_FACING_BACK) {
                    return id;
                }
            }
        } catch (CameraAccessException e) {
            Log.w(Constants.TAG, "can't list cameras", e);
        }
        return null;
    }
}
