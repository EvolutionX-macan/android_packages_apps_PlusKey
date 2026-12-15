/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RadioButton;
import android.widget.TextView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.oplus.pluskey.R;
import com.oplus.pluskey.Settings;

import java.util.function.Consumer;

/** The options behind the toolbar button: the camera shutter and what a press does with the screen off. */
final class OptionsSheet extends BottomSheetDialog {

    private final MaterialCardView[] mChoices = new MaterialCardView[3];

    OptionsSheet(Context ctx) {
        super(ctx);
        View content = LayoutInflater.from(ctx).inflate(R.layout.sheet_options, null);
        CardGroups.apply(
                bind(content, R.id.option_shutter, R.string.option_camera_shutter,
                        R.string.option_camera_shutter_summary, Settings.isCameraShutter(ctx),
                        on -> Settings.setCameraShutter(ctx, on)));

        // Index = Settings.SCREEN_OFF_* value.
        int[] ids = { R.id.screen_off_wake, R.id.screen_off_run, R.id.screen_off_nothing };
        int[] titles = { R.string.screen_off_wake, R.string.screen_off_run,
                R.string.screen_off_nothing };
        for (int i = 0; i < ids.length; i++) {
            final int choice = i;
            mChoices[i] = content.findViewById(ids[i]);
            ((TextView) mChoices[i].findViewById(R.id.choice_title)).setText(titles[i]);
            mChoices[i].setOnClickListener(v -> {
                Settings.setScreenOffPress(ctx, choice);
                check(choice);
            });
        }
        CardGroups.apply(mChoices);
        check(Settings.getScreenOffPress(ctx));

        setContentView(content);
        getBehavior().setMaxWidth(
                ctx.getResources().getDimensionPixelSize(R.dimen.sheet_max_width));
        getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        getBehavior().setSkipCollapsed(true);
    }

    private void check(int choice) {
        for (int i = 0; i < mChoices.length; i++) {
            ((RadioButton) mChoices[i].findViewById(R.id.choice_radio)).setChecked(i == choice);
        }
    }

    private static MaterialCardView bind(View root, int id, int title, int summary,
            boolean checked, Consumer<Boolean> onChange) {
        MaterialCardView card = root.findViewById(id);
        ((TextView) card.findViewById(R.id.switch_title)).setText(title);
        ((TextView) card.findViewById(R.id.switch_summary)).setText(summary);
        MaterialSwitch toggle = card.findViewById(R.id.switch_widget);
        toggle.setChecked(checked);
        card.setOnClickListener(v -> {
            toggle.toggle();
            onChange.accept(toggle.isChecked());
        });
        return card;
    }
}
