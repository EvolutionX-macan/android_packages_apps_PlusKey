/*
 * SPDX-FileCopyrightText: 2026 AxionOS-macan
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oplus.pluskey.ui;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.oplus.pluskey.Constants;
import com.oplus.pluskey.R;
import com.oplus.pluskey.Settings;
import com.oplus.pluskey.actions.Actions;
import com.oplus.pluskey.actions.CameraAction;
import com.oplus.pluskey.actions.Feedback;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * Plus Key settings, laid out like the stock "Shortcut button" page: a ring in
 * the colour of the focused action, a row of actions to scroll through, and a
 * button that assigns the focused action to the press or press-and-hold.
 */
public class PlusKeyActivity extends AppCompatActivity {
    private static final String STATE_HOLD = "hold";
    private static final String STATE_FOCUSED = "focused";

    private static WeakReference<PlusKeyActivity> sResumed = new WeakReference<>(null);

    private final RingView.Ring mRing = new RingView.Ring();
    private RingView mRingView;
    private View mRingContent;
    private ImageView mIcon;
    private TextView mTitle;
    private TextView mDesc;
    private TextView mChip;
    private Button mCta;
    private ActionCarousel mCarousel;
    private List<Actions.Item> mShown;

    private float mTitleSize;
    private boolean mLongPress;
    private int mFocused;
    private boolean mSetAfterPick;

    private ActivityResultLauncher<Intent> mAppPicker;

    /** Called by the receiver, so the page reacts when the key is pressed. */
    public static void notifyKeyPressed(boolean longPress) {
        PlusKeyActivity activity = sResumed.get();
        if (activity != null) activity.runOnUiThread(() -> activity.mRing.pulse(longPress));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_pluskey);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            // Same padding both sides: in landscape the camera cutout is on
            // one side only, and padding just that side pushes the page off centre.
            int side = Math.max(bars.left, bars.right);
            v.setPadding(side, bars.top, side, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() != R.id.menu_options) return false;
            new OptionsSheet(this).show();
            return true;
        });

        mRingView = findViewById(R.id.ring);
        mRingView.setRing(mRing);
        ((RingView) findViewById(R.id.ring_glow)).setRing(mRing);
        mRingContent = findViewById(R.id.ring_content);
        // Keep the text inside the ring whatever the screen size.
        mRingView.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int width = mRingView.innerWidth()
                    - Math.round(24 * getResources().getDisplayMetrics().density);
            ViewGroup.LayoutParams lp = mRingContent.getLayoutParams();
            if (width > 0 && lp.width != width) {
                lp.width = width;
                mRingContent.post(() -> {
                    mRingContent.setLayoutParams(lp);
                    fitTitle();
                });
            }
        });

        // With a large font the content can be taller than the ring's hole;
        // shrink it to fit rather than let it run over the ring.
        mRingContent.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            int room = mRingView.innerHeight();
            float scale = room > 0 && b - t > room ? (float) room / (b - t) : 1f;
            v.setScaleX(scale);
            v.setScaleY(scale);
        });

        mIcon = findViewById(R.id.action_icon);
        mTitle = findViewById(R.id.action_title);
        mTitleSize = mTitle.getTextSize();
        mTitle.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (r - l != or - ol) v.post(this::fitTitle);
        });
        mDesc = findViewById(R.id.action_desc);
        mChip = findViewById(R.id.app_chip);
        mChip.setOnClickListener(v -> pickApp(false));
        mCta = findViewById(R.id.cta);
        mCta.setOnClickListener(v -> assign());

        // Swipe across the ring to step through the actions, like the row below.
        GestureDetector swipe = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent e) {
                        return true;
                    }

                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                        if (Math.abs(vx) < Math.abs(vy) * 1.2f) return false;
                        step(vx < 0 ? 1 : -1);
                        return true;
                    }
                });
        findViewById(R.id.stage).setOnTouchListener((v, e) -> swipe.onTouchEvent(e));

        mShown = Actions.shown(this);
        mCarousel = new ActionCarousel(findViewById(R.id.carousel), mShown, id -> {
            if (id == mFocused) return;
            mFocused = id;
            bind(true);
        });

        mLongPress = savedInstanceState != null && savedInstanceState.getBoolean(STATE_HOLD);
        mFocused = savedInstanceState != null
                ? savedInstanceState.getInt(STATE_FOCUSED) : Settings.getAction(this, mLongPress);
        if (mCarousel.indexOf(mFocused) < 0) mFocused = Settings.getAction(this, mLongPress);

        MaterialButtonToggleGroup gesture = findViewById(R.id.gesture);
        gesture.check(mLongPress ? R.id.gesture_hold : R.id.gesture_press);
        gesture.addOnButtonCheckedListener((group, id, checked) -> {
            // Also called when the page restores its own state: not a change.
            if (!checked || (id == R.id.gesture_hold) == mLongPress) return;
            mLongPress = id == R.id.gesture_hold;
            Feedback.touchClick(this);
            mFocused = Settings.getAction(this, mLongPress);
            mCarousel.centerOn(mFocused, true);
            bind(true);
        });

        mAppPicker = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    boolean set = mSetAfterPick;
                    mSetAfterPick = false;
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                    String pkg = result.getData().getStringExtra(AppPickerActivity.EXTRA_PKG);
                    if (mFocused == Constants.ACTION_CAMERA) {
                        Settings.setCameraApp(this, pkg);
                    } else {
                        Settings.setOpenApp(this, pkg);
                    }
                    if (set) {
                        Settings.setAction(this, mLongPress, mFocused);
                        refreshActions();
                    }
                    bind(false);
                });

        mCarousel.centerOn(mFocused, false);
        bind(false);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean(STATE_HOLD, mLongPress);
        out.putInt(STATE_FOCUSED, mFocused);
    }

    @Override
    protected void onResume() {
        super.onResume();
        sResumed = new WeakReference<>(this);
        refreshActions();
        bind(false);
    }

    /**
     * Updates the row when an action's app was installed or removed while
     * away, such as the Google app for Circle to Search, or when a choice
     * that can't run any more was replaced.
     */
    private void refreshActions() {
        List<Actions.Item> shown = Actions.shown(this);
        if (shown.equals(mShown)) return;
        mShown = shown;
        mCarousel.setItems(shown);
        if (mCarousel.indexOf(mFocused) < 0) mFocused = Settings.getAction(this, mLongPress);
        mCarousel.centerOn(mFocused, false);
    }

    @Override
    protected void onPause() {
        if (sResumed.get() == this) sResumed.clear();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        mRing.stop();
        super.onDestroy();
    }

    /** Shows the focused action in the ring and the state of the button. */
    private void bind(boolean animate) {
        Actions.Item item = Actions.get(mFocused);

        int[] colors = new int[item.colors.length];
        for (int i = 0; i < colors.length; i++) colors[i] = getColor(item.colors[i]);
        mRing.setColors(colors, animate);

        mIcon.setImageResource(item.icon);
        mTitle.setText(item.label);
        fitTitle();

        String app = null;
        if (item.id == Constants.ACTION_CAMERA) {
            String pkg = Settings.getCameraApp(this);
            app = label(pkg != null ? pkg : CameraAction.defaultCamera(this, false));
            if (app == null) app = getString(R.string.action_camera);
            bindChip(pkg, pkg == null ? getString(R.string.default_camera) : label(pkg));
        } else if (item.id == Constants.ACTION_OPEN_APP) {
            String pkg = Settings.getOpenApp(this);
            app = label(pkg);
            bindChip(pkg, app != null ? app : getString(R.string.choose_app));
        } else {
            mChip.setVisibility(View.GONE);
        }

        if (item.id == Constants.ACTION_NONE) {
            mDesc.setText(mLongPress ? R.string.desc_none_hold : R.string.desc_none_press);
        } else {
            String does = item.id == Constants.ACTION_OPEN_APP && app == null
                    ? getString(R.string.action_open_app_pick)
                    : getString(item.does, app);
            mDesc.setText(getString(mLongPress ? R.string.desc_hold : R.string.desc_press, does));
        }

        boolean inUse = Settings.getAction(this, mLongPress) == mFocused;
        mCta.setText(inUse ? R.string.in_use : R.string.set);
        mCta.setEnabled(!inUse);
    }

    /**
     * Shrinks the title until its longest word fits on one line, so a large
     * font size wraps between words ("Sound & / vibration") and never inside one.
     */
    private void fitTitle() {
        // The title's own width once laid out (narrower in landscape, where
        // the icon sits beside it), else the width the ring allows.
        int width = mTitle.getWidth() > 0
                ? mTitle.getWidth() : mRingContent.getLayoutParams().width;
        if (width <= 0) return;
        float min = 14 * getResources().getDisplayMetrics().scaledDensity;
        android.text.TextPaint paint = new android.text.TextPaint(mTitle.getPaint());
        float size = mTitleSize;
        String[] words = mTitle.getText().toString().split("\\s+");
        while (size > min) {
            paint.setTextSize(size);
            float widest = 0;
            for (String w : words) widest = Math.max(widest, paint.measureText(w));
            if (widest <= width) break;
            size -= getResources().getDisplayMetrics().density;
        }
        mTitle.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, Math.max(size, min));
    }

    /**
     * The chip is one TextView with the app icon and the unfold arrow as
     * compound drawables, so a long name is shortened but never pushes the
     * arrow out, and the whole chip stays centred.
     */
    private void bindChip(String pkg, CharSequence text) {
        mChip.setVisibility(View.VISIBLE);
        mChip.setText(text);
        // Never wider than the ring's content, minus its own margins.
        mChip.setMaxWidth(Math.max(0, mRingContent.getLayoutParams().width));
        int size = Math.round(20 * getResources().getDisplayMetrics().density);
        Drawable icon = null;
        if (pkg != null) {
            try {
                icon = getPackageManager().getApplicationIcon(pkg);
                icon.setBounds(0, 0, size, size);
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        int arrowSize = Math.round(16 * getResources().getDisplayMetrics().density);
        Drawable arrow = getDrawable(R.drawable.ic_unfold);
        arrow.setBounds(0, 0, arrowSize, arrowSize);
        mChip.setCompoundDrawablesRelative(icon, null, arrow, null);
    }

    private String label(String pkg) {
        if (pkg == null) return null;
        try {
            PackageManager pm = getPackageManager();
            return pm.getApplicationInfo(pkg, 0).loadLabel(pm).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    /** Moves the focus one action along; the content slides the same way. */
    private void step(int dir) {
        int index = mCarousel.indexOf(mFocused) + dir;
        if (index < 0 || index >= mCarousel.size()) return;
        mFocused = mCarousel.idAt(index);
        Feedback.touchTick(this);
        mCarousel.centerOn(mFocused, true);
        float shift = 48 * getResources().getDisplayMetrics().density * dir;
        mRingContent.animate().cancel();
        mRingContent.setTranslationX(shift);
        mRingContent.setAlpha(0f);
        mRingContent.animate().translationX(0f).alpha(1f).setDuration(220).start();
        bind(true);
    }

    private void assign() {
        if (mFocused == Constants.ACTION_OPEN_APP && Settings.getOpenApp(this) == null) {
            pickApp(true);
            return;
        }
        Settings.setAction(this, mLongPress, mFocused);
        refreshActions();
        Feedback.touchClick(this);
        mRing.pulse(mLongPress);
        bind(false);
    }

    /** Opens the app picker for the focused action; {@code thenSet} also assigns it. */
    private void pickApp(boolean thenSet) {
        boolean camera = mFocused == Constants.ACTION_CAMERA;
        mSetAfterPick = thenSet;
        mAppPicker.launch(new Intent(this, AppPickerActivity.class)
                .putExtra(AppPickerActivity.EXTRA_CAMERA, camera)
                .putExtra(AppPickerActivity.EXTRA_PKG,
                        camera ? Settings.getCameraApp(this) : Settings.getOpenApp(this)));
    }
}
