package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.EdgeConfig;
import org.telegram.messenger.EdgeDiff;
import org.telegram.messenger.EdgeStore;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.ActionBar.ThemeBind;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

/** "Before / after" view for an edited message, word level: removed in red, added in green. */
public class EdgeEditHistoryActivity extends BaseFragment {

    private final long uid;
    private final int mid;
    private final String chatTitle;

    private LinearLayout column;
    private TextView statusView;

    public EdgeEditHistoryActivity(long uid, int mid, String chatTitle) {
        this.uid = uid;
        this.mid = mid;
        this.chatTitle = chatTitle;
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(EdgeConfig.tr("Edit history", "История правок"));
        final String title = TextUtils.isEmpty(chatTitle) ? resolveTitle() : chatTitle;
        if (!TextUtils.isEmpty(title)) {
            actionBar.setSubtitle(title);
        }
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        final FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(getThemedColor(Theme.key_windowBackgroundGray));

        final ScrollView scroll = new ScrollView(context);
        root.addView(scroll, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(14), dp(10), dp(14), dp(24));
        scroll.addView(column, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT));

        column.addView(buildLegend(context));
        statusView = line(context, EdgeConfig.tr("Loading\u2026", "Загружаем\u2026"), 13, 0xff8b97a7);
        statusView.setGravity(Gravity.CENTER);
        column.addView(statusView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 18, 0, 0));

        fragmentView = root;
        load(context);
        return root;
    }

    private View buildLegend(Context context) {
        final LinearLayout legend = new LinearLayout(context);
        legend.setOrientation(LinearLayout.HORIZONTAL);
        legend.setGravity(Gravity.CENTER_VERTICAL);
        legend.addView(legendChip(context, EdgeDiff.REMOVED_COLOR, EdgeConfig.tr("removed", "убрано")));
        final LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT);
        lp.leftMargin = dp(14);
        legend.addView(legendChip(context, EdgeDiff.ADDED_COLOR, EdgeConfig.tr("added", "добавлено")), lp);
        return legend;
    }

    private View legendChip(Context context, int color, String label) {
        final LinearLayout chip = new LinearLayout(context);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        final View square = new View(context);
        final GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(2));
        bg.setColor(color);
        square.setBackground(bg);
        chip.addView(square, LayoutHelper.createLinear(8, 8));
        chip.addView(line(context, label, 11, 0xff8b97a7), LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 5, 0, 0, 0));
        return chip;
    }

    private String resolveTitle() {
        try {
            final org.telegram.messenger.MessagesController controller =
                    org.telegram.messenger.MessagesController.getInstance(currentAccount);
            if (uid > 0) {
                final org.telegram.tgnet.TLRPC.User user = controller.getUser(uid);
                if (user != null) {
                    return org.telegram.messenger.ContactsController.formatName(user.first_name, user.last_name);
                }
            } else {
                final org.telegram.tgnet.TLRPC.Chat chat = controller.getChat(-uid);
                if (chat != null) {
                    return chat.title;
                }
            }
        } catch (Throwable e) {
            FileLog.e(e);
        }
        return null;
    }

    private TextView line(Context context, CharSequence text, float size, int color) {
        final TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        tv.setTextColor(color);
        tv.setLineSpacing(dp(2), 1f);
        return tv;
    }

    private LinearLayout card(Context context, String header, int headerColor) {
        final LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        final GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(14));
        bg.setColor(0xff1d2732);
        card.setBackground(bg);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        final TextView title = line(context, header.toUpperCase(Locale.US), 10.5f, headerColor);
        title.setLetterSpacing(0.08f);
        card.addView(title);
        return card;
    }

    private void load(Context context) {
        Utilities.globalQueue.postRunnable(() -> {
            final ArrayList<EdgeStore.Hit> versions = EdgeStore.getInstance(currentAccount).editsFor(uid, mid);
            AndroidUtilities.runOnUIThread(() -> {
                if (fragmentView == null) {
                    return;
                }
                column.removeView(statusView);
                if (versions.isEmpty()) {
                    statusView = line(context, EdgeConfig.tr("No saved versions for this message yet.",
                            "Сохранённых версий этого сообщения пока нет."), 13, 0xff8b97a7);
                    statusView.setGravity(Gravity.CENTER);
                    column.addView(statusView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 18, 0, 0));
                    return;
                }
                render(context, versions);
            });
        });
    }

    private void render(Context context, ArrayList<EdgeStore.Hit> versions) {
        final EdgeStore.Hit first = versions.get(0);
        final EdgeStore.Hit last = versions.get(versions.size() - 1);
        final EdgeDiff.Result diff = EdgeDiff.build(first.oldText, last.text);

        final LinearLayout beforeCard = card(context, EdgeConfig.tr("Before", "Было"), 0xff7f8c9c);
        beforeCard.addView(line(context, diff.before, 14.5f, 0xffe4eaf1), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 7, 0, 0));
        beforeCard.addView(line(context, formatDate(first.date), 10.5f, 0xff6f7d8e), LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 6, 0, 0));
        column.addView(beforeCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));

        final LinearLayout afterCard = card(context, EdgeConfig.tr("Now", "Стало"), 0xff9fc9ee);
        final GradientDrawable afterBg = new GradientDrawable();
        afterBg.setCornerRadius(dp(14));
        afterBg.setColor(0xff22303f);
        afterBg.setStroke(dp(1), 0x596ab2f2);
        afterCard.setBackground(afterBg);
        afterCard.addView(line(context, diff.after, 14.5f, 0xffe4eaf1), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 7, 0, 0));
        final String suffix = versions.size() > 1
                ? EdgeConfig.tr("edited " + versions.size() + " times", "изменено " + versions.size() + " раз")
                : EdgeConfig.tr("edited once", "изменено 1 раз");
        afterCard.addView(line(context, formatDate(last.date) + " · " + suffix, 10.5f, 0xff6f7d8e),
                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 6, 0, 0));
        column.addView(afterCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));

        final LinearLayout changes = card(context, EdgeConfig.tr("What changed", "Что именно изменилось"), 0xff7f8c9c);
        if (TextUtils.isEmpty(diff.removed)) {
            changes.addView(line(context, EdgeConfig.tr("removed: nothing", "убрано: ничего"), 13, 0xff8b97a7),
                    LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 7, 0, 0));
        } else {
            final LinearLayout removedRow = new LinearLayout(context);
            removedRow.setOrientation(LinearLayout.HORIZONTAL);
            removedRow.setPadding(0, dp(7), 0, 0);
            removedRow.addView(line(context, EdgeConfig.tr("removed: ", "убрано: "), 13, 0xff8b97a7));
            final android.text.SpannableStringBuilder removedText = new android.text.SpannableStringBuilder(diff.removed);
            removedText.setSpan(new android.text.style.ForegroundColorSpan(EdgeDiff.REMOVED_COLOR), 0, removedText.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            removedText.setSpan(new android.text.style.StrikethroughSpan(), 0, removedText.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            removedRow.addView(line(context, removedText, 13, EdgeDiff.REMOVED_COLOR));
            changes.addView(removedRow);
        }
        if (TextUtils.isEmpty(diff.added)) {
            changes.addView(line(context, EdgeConfig.tr("added: nothing", "добавлено: ничего"), 13, 0xff8b97a7),
                    LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 0));
        } else {
            final LinearLayout addedRow = new LinearLayout(context);
            addedRow.setOrientation(LinearLayout.HORIZONTAL);
            addedRow.setPadding(0, dp(4), 0, 0);
            addedRow.addView(line(context, EdgeConfig.tr("added: ", "добавлено: "), 13, 0xff8b97a7));
            addedRow.addView(line(context, diff.added, 13, EdgeDiff.ADDED_COLOR));
            changes.addView(addedRow);
        }
        column.addView(changes, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));

        if (versions.size() > 1) {
            final LinearLayout chain = card(context, EdgeConfig.tr("All versions", "Все версии"), 0xff7f8c9c);
            for (int i = 0; i < versions.size(); i++) {
                final EdgeStore.Hit version = versions.get(i);
                final TextView stepText;
                if (i == 0) {
                    stepText = line(context, version.oldText == null ? "" : version.oldText, 13, 0xffe4eaf1);
                } else {
                    final EdgeDiff.Result stepDiff = EdgeDiff.build(versions.get(i - 1).text, version.text);
                    stepText = line(context, stepDiff.after, 13, 0xffe4eaf1);
                }
                chain.addView(line(context, EdgeConfig.tr("version ", "версия ") + (i + 1) + " · " + formatDate(version.date), 10, 0xff6f7d8e),
                        LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, i == 0 ? 8 : 12, 0, 0));
                chain.addView(stepText, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 4, 0, 0));
            }
            column.addView(chain, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));
        }

        final TextView open = line(context, EdgeConfig.tr("Open in chat", "Открыть в чате"), 14, 0xffffffff);
        open.setGravity(Gravity.CENTER);
        open.setTypeface(AndroidUtilities.bold());
        open.setPadding(0, dp(13), 0, dp(13));
        final GradientDrawable openBg = new GradientDrawable();
        openBg.setCornerRadius(dp(13));
        openBg.setColor(0xff6ab2f2);
        open.setBackground(openBg);
        open.setOnClickListener(v -> {
            try {
                presentFragment(ChatActivity.of(uid, mid));
            } catch (Throwable e) {
                FileLog.e(e);
            }
        });
        column.addView(open, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 16, 0, 0));
    }

    private String formatDate(int unixSeconds) {
        try {
            final Calendar c = Calendar.getInstance();
            c.setTimeInMillis(unixSeconds * 1000L);
            return String.format(Locale.US, "%d %s, %02d:%02d", c.get(Calendar.DAY_OF_MONTH),
                    monthName(c.get(Calendar.MONTH)), c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE));
        } catch (Throwable ignore) {
            return "";
        }
    }

    private String monthName(int month) {
        final String[] ru = {"января", "февраля", "марта", "апреля", "мая", "июня", "июля", "августа", "сентября", "октября", "ноября", "декабря"};
        final String[] en = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        return "ru".equals(EdgeConfig.tr("en", "ru")) ? ru[Math.max(0, Math.min(11, month))] : en[Math.max(0, Math.min(11, month))];
    }
}
