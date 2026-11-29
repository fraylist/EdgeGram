package org.telegram.ui;

import android.content.Context;
import android.graphics.Typeface;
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
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

/** Release notes for every version EdgeGram shipped, newest first. */
public class EdgeWhatsNewActivity extends BaseFragment {

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setTitle(EdgeConfig.tr("What's new", "Что нового"));
        actionBar.setOccupyStatusBar(!AndroidUtilities.isTablet());
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        fragmentView = new FrameLayout(context);
        fragmentView.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        final ScrollView scrollView = new ScrollView(context);
        final LinearLayout list = new LinearLayout(context);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(12), AndroidUtilities.dp(16), AndroidUtilities.dp(24));
        scrollView.addView(list, LayoutHelper.createScroll(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));
        ((FrameLayout) fragmentView).addView(scrollView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        for (EdgeChangelog.Entry entry : EdgeChangelog.ENTRIES) {
            TextView version = new TextView(context);
            version.setText("EdgeGram " + entry.version);
            version.setTypeface(Typeface.DEFAULT_BOLD);
            version.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
            version.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            version.setPadding(0, list.getChildCount() == 0 ? AndroidUtilities.dp(4) : AndroidUtilities.dp(22), 0, AndroidUtilities.dp(8));
            list.addView(version, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

            for (String bullet : entry.bullets()) {
                TextView line = new TextView(context);
                line.setText("\u2022  " + bullet);
                line.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
                line.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                line.setLineSpacing(AndroidUtilities.dp(2), 1f);
                line.setPadding(AndroidUtilities.dp(4), AndroidUtilities.dp(3), 0, AndroidUtilities.dp(3));
                list.addView(line, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            }
        }

        return fragmentView;
    }
}
