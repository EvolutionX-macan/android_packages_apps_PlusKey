/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.actions;

import android.content.Context;

import com.oplus.pluskey.Constants;
import com.oplus.pluskey.R;
import com.oplus.pluskey.Settings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

/** Every action the Plus Key offers, in the order the picker shows them. */
public final class Actions {
    private Actions() {}

    public static final class Item {
        public final int id;
        public final int label;
        /** What it does, completing "Press to …" (may take the app name as %1$s). */
        public final int does;
        public final int icon;
        /** Ring colours; more than one makes a rotating gradient. */
        public final int[] colors;
        /** Whether the action opens an app the user picks. */
        public final boolean hasApp;
        final Supplier<Action> factory;

        Item(int id, int label, int does, int icon, int[] colors, boolean hasApp,
                Supplier<Action> factory) {
            this.id = id;
            this.label = label;
            this.does = does;
            this.icon = icon;
            this.colors = colors;
            this.hasApp = hasApp;
            this.factory = factory;
        }
    }

    private static int[] c(int... colors) {
        return colors;
    }

    private static final Item NONE = new Item(Constants.ACTION_NONE, R.string.action_none, 0,
            R.drawable.ic_noaction, c(R.color.ring_none), false,
            () -> (SimpleAction) ctx -> {});

    public static final List<Item> ALL = Arrays.asList(
            new Item(Constants.ACTION_SOUND_MODE, R.string.action_sound_mode,
                    R.string.action_sound_mode_does, R.drawable.ic_bell,
                    c(R.color.ring_sound), false, SoundModeAction::new),
            new Item(Constants.ACTION_DND, R.string.action_dnd,
                    R.string.action_dnd_does, R.drawable.ic_dnd,
                    c(R.color.ring_dnd), false, DndAction::new),
            new Item(Constants.ACTION_CAMERA, R.string.action_camera,
                    R.string.action_camera_does, R.drawable.ic_camera,
                    c(R.color.ring_camera), true, CameraAction::new),
            new Item(Constants.ACTION_FLASHLIGHT, R.string.action_flashlight,
                    R.string.action_flashlight_does, R.drawable.ic_flashlight,
                    c(R.color.ring_flashlight), false, FlashlightAction::new),
            new Item(Constants.ACTION_SCREENSHOT, R.string.action_screenshot,
                    R.string.action_screenshot_does, R.drawable.ic_screenshot,
                    c(R.color.ring_screenshot), false, ScreenshotAction::new),
            new Item(Constants.ACTION_CIRCLE_TO_SEARCH, R.string.action_circle_to_search,
                    R.string.action_circle_to_search_does, R.drawable.ic_circle_search,
                    c(R.color.ring_cts_1, R.color.ring_cts_2, R.color.ring_cts_3,
                            R.color.ring_cts_4), false, CircleToSearchAction::new),
            new Item(Constants.ACTION_ASSISTANT, R.string.action_assistant,
                    R.string.action_assistant_does, R.drawable.ic_assistant,
                    c(R.color.ring_assistant_1, R.color.ring_assistant_2,
                            R.color.ring_assistant_3), false, AssistantAction::new),
            new Item(Constants.ACTION_MEDIA, R.string.action_media,
                    R.string.action_media_does, R.drawable.ic_media,
                    c(R.color.ring_media), false, MediaAction::new),
            new Item(Constants.ACTION_RECORDER, R.string.action_recorder,
                    R.string.action_recorder_does, R.drawable.ic_recorder,
                    c(R.color.ring_recorder), false, RecorderAction::new),
            new Item(Constants.ACTION_TRANSLATE, R.string.action_translate,
                    R.string.action_translate_does, R.drawable.ic_translate,
                    c(R.color.ring_translate), false, TranslateAction::new),
            new Item(Constants.ACTION_OPEN_APP, R.string.action_open_app,
                    R.string.action_open_app_does, R.drawable.ic_open_app,
                    c(R.color.ring_open_app), true, OpenAppAction::new),
            NONE);

    /** The action with this id, or No action for an unknown id. */
    public static Item get(int id) {
        for (Item item : ALL) {
            if (item.id == id) return item;
        }
        return NONE;
    }

    public static int indexOf(int id) {
        return ALL.indexOf(get(id));
    }

    /**
     * Whether the action can run here. Circle to Search, Assistant and
     * Translate need apps that vanilla builds don't have, such as the Google
     * app, or for Translate an app store to install it from.
     */
    public static boolean isAvailable(Context ctx, int id) {
        switch (id) {
            case Constants.ACTION_CIRCLE_TO_SEARCH:
                return CircleToSearchAction.isAvailable(ctx);
            case Constants.ACTION_ASSISTANT:
                return AssistantAction.isAvailable(ctx);
            case Constants.ACTION_TRANSLATE:
                return TranslateAction.isAvailable(ctx);
            default:
                return true;
        }
    }

    /**
     * The actions the picker shows: those that can run, and the ones the key
     * is set to even if they can't, so the page always shows what it does.
     */
    public static List<Item> shown(Context ctx) {
        int press = Settings.getAction(ctx, false);
        int hold = Settings.getAction(ctx, true);
        List<Item> items = new ArrayList<>();
        for (Item item : ALL) {
            if (item.id == press || item.id == hold || isAvailable(ctx, item.id)) {
                items.add(item);
            }
        }
        return items;
    }
}
