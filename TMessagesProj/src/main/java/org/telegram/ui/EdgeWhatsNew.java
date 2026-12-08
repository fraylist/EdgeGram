package org.telegram.ui;

import android.content.Context;

import org.telegram.messenger.EdgeChangelog;
import org.telegram.messenger.EdgeConfig;
import org.telegram.messenger.EdgeUpdater;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

/** Shows the bundled changelog once after the app was updated to a newer version. */
public class EdgeWhatsNew {

    private static final String KEY_SEEN_VERSION = "seenVersion";

    public static void maybeShow(BaseFragment fragment) {
        if (fragment == null || fragment.getParentActivity() == null) {
            return;
        }
        final Context context = fragment.getParentActivity();
        final int current = EdgeUpdater.currentVersionCode(context);
        if (current <= 0) {
            return;
        }
        final int seen = EdgeConfig.getInt(KEY_SEEN_VERSION, 0);
        if (seen == 0) {
            EdgeConfig.putInt(KEY_SEEN_VERSION, current);
            return;
        }
        if (current <= seen) {
            return;
        }
        final EdgeChangelog.Entry latest = EdgeChangelog.latest();
        if (latest == null || latest.bullets().length == 0) {
            EdgeConfig.putInt(KEY_SEEN_VERSION, current);
            return;
        }
        final StringBuilder text = new StringBuilder();
        for (String bullet : latest.bullets()) {
            text.append('\u2022').append("  ").append(bullet).append('\n');
        }
        final EdgeChangelog.Entry entry = latest;
        final AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(EdgeConfig.tr("What's new in ", "Что нового в ") + entry.version);
        builder.setMessage(text.toString().trim());
        builder.setPositiveButton(EdgeConfig.tr("Got it", "Понятно"), (d, w) -> d.dismiss());
        builder.setNegativeButton(EdgeConfig.tr("Show me", "Показать"), (d, w) -> {
            d.dismiss();
            try {
                fragment.presentFragment(new EdgeWhatsNewActivity());
            } catch (Throwable ignore) {
            }
        });
        try {
            final AlertDialog dialog = builder.create();
            dialog.setOnDismissListener(d -> EdgeConfig.putInt(KEY_SEEN_VERSION, current));
            dialog.show();
            EdgeConfig.putInt(KEY_SEEN_VERSION, current);
        } catch (Throwable ignore) {
        }
    }
}
