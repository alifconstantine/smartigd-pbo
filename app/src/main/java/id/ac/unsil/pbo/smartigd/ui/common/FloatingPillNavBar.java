package id.ac.unsil.pbo.smartigd.ui.common;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import id.ac.unsil.pbo.smartigd.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Floating Material 3 Expressive Pill Navigation Bar (Cal.com nav-pill-group style).
 * Menampilkan indikator pil meluncur mulus dan bouncy (OvershootInterpolator) antar tab.
 */
public class FloatingPillNavBar extends FrameLayout {

    public static final class TabItem {
        public final int id;
        public final String label;
        @DrawableRes
        public final int iconRes;

        public TabItem(int id, String label, @DrawableRes int iconRes) {
            this.id = id;
            this.label = label;
            this.iconRes = iconRes;
        }
    }

    public interface OnTabSelectedListener {
        void onTabSelected(int tabId, int index);
    }

    private final View activePill;
    private final LinearLayout tabContainer;
    private final List<TabItem> items = new ArrayList<>();
    private final List<LinearLayout> tabViews = new ArrayList<>();
    private final List<ImageView> iconViews = new ArrayList<>();
    private final List<TextView> labelViews = new ArrayList<>();
    private OnTabSelectedListener listener;
    private int selectedIndex = 0;

    public FloatingPillNavBar(Context context) {
        this(context, null);
    }

    public FloatingPillNavBar(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FloatingPillNavBar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setBackgroundResource(R.drawable.bg_pill_dock);
        int pad = dp(6);
        setPadding(pad, pad, pad, pad);
        setElevation(dp(6));
        setClipChildren(false);
        setClipToPadding(false);

        activePill = new View(context);
        activePill.setBackgroundResource(R.drawable.bg_pill_active);
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(0, dp(46));
        pillLp.gravity = Gravity.CENTER_VERTICAL | Gravity.START;
        activePill.setLayoutParams(pillLp);
        addView(activePill);

        tabContainer = new LinearLayout(context);
        tabContainer.setOrientation(LinearLayout.HORIZONTAL);
        tabContainer.setGravity(Gravity.CENTER_VERTICAL);
        tabContainer.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46)));
        addView(tabContainer);
    }

    public void setTabs(List<TabItem> tabItems, OnTabSelectedListener listener) {
        this.items.clear();
        this.items.addAll(tabItems);
        this.listener = listener;
        this.tabViews.clear();
        this.iconViews.clear();
        this.labelViews.clear();
        this.tabContainer.removeAllViews();

        for (int i = 0; i < items.size(); i++) {
            final int index = i;
            TabItem item = items.get(i);

            LinearLayout tab = new LinearLayout(getContext());
            tab.setOrientation(LinearLayout.HORIZONTAL);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(10), dp(8), dp(10), dp(8));
            tab.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            tab.setClickable(true);
            tab.setFocusable(true);

            ImageView iv = new ImageView(getContext());
            iv.setImageResource(item.iconRes);
            LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(18), dp(18));
            iv.setLayoutParams(ivLp);
            tab.addView(iv);

            TextView tv = new TextView(getContext());
            tv.setText(item.label);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, items.size() >= 4 ? 11.5f : 13f);
            tv.setTypeface(null, android.graphics.Typeface.BOLD);
            tv.setMaxLines(1);
            LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tvLp.setMarginStart(dp(6));
            tv.setLayoutParams(tvLp);
            tab.addView(tv);

            tab.setOnClickListener(v -> selectTab(index, true));

            tabViews.add(tab);
            iconViews.add(iv);
            labelViews.add(tv);
            tabContainer.addView(tab);
        }

        selectedIndex = 0;
        updateTabStyles();
        post(() -> moveIndicator(0, false));
    }

    public void selectTabById(int tabId, boolean animate) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id == tabId) {
                selectTab(i, animate);
                return;
            }
        }
    }

    private void selectTab(int index, boolean animate) {
        if (index < 0 || index >= items.size()) return;
        boolean changed = index != selectedIndex;
        selectedIndex = index;
        updateTabStyles();
        moveIndicator(index, animate);

        // Micro bouncy spring on selected tab content
        if (animate) {
            LinearLayout activeTab = tabViews.get(index);
            AnimatorSet bounce = new AnimatorSet();
            ObjectAnimator sx = ObjectAnimator.ofFloat(activeTab, View.SCALE_X, 0.90f, 1.0f);
            ObjectAnimator sy = ObjectAnimator.ofFloat(activeTab, View.SCALE_Y, 0.90f, 1.0f);
            bounce.playTogether(sx, sy);
            bounce.setDuration(280);
            bounce.setInterpolator(new OvershootInterpolator(1.8f));
            bounce.start();
        }

        if (listener != null && (changed || !animate)) {
            listener.onTabSelected(items.get(index).id, index);
        }
    }

    private void updateTabStyles() {
        int activeColor = ContextCompat.getColor(getContext(), R.color.color_on_primary);
        int inactiveColor = ContextCompat.getColor(getContext(), R.color.color_text_secondary);

        for (int i = 0; i < items.size(); i++) {
            boolean active = (i == selectedIndex);
            int tint = active ? activeColor : inactiveColor;
            iconViews.get(i).setImageTintList(ColorStateList.valueOf(tint));
            labelViews.get(i).setTextColor(tint);
            // Untuk 4 tab, tampilkan label penuh pada tab aktif agar tidak sesak dan tetap rapi
            if (items.size() >= 4) {
                labelViews.get(i).setVisibility(active ? View.VISIBLE : View.GONE);
            } else {
                labelViews.get(i).setVisibility(View.VISIBLE);
            }
        }
    }

    private void moveIndicator(int index, boolean animate) {
        if (index < 0 || index >= tabViews.size()) return;
        View target = tabViews.get(index);
        if (target.getWidth() == 0) {
            post(() -> moveIndicator(index, animate));
            return;
        }
        float targetX = target.getX();
        int targetWidth = target.getWidth();

        if (!animate || activePill.getWidth() == 0) {
            ViewGroup.LayoutParams lp = activePill.getLayoutParams();
            lp.width = targetWidth;
            activePill.setLayoutParams(lp);
            activePill.setTranslationX(targetX);
            return;
        }

        ObjectAnimator moveX = ObjectAnimator.ofFloat(activePill, View.TRANSLATION_X, activePill.getTranslationX(), targetX);
        moveX.setDuration(320);
        moveX.setInterpolator(new OvershootInterpolator(1.15f));
        moveX.start();

        ValueAnimator widthAnim = ValueAnimator.ofInt(activePill.getWidth(), targetWidth);
        widthAnim.setDuration(260);
        widthAnim.setInterpolator(new DecelerateInterpolator());
        widthAnim.addUpdateListener(anim -> {
            ViewGroup.LayoutParams lp = activePill.getLayoutParams();
            lp.width = (int) anim.getAnimatedValue();
            activePill.setLayoutParams(lp);
        });
        widthAnim.start();
    }

    /**
     * Animasi perpindahan konten antar tab (smooth crossfade + slide ringan ala Material 3).
     */
    public static void animateTabSwitch(View showView, View... hideViews) {
        for (View v : hideViews) {
            if (v != null && v != showView) {
                v.animate().cancel();
                v.setVisibility(View.GONE);
            }
        }
        if (showView != null) {
            showView.animate().cancel();
            showView.setAlpha(0f);
            showView.setTranslationY(14f);
            showView.setVisibility(View.VISIBLE);
            showView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(220)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
