/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;


import android.content.Context;
import android.hardware.input.InputManager;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;

/** Takes a screenshot through the same path as the screenshot key. */
class ScreenshotAction implements SimpleAction {
    @Override
    public void run(Context ctx) {
        InputManager im = ctx.getSystemService(InputManager.class);
        long now = SystemClock.uptimeMillis();
        KeyEvent down = new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SYSRQ,
                0, 0, KeyCharacterMap.VIRTUAL_KEYBOARD, 0, KeyEvent.FLAG_FROM_SYSTEM,
                InputDevice.SOURCE_KEYBOARD);
        im.injectInputEvent(down, InputManager.INJECT_INPUT_EVENT_MODE_ASYNC);
        im.injectInputEvent(KeyEvent.changeAction(down, KeyEvent.ACTION_UP),
                InputManager.INJECT_INPUT_EVENT_MODE_ASYNC);
    }
}
