package org.telegram.messenger;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import org.telegram.tlgen.TLGen_Chat;
import org.telegram.tlgen.TLGen_User;

/** Local EdgeGram badges: shown only inside this client, never on the Telegram servers. */
public class EdgeBadges {

    /** Official EdgeGram channel username. */
    public static final String CHANNEL_USERNAME = "EdgeGramOriginal";
    /** Author account username. */
    public static final String AUTHOR_USERNAME = "fru2nyanya";

    /** Returns the badge caption for this peer, or null when the peer is not ours. */
    public static String labelFor(int account, long dialogId) {
        if (dialogId == 0) {
            return null;
        }
        try {
            final MessagesController controller = MessagesController.getInstance(account);
            if (dialogId < 0) {
                final TLGen_Chat chat = controller.getChat(-dialogId);
                if (chat != null && chat.username != null && CHANNEL_USERNAME.equalsIgnoreCase(chat.username)) {
                    return EdgeConfig.tr("Official EdgeGram channel", "Официальный канал EdgeGram");
                }
            } else {
                final TLGen_User user = controller.getUser(dialogId);
                if (user != null && user.username != null && AUTHOR_USERNAME.equalsIgnoreCase(user.username)) {
                    return EdgeConfig.tr("EdgeGram author", "Автор EdgeGram");
                }
            }
        } catch (Throwable ignore) {
        }
        return null;
    }

    /** Small dark toast with the badge caption, shown when the ghost is tapped. */
    public static void showLabel(Context context, String label) {
        if (context == null || label == null) {
            return;
        }
        android.widget.Toast.makeText(context, label, android.widget.Toast.LENGTH_SHORT).show();
    }

    /** Small ghost used instead of the verified check mark. */
    public static Drawable ghost(Context context) {
        final Drawable drawable = ContextCompat.getDrawable(context, R.drawable.ic_edge_ghost);
        return drawable == null ? null : drawable.mutate();
    }
}
