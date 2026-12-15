/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey;

public final class Constants {
    private Constants() {}

    public static final String TAG = "PlusKey";

    // Broadcasts sent by PhoneWindowManager (PlusKeyController).
    public static final String ACTION_SHORT_PRESS = "com.oplus.pluskey.SHORT_PRESS";
    public static final String ACTION_LONG_PRESS = "com.oplus.pluskey.LONG_PRESS";
    /** Whether the screen was on when the key went down. */
    public static final String EXTRA_INTERACTIVE = "interactive";

    // Action ids, persisted as int in Settings.System. Never renumber.
    public static final int ACTION_NONE = 0;
    public static final int ACTION_SOUND_MODE = 1;
    public static final int ACTION_DND = 2;
    public static final int ACTION_CAMERA = 3;
    public static final int ACTION_FLASHLIGHT = 4;
    public static final int ACTION_SCREENSHOT = 5;
    public static final int ACTION_RECORDER = 6;
    public static final int ACTION_TRANSLATE = 7;
    public static final int ACTION_OPEN_APP = 8;
    public static final int ACTION_CIRCLE_TO_SEARCH = 9;
    public static final int ACTION_ASSISTANT = 10;
    public static final int ACTION_MEDIA = 11;

    public static final int DEFAULT_SHORT_ACTION = ACTION_SOUND_MODE;
    public static final int DEFAULT_LONG_ACTION = ACTION_FLASHLIGHT;

    // Settings.System keys.
    public static final String KEY_SHORT_ACTION = "pluskey_short_action";
    public static final String KEY_LONG_ACTION = "pluskey_action";
    public static final String KEY_SHORT_SCREEN_ON_ONLY = "pluskey_short_screen_on_only";
    public static final String KEY_CAMERA_APP = "pluskey_camera_app_pkg";
    public static final String KEY_OPEN_APP = "pluskey_open_app_pkg";
}
