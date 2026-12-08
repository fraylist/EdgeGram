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

    private LinearLayout buildCard(Context context, EdgeNews.Card card) {
        final LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(14), AndroidUtilities.dp(14), AndroidUtilities.dp(14));
        final GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(AndroidUtilities.dp(20));
        bg.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        box.setBackground(bg);

        final EdgeNewsPreview preview = new EdgeNewsPreview(context);
        preview.setMode(card.preview);
        final boolean tall = card.preview == EdgeNews.PREVIEW_SWITCHES || card.preview == EdgeNews.PREVIEW_MEDIA;
        box.addView(preview, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, tall ? 130 : 96, 0, 0, 0, 12));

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

        final java.util.ArrayList<EdgeNews.Card> cards = EdgeNews.cards();
        for (int i = 0; i < cards.size(); i++) {
            list.addView(buildCard(context, cards.get(i)), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));
        }

        final TextView more = new TextView(context);
        more.setText(EdgeConfig.tr("What else EdgeGram can do  \u2192", "Что ещё умеет EdgeGram  \u2192"));
        more.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        more.setTypeface(Typeface.DEFAULT_BOLD);
        more.setTextColor(Theme.getColor(Theme.key_featuredStickers_addButton));
        more.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(10), 0, AndroidUtilities.dp(14));
        more.setOnClickListener(v -> presentFragment(new EdgeFaqActivity()));
        list.addView(more, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        // older releases stay as a compact list, so the screen still works as a full changelog
        boolean headerAdded = false;
        if (latest != null) {
            for (EdgeChangelog.Entry entry : EdgeChangelog.ENTRIES) {
                if (entry == latest) {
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