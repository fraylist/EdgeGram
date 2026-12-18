package org.telegram.ui;

import android.content.Context;
import android.graphics.Typeface;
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
import org.telegram.messenger.EdgeChangelog;
import org.telegram.messenger.EdgeConfig;
import org.telegram.messenger.EdgeNews;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.EdgeNewsPreview;
import org.telegram.ui.Components.LayoutHelper;

/** Release notes with drawn previews: the newest changes as cards, older versions as a short list. */
public class EdgeWhatsNewActivity extends BaseFragment {

    private TextView buildChip(Context context, String text, int color, int background) {
        final TextView chip = new TextView(context);
        chip.setText(text);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setTextColor(color);
        chip.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(3), AndroidUtilities.dp(10), AndroidUtilities.dp(3));
        final GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(AndroidUtilities.dp(9));
        bg.setColor(background);
        chip.setBackground(bg);
        return chip;
    }

    private int cardIcon(int preview) {
        switch (preview) {
            case EdgeNews.PREVIEW_YEAR:
                return org.telegram.messenger.R.drawable.msg_calendar2;
            case EdgeNews.PREVIEW_EDIT_DIFF:
                return org.telegram.messenger.R.drawable.msg_edit;
            case EdgeNews.PREVIEW_COMMUNITY:
                return org.telegram.messenger.R.drawable.msg_channel;
            case EdgeNews.PREVIEW_CHIPS:
                return org.telegram.messenger.R.drawable.msg_folders;
            case EdgeNews.PREVIEW_STORAGE:
                return org.telegram.messenger.R.drawable.msg_folders_archive;
            default:
                return org.telegram.messenger.R.drawable.msg_settings;
        }
    }

    private final java.util.ArrayList<EdgeNewsPreview> yearPreviews = new java.util.ArrayList<>();

    private LinearLayout buildCard(Context context, EdgeNews.Card card) {
        final LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(14), AndroidUtilities.dp(14), AndroidUtilities.dp(14));
        final GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(AndroidUtilities.dp(20));
        bg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        box.setBackground(bg);

        if (card.preview != EdgeNews.PREVIEW_NONE) {
            final EdgeNewsPreview preview = new EdgeNewsPreview(context);
            preview.setMode(card.preview);
            if (card.preview == EdgeNews.PREVIEW_YEAR) {
                yearPreviews.add(preview);
            }
            final boolean tall = card.preview == EdgeNews.PREVIEW_SWITCHES || card.preview == EdgeNews.PREVIEW_MEDIA;
            box.addView(preview, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, tall ? 130 : 96, 0, 0, 0, 12));
        }

        final TextView title = new TextView(context);
        title.setText(card.title);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        box.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        final TextView desc = new TextView(context);
        desc.setText(card.desc);
        desc.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        desc.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
        desc.setLineSpacing(AndroidUtilities.dp(2), 1f);
        box.addView(desc, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 5, 0, 0));
        return box;
    }

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle("");
        actionBar.setOccupyStatusBar(!AndroidUtilities.isTablet());
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        final FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView = root;

        final ScrollView scrollView = new ScrollView(context);
        scrollView.setClipToPadding(false);
        final LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(10), AndroidUtilities.dp(14), AndroidUtilities.dp(96));
        // the action bar is transparent and overlays the list: pad by its height without the status bar
        scrollView.post(() -> {
            final int pad = Math.max(AndroidUtilities.dp(8), actionBar.getHeight() - AndroidUtilities.statusBarHeight + AndroidUtilities.dp(6));
            list.setPadding(AndroidUtilities.dp(14), pad, AndroidUtilities.dp(14), AndroidUtilities.dp(96));
        });
        scrollView.addView(list, LayoutHelper.createScroll(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));
        root.addView(scrollView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        final EdgeChangelog.Entry latest = EdgeChangelog.latest();
        final String version = latest != null ? latest.version : "";

        if (!TextUtils.isEmpty(version)) {
            final TextView chip = buildChip(context, "EdgeGram " + version,
                    Theme.getColor(Theme.key_featuredStickers_addButton), 0x224f8bf0);
            list.addView(chip, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        }

        final TextView title = new TextView(context);
        title.setText(EdgeConfig.tr("What's new", "Что нового"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        list.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 8, 0, 0));

        final TextView sub = new TextView(context);
        sub.setText(EdgeConfig.tr("Changes you will notice right away.", "Изменения, которые видно сразу."));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        sub.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
        list.addView(sub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 5, 0, 14));

        // only the cards of the last couple of releases are shown big: everything older
        // lives in the history list below, so the screen does not turn into one long wall
        final int freshSince = (latest != null ? latest.versionCode : 0) - 20;
        final java.util.ArrayList<EdgeNews.Card> cards = EdgeNews.cards();
        final java.util.ArrayList<EdgeNews.Card> fresh = new java.util.ArrayList<>();
        final java.util.ArrayList<EdgeNews.Card> older = new java.util.ArrayList<>();
        for (EdgeNews.Card card : cards) {
            (card.since >= freshSince ? fresh : older).add(card);
        }

        final TextView newHeader = new TextView(context);
        newHeader.setText(EdgeConfig.tr("In this release", "В этой версии"));
        newHeader.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        newHeader.setTypeface(Typeface.DEFAULT_BOLD);
        newHeader.setTextColor(Theme.getColor(Theme.key_featuredStickers_addButton));
        newHeader.setLetterSpacing(0.06f);
        newHeader.setPadding(AndroidUtilities.dp(4), 0, 0, AndroidUtilities.dp(8));
        list.addView(newHeader, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        for (int i = 0; i < fresh.size(); i++) {
            list.addView(buildCard(context, fresh.get(i)), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));
        }

        if (!yearPreviews.isEmpty()) {
            org.telegram.messenger.EdgeYearReview.load(currentAccount, stats -> {
                final String value = String.format(java.util.Locale.US, "%,d", stats.messagesTotal).replace(',', ' ');
                for (EdgeNewsPreview preview : yearPreviews) {
                    preview.setYearValue(value);
                }
            });
        }

        final TextView more = new TextView(context);
        more.setText(EdgeConfig.tr("What else EdgeGram can do  \u2192", "Что ещё умеет EdgeGram  \u2192"));
        more.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        more.setTypeface(Typeface.DEFAULT_BOLD);
        more.setTextColor(Theme.getColor(Theme.key_featuredStickers_addButton));
        more.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(10), 0, AndroidUtilities.dp(14));
        more.setOnClickListener(v -> presentFragment(new EdgeFaqActivity()));
        list.addView(more, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        boolean headerAdded = false;
        if (latest != null) {
            for (EdgeChangelog.Entry entry : EdgeChangelog.ENTRIES) {
                if (entry.versionCode > freshSince) {
                    // already shown above as a card
                    continue;
                }
                if (!headerAdded) {
                    final TextView header = new TextView(context);
                    header.setText(EdgeConfig.tr("Earlier releases", "Раньше"));
                    header.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                    header.setTextColor(Theme.getColor(Theme.key_featuredStickers_addButton));
                    header.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(14), 0, AndroidUtilities.dp(6));
                    list.addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
                    headerAdded = true;
                }
                final TextView versionView = new TextView(context);
                versionView.setText("EdgeGram " + entry.version);
                versionView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                versionView.setTypeface(Typeface.DEFAULT_BOLD);
                versionView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                versionView.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(10), 0, AndroidUtilities.dp(4));
                list.addView(versionView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
                for (String bullet : entry.bullets()) {
                    final TextView line = new TextView(context);
                    line.setText("\u2022  " + bullet);
                    line.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                    line.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2));
                    line.setLineSpacing(AndroidUtilities.dp(2), 1f);
                    line.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(2), 0, AndroidUtilities.dp(2));
                    list.addView(line, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
                }
            }
        }

        final TextView done = new TextView(context);
        done.setText(EdgeConfig.tr("Got it", "Понятно"));
        done.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        done.setTypeface(Typeface.DEFAULT_BOLD);
        done.setGravity(Gravity.CENTER);
        done.setTextColor(0xffffffff);
        final GradientDrawable doneBg = new GradientDrawable();
        doneBg.setCornerRadius(AndroidUtilities.dp(14));
        doneBg.setColor(Theme.getColor(Theme.key_featuredStickers_addButton));
        done.setBackground(doneBg);
        done.setOnClickListener(v -> finishFragment());
        final FrameLayout.LayoutParams doneParams = LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, 46, Gravity.BOTTOM, 14, 0, 14, 18);
        root.addView(done, doneParams);

        return root;
    }
}
