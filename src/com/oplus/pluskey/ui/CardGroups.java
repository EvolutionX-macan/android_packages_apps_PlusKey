/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.ui;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.shape.ShapeAppearanceModel;
import com.oplus.pluskey.R;

/** Rounds a run of cards as one group: large outer corners, small inner ones. */
final class CardGroups {
    private CardGroups() {}

    static void apply(MaterialCardView... cards) {
        for (int i = 0; i < cards.length; i++) {
            apply(cards[i], i == 0, i == cards.length - 1);
        }
    }

    static void apply(MaterialCardView card, boolean first, boolean last) {
        float large = card.getResources().getDimension(R.dimen.corner_large);
        float small = card.getResources().getDimension(R.dimen.corner_small);
        card.setShapeAppearanceModel(ShapeAppearanceModel.builder()
                .setTopLeftCornerSize(first ? large : small)
                .setTopRightCornerSize(first ? large : small)
                .setBottomLeftCornerSize(last ? large : small)
                .setBottomRightCornerSize(last ? large : small)
                .build());
    }
}
