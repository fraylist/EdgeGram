package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Environment;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.EdgeConfig;
import org.telegram.messenger.EdgeYearReview;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.LayoutHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Calendar;

/** The year-in-review story: five slides, progress segments, tap and hold to navigate. */
public class EdgeYearStoryActivity extends BaseFragment {

    private static final long SLIDE_MS = 8000L;
    private static final int ACCENT = 0xff6ab2f2;

    private FrameLayout root;
    private FrameLayout slideHost;
    private LinearLayout progressRow;
    private final ArrayList<View> slides = new ArrayList<>();
    private final ArrayList<LinearLayout> segments = new ArrayList<>();

    private EdgeYearReview.Stats stats;
    private int index;
    private boolean paused;
    private boolean isDown;
    private float downX, downY, lastY;
    private long downTime, slideStartedAt;
    private boolean moved;

    private final Runnable tick = this::onTick;

    @Override
    public View createView(Context context) {
        actionBar.setVisibility(View.GONE);
        if (getParentActivity() != null) {
            try {
                getParentActivity().getWindow().setStatusBarColor(0xff16222f);
            } catch (Throwable ignore) {
            }
        }
        fragmentView = new FrameLayout(context);
        root = (FrameLayout) fragmentView;
        root.setBackgroundColor(0xff0d141d);

        final LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        root.addView(column, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        progressRow = new LinearLayout(context);
        progressRow.setOrientation(LinearLayout.HORIZONTAL);
        column.addView(progressRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, dp(3), 14, 14, 14, 0));

        slideHost = new FrameLayout(context);
        column.addView(slideHost, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 0, 1f));

        EdgeYearReview.load(currentAccount, s -> {
            if (fragmentView == null) {
                return;
            }
            stats = s;
            buildSlides(context);
            showSlide(0, false);
        });

        root.setOnTouchListener(this::onTouch);
        // the bar keeps its slot but is painted as part of the story: no separate strip
        actionBar.setVisibility(View.VISIBLE);
        actionBar.setBackgroundColor(0xff16222f);
        actionBar.setTitle(null);
        actionBar.setSubtitle(null);
        root.post(() -> {
            if (fragmentView != null) {
                fragmentView.requestLayout();
            }
        });
        return root;
    }

    private void buildSlides(Context context) {
        slides.clear();
        slideHost.removeAllViews();
        slides.add(buildIntro(context));
        slides.add(buildMessages(context));
        slides.add(buildMedia(context));
        slides.add(buildDays(context));
        slides.add(buildPeople(context));
        for (View v : slides) {
            v.setVisibility(View.GONE);
            slideHost.addView(v, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
        }
        buildProgress(context);
    }

    private void buildProgress(Context context) {
        progressRow.removeAllViews();
        segments.clear();
        for (int i = 0; i < slides.size(); i++) {
            final LinearLayout holder = new LinearLayout(context);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(2));
            bg.setColor(0x38ffffff);
            holder.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(3), 1f);
            lp.rightMargin = i == slides.size() - 1 ? 0 : dp(4);
            progressRow.addView(holder, lp);
            segments.add(holder);
        }
    }

    // ---------- slides ----------

    private LinearLayout baseColumn(Context context, int gradientTop) {
        final LinearLayout col = new LinearLayout(context);
        col.setOrientation(LinearLayout.VERTICAL);
        final int bg = 0xff0d141d;
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{gradientTop, bg});
        col.setBackground(g);
        col.setPadding(dp(24), dp(22), dp(24), dp(24));
        col.setGravity(Gravity.CENTER_VERTICAL);
        return col;
    }

    private TextView kicker(Context context, String text, int color) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        tv.setLetterSpacing(0.08f);
        tv.setTextColor(color);
        tv.setText(tv.getText().toString().toUpperCase());
        return tv;
    }

    private TextView big(Context context, String text, float size, int color) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        tv.setTextColor(color);
        tv.setTypeface(AndroidUtilities.bold());
        return tv;
    }

    private TextView line(Context context, String text, float size, int color) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        tv.setTextColor(color);
        tv.setLineSpacing(dp(2), 1f);
        return tv;
    }

    private LinearLayout tile(Context context, String value, String label) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x0fffffff);
        bg.setCornerRadius(dp(14));
        box.setBackground(bg);
        box.setPadding(dp(12), dp(10), dp(12), dp(10));
        box.addView(big(context, value, 17, 0xffe9edf2));
        box.addView(line(context, label, 10.5f, 0xff7f8fa2));
        return box;
    }

    private View buildIntro(Context context) {
        LinearLayout col = baseColumn(context, 0xff16222f);

        TextView badge = line(context, "2026 · " + EdgeConfig.tr("your year", "личные итоги"), 11, 0xff9fc9ee);
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(dp(99));
        pill.setColor(0x296ab2f2);
        badge.setBackground(pill);
        badge.setPadding(dp(11), dp(5), dp(11), dp(5));
        col.addView(badge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        final TextView year = big(context, String.valueOf(Calendar.getInstance().get(Calendar.YEAR)), 72, 0xffffffff);
        col.addView(year, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 16, 0, 0));

        col.addView(big(context, EdgeConfig.tr("My year\nin EdgeGram", "Мой год\nв EdgeGram"), 22, 0xffe9edf2),
                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 10, 0, 0));

        col.addView(line(context, EdgeConfig.tr("Your numbers, counted on this phone only.",
                        "Твои цифры. Посчитано на этом телефоне и никуда не отправлено."), 11.5f, 0xff8ea0b4),
                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));

        final LinearLayout who = new LinearLayout(context);
        who.setOrientation(LinearLayout.HORIZONTAL);
        who.setGravity(Gravity.CENTER_VERTICAL);
        TextView ava = big(context, "E", 15, 0xff0e1620);
        ava.setGravity(Gravity.CENTER);
        GradientDrawable avaBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xff6ab2f2, 0xff8a7bf0});
        avaBg.setShape(GradientDrawable.OVAL);
        ava.setBackground(avaBg);
        who.addView(ava, LayoutHelper.createLinear(36, 36));

        LinearLayout names = new LinearLayout(context);
        names.setOrientation(LinearLayout.VERTICAL);
        names.addView(line(context, EdgeConfig.tr("This is your year", "Это твой год"), 12.5f, 0xffe9edf2));
        final TextView days = line(context, "", 10, 0xff8ea0b4);
        names.addView(days);
        who.addView(names, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 10, 0, 0, 0));
        col.addView(who, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 22, 0, 0));

        col.setTag(days);
        final TextView daysRef = days;
        daysRef.setText(EdgeConfig.tr("counting days\u2026", "считаем дни\u2026"));
        AndroidUtilities.runOnUIThread(() -> {
            if (stats != null) {
                daysRef.setText(EdgeConfig.tr(stats.daysTogether + " days with EdgeGram", stats.daysTogether + " дней с EdgeGram"));
            }
        }, 400);
        return col;
    }

    private View buildMessages(Context context) {
        LinearLayout col = baseColumn(context, 0xff16222f);
        col.addView(kicker(context, EdgeConfig.tr("messages", "сообщения"), 0xff8ea0b4));

        final TextView total = big(context, "0", 52, 0xffffffff);
        col.addView(total, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 6, 0, 0));
        col.addView(line(context, EdgeConfig.tr("messages this year", "сообщений за год"), 12.5f, 0xff93a3b6),
                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 6, 0, 0));

        LinearLayout row1 = new LinearLayout(context);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        final LinearLayout sent = tile(context, "0", EdgeConfig.tr("sent", "отправлено"));
        final LinearLayout got = tile(context, "0", EdgeConfig.tr("received", "получено"));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LayoutHelper.WRAP_CONTENT, 1f);
        lp.rightMargin = dp(8);
        row1.addView(sent, lp);
        row1.addView(got, new LinearLayout.LayoutParams(0, LayoutHelper.WRAP_CONTENT, 1f));
        col.addView(row1, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 14, 0, 0));

        if (stats != null) {
            animateCounter(total, 0, stats.messagesTotal, 1200);
            animateCounter((TextView) sent.getChildAt(0), 0, stats.messagesOut, 1200);
            animateCounter((TextView) got.getChildAt(0), 0, stats.messagesIn, 1200);
        }
        return col;
    }

    private View buildMedia(Context context) {
        LinearLayout col = baseColumn(context, 0xff16222f);
        col.addView(kicker(context, EdgeConfig.tr("gigabytes", "гигабайты"), 0xff8ea0b4));

        final long bytes = stats == null ? 0 : stats.mediaBytes();
        col.addView(big(context, EdgeYearReview.formatSize(bytes), 34, 0xff9fd0ff),
                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));
        col.addView(line(context, EdgeConfig.tr("media stored on this phone", "медиа на этом телефоне"), 11.5f, 0xff8ea0b4),
                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 0));

        final LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable barBg = new GradientDrawable();
        barBg.setCornerRadius(dp(4));
        barBg.setColor(0x14ffffff);
        bar.setBackground(barBg);
        col.addView(bar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 8, 0, 12, 0, 0));

        final LinearLayout legend = new LinearLayout(context);
        legend.setOrientation(LinearLayout.HORIZONTAL);
        legend.setPadding(0, dp(9), 0, 0);
        col.addView(legend, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        if (stats != null && bytes > 0) {
            addBarPart(context, bar, legend, stats.photoBytes, bytes, 0xff6ab2f2,
                    EdgeConfig.tr("photos ", "фото ") + EdgeYearReview.formatSize(stats.photoBytes));
            addBarPart(context, bar, legend, stats.videoBytes, bytes, 0xff8a7bf0,
                    EdgeConfig.tr("video ", "видео ") + EdgeYearReview.formatSize(stats.videoBytes));
            addBarPart(context, bar, legend, stats.fileBytes, bytes, 0xff5f7d9c,
                    EdgeConfig.tr("files ", "файлы ") + EdgeYearReview.formatSize(stats.fileBytes));
        }

        LinearLayout mini = new LinearLayout(context);
        mini.setOrientation(LinearLayout.HORIZONTAL);
        final String chats = stats == null ? "—" : String.valueOf(stats.chats);
        final String hour = stats == null || stats.favouriteHour < 0 ? "—" : String.format("%02d:00", stats.favouriteHour);
        final LinearLayout t1 = tile(context, chats, EdgeConfig.tr("chats this year", "чатов за год"));
        final LinearLayout t2 = tile(context, hour, EdgeConfig.tr("favourite hour", "любимый час"));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, LayoutHelper.WRAP_CONTENT, 1f);
        lp1.rightMargin = dp(8);
        mini.addView(t1, lp1);
        mini.addView(t2, new LinearLayout.LayoutParams(0, LayoutHelper.WRAP_CONTENT, 1f));
        col.addView(mini, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 14, 0, 0));
        return col;
    }

    private void addBarPart(Context context, LinearLayout bar, LinearLayout legendParent, long part, long total, int color, String label) {
        if (part <= 0) {
            return;
        }
        View v = new View(context);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(4));
        bg.setColor(color);
        v.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LayoutHelper.MATCH_PARENT, Math.max(1f, part));
        bar.addView(v, lp);

        LinearLayout item = new LinearLayout(context);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(context);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(color);
        dot.setBackground(dotBg);
        item.addView(dot, LayoutHelper.createLinear(6, 6));
        item.addView(line(context, label, 10, 0xff8ea0b4), LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 4, 0, 0, 0));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT);
        ilp.rightMargin = dp(9);
        legendParent.addView(item, ilp);
    }

    private View buildDays(Context context) {
        LinearLayout col = baseColumn(context, 0xff16222f);
        col.addView(kicker(context, EdgeConfig.tr("most active day", "самый активный день"), 0xff8ea0b4));

        String day = stats == null || stats.mostActiveDay == null ? "—" : stats.mostActiveDay;
        col.addView(big(context, day, 40, 0xffffffff), LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));

        final long longest = stats == null ? 0 : stats.longestMessage;
        final String hour = stats == null || stats.favouriteHour < 0 ? "—" : String.format("%02d:00", stats.favouriteHour);
        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.addView(row(context, EdgeConfig.tr("Favourite hour", "Любимый час"), hour));
        rows.addView(row(context, EdgeConfig.tr("Longest message", "Самое длинное сообщение"), longest + " " + EdgeConfig.tr("chars", "симв.")));
        rows.addView(row(context, EdgeConfig.tr("Messages this year", "Сообщений за год"), stats == null ? "—" : String.valueOf(stats.messagesTotal)));
        col.addView(rows, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 18, 0, 0));
        return col;
    }

    private LinearLayout row(Context context, String key, String value) {
        LinearLayout r = new LinearLayout(context);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.addView(line(context, key, 12, 0xff94a3b5), LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        r.addView(line(context, value, 12.5f, 0xffe9edf2), LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        r.setPadding(0, dp(9), 0, dp(9));
        return r;
    }

    private View buildPeople(Context context) {
        LinearLayout col = baseColumn(context, 0xff16222f);
        col.addView(kicker(context, EdgeConfig.tr("person of the year", "главный человек года"), 0xffb9a3d6));

        final LinearLayout fav = new LinearLayout(context);
        fav.setOrientation(LinearLayout.HORIZONTAL);
        fav.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable favBg = new GradientDrawable();
        favBg.setColor(0x0fffffff);
        favBg.setCornerRadius(dp(15));
        fav.setBackground(favBg);
        fav.setPadding(dp(11), dp(11), dp(11), dp(11));

        TextView heart = big(context, "\u2764", 17, 0xffffffff);
        heart.setGravity(Gravity.CENTER);
        GradientDrawable heartBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xffef7ba0, 0xffc95d86});
        heartBg.setShape(GradientDrawable.OVAL);
        heart.setBackground(heartBg);
        fav.addView(heart, LayoutHelper.createLinear(42, 42));

        LinearLayout names = new LinearLayout(context);
        names.setOrientation(LinearLayout.VERTICAL);
        names.addView(line(context, stats != null && stats.topChatTitle != null ? stats.topChatTitle
                : EdgeConfig.tr("No chats yet", "Пока нет чатов"), 14, 0xffe9edf2));
        names.addView(line(context, stats == null ? "" : stats.topChatMessages + " " + EdgeConfig.tr("messages together", "сообщений вместе"),
                10.5f, 0xff8ea0b4));
        fav.addView(names, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 11, 0, 0, 0));
        col.addView(fav, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 10, 0, 0));

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        TextView save = line(context, EdgeConfig.tr("Save", "Сохранить"), 13.5f, 0xff0e1620);
        save.setGravity(Gravity.CENTER);
        save.setTypeface(AndroidUtilities.bold());
        GradientDrawable saveBg = new GradientDrawable();
        saveBg.setCornerRadius(dp(13));
        saveBg.setColor(ACCENT);
        save.setBackground(saveBg);
        save.setPadding(0, dp(12), 0, dp(12));
        save.setOnClickListener(v -> saveImage());
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, LayoutHelper.WRAP_CONTENT, 1f);
        slp.rightMargin = dp(8);
        actions.addView(save, slp);

        TextView share = line(context, EdgeConfig.tr("Share", "Поделиться"), 13.5f, 0xff9fd0ff);
        share.setGravity(Gravity.CENTER);
        share.setTypeface(AndroidUtilities.bold());
        GradientDrawable shareBg = new GradientDrawable();
        shareBg.setCornerRadius(dp(13));
        shareBg.setColor(0x206ab2f2);
        shareBg.setStroke(dp(1), 0x556ab2f2);
        share.setBackground(shareBg);
        share.setPadding(0, dp(12), 0, dp(12));
        share.setOnClickListener(v -> shareImage());
        actions.addView(share, new LinearLayout.LayoutParams(0, LayoutHelper.WRAP_CONTENT, 1f));

        col.addView(actions, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 18, 0, 0));

        TextView hint = line(context, EdgeConfig.tr("Swipe down to close", "Свайп вниз — закрыть"), 10.5f, 0xff8ea0b4);
        hint.setGravity(Gravity.CENTER);
        col.addView(hint, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 10, 0, 0));
        return col;
    }

    // ---------- playback ----------

    private void showSlide(int newIndex, boolean forward) {
        if (slides.isEmpty()) {
            return;
        }
        index = Math.max(0, Math.min(slides.size() - 1, newIndex));
        for (int i = 0; i < slides.size(); i++) {
            final View v = slides.get(i);
            v.setVisibility(i == index ? View.VISIBLE : View.GONE);
            v.setAlpha(i == index ? 1f : 0f);
        }
        final View current = slides.get(index);
        current.setTranslationX(forward ? dp(40) : 0);
        current.animate().translationX(0).setDuration(240).setInterpolator(new DecelerateInterpolator()).start();
        updateSegments();
        slideStartedAt = System.currentTimeMillis();
        restartTick();
    }

    private void updateSegments() {
        final float progress = paused || slideStartedAt == 0 ? 0f
                : Math.min(1f, (System.currentTimeMillis() - slideStartedAt) / (float) SLIDE_MS);
        for (int i = 0; i < segments.size(); i++) {
            LinearLayout holder = segments.get(i);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(2));
            if (i < index) {
                bg.setColor(0xffffffff);
            } else if (i == index) {
                bg.setColors(new int[]{0xffffffff, 0x38ffffff});
                bg.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);
                bg.setGradientType(GradientDrawable.LINEAR_GRADIENT);
            } else {
                bg.setColor(0x38ffffff);
            }
            holder.setBackground(bg);
        }
    }

    private void restartTick() {
        AndroidUtilities.cancelRunOnUIThread(tick);
        if (!paused) {
            AndroidUtilities.runOnUIThread(tick, 60);
        }
    }

    private void onTick() {
        if (fragmentView == null || paused) {
            return;
        }
        final float progress = (System.currentTimeMillis() - slideStartedAt) / (float) SLIDE_MS;
        final LinearLayout holder = segments.isEmpty() ? null : segments.get(index);
        if (holder != null) {
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xffffffff, 0x38ffffff});
            bg.setCornerRadius(dp(2));
            bg.setLevel((int) (Math.min(1f, progress) * 10000));
            holder.setBackground(bg);
        }
        if (progress >= 1f) {
            if (index < slides.size() - 1) {
                showSlide(index + 1, true);
            } else {
                paused = true;
            }
            return;
        }
        AndroidUtilities.runOnUIThread(tick, 60);
    }

    private boolean onTouch(View v, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                isDown = true;
                moved = false;
                downX = event.getX();
                downY = event.getY();
                lastY = downY;
                downTime = System.currentTimeMillis();
                paused = true;
                restartTick();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(event.getY() - downY) > dp(24) || Math.abs(event.getX() - downX) > dp(24)) {
                    moved = true;
                }
                lastY = event.getY();
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                final boolean quick = System.currentTimeMillis() - downTime < 320;
                final float dx = event.getX() - downX;
                final float dy = lastY - downY;
                isDown = false;
                if (dy > dp(120)) {
                    finishFragment();
                    return true;
                }
                paused = false;
                final boolean tapped = quick && !moved;
                if (tapped || (quick && Math.abs(dx) > dp(40))) {
                    final boolean forward = tapped ? event.getX() > v.getWidth() / 2f : dx < 0;
                    if (forward && index < slides.size() - 1) {
                        showSlide(index + 1, true);
                    } else if (!forward && index > 0) {
                        showSlide(index - 1, false);
                    } else {
                        slideStartedAt = System.currentTimeMillis();
                        restartTick();
                    }
                } else {
                    slideStartedAt = System.currentTimeMillis();
                    restartTick();
                }
                return true;
        }
        return false;
    }

    private Bitmap renderCard() {
        final View card = slides.get(slides.size() - 1);
        final int width = Math.max(1, card.getWidth());
        final int height = Math.max(1, card.getHeight());
        final float scale = 1080f / width;
        final Bitmap bitmap = Bitmap.createBitmap(1080, Math.max(1, Math.round(height * scale)), Bitmap.Config.ARGB_8888);
        final Canvas canvas = new Canvas(bitmap);
        canvas.scale(scale, scale);
        card.draw(canvas);
        return bitmap;
    }

    private void saveImage() {
        if (getParentActivity() == null || slides.isEmpty()) {
            return;
        }
        try {
            final Bitmap bitmap = renderCard();
            final File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "EdgeGram");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            final File file = new File(dir, "edgegram-year-" + Calendar.getInstance().get(Calendar.YEAR) + ".png");
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();
            Toast.makeText(getParentActivity(), EdgeConfig.tr("Saved to Gallery/EdgeGram", "Сохранено в Галерею/EdgeGram"), Toast.LENGTH_LONG).show();
        } catch (Throwable e) {
            FileLog.e(e);
            Toast.makeText(getParentActivity(), EdgeConfig.tr("Could not save", "Не удалось сохранить"), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareImage() {
        if (getParentActivity() == null || slides.isEmpty()) {
            return;
        }
        try {
            final Bitmap bitmap = renderCard();
            final File file = new File(FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE), "edgegram-year.png");
            FileOutputStream out = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();
            final Uri uri = FileProvider.getUriForFile(getParentActivity(), ApplicationLoader.getApplicationId() + ".provider", file);
            final Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("image/png");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            getParentActivity().startActivity(Intent.createChooser(intent, EdgeConfig.tr("Share", "Поделиться")));
        } catch (Throwable e) {
            FileLog.e(e);
            Toast.makeText(getParentActivity(), EdgeConfig.tr("Could not share", "Не удалось поделиться"), Toast.LENGTH_SHORT).show();
        }
    }

    private void animateCounter(TextView view, long from, long to, long duration) {
        final ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(duration);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> view.setText(String.valueOf(from + Math.round((to - from) * (float) a.getAnimatedValue()))));
        animator.start();
    }

    @Override
    public void onFragmentDestroy() {
        AndroidUtilities.cancelRunOnUIThread(tick);
        super.onFragmentDestroy();
    }
}
