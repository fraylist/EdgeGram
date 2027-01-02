package org.telegram.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ContactsController;
import org.telegram.messenger.EdgeConfig;
import org.telegram.messenger.EdgeStore;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.tlgen.TLGen_Chat;
import org.telegram.tlgen.TLGen_User;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

/** Every kept deleted message and edit across all chats, with search, filters and day grouping. */
public class EdgeDeletedActivity extends UniversalFragment {

    private static final int ID_SEARCH = 4000;
    private static final int ID_CHIPS = 4001;
    private static final int ID_EXCLUDED = 4050;
    private static final int ID_ROW_BASE = 4100;

    private static final int FILTER_ALL = 0;
    private static final int FILTER_DELETED = 1;
    private static final int FILTER_EDITS = 2;
    private static final int FILTER_MEDIA = 3;

    private final ArrayList<EdgeStore.Hit> rows = new ArrayList<>();
    private final HashMap<Long, String> names = new HashMap<>();

    private int filter = FILTER_ALL;
    private String query = "";
    private int generation;
    private boolean loading = true;

    private EditText searchField;
    private LinearLayout searchHolder;
    private FilterChips chips;
    private android.os.Handler searchHandler;

    private static String tr(String en, String ru) {
        return EdgeConfig.tr(en, ru);
    }

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    protected CharSequence getTitle() {
        return tr("All deleted", "Все удалёнки");
    }

    @Override
    public View createView(Context context) {
        fragmentView = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        org.telegram.utils.glass.BaseFragmentSimpleGlass.setListViewParams(listView, 0, 0, AndroidUtilities.dp(12), 0);
        searchHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        reload();
        return fragmentView;
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asCustom(buildSearchField(), 52));
        items.add(UItem.asCustom(ID_CHIPS, buildChips()));
        final int excluded = EdgeConfig.countNoSaveDialogs(currentAccount);
        items.add(UItem.asButton(ID_EXCLUDED, tr("Excluded chats", "Исключения чатов"),
                excluded == 0 ? tr("none", "нет") : String.valueOf(excluded)));
        items.add(UItem.asShadow(null));

        if (loading) {
            items.add(UItem.asHeader(tr("Loading…", "Загружаю…")));
            return;
        }
        if (rows.isEmpty()) {
            items.add(UItem.asHeader(tr("Nothing here yet", "Пока ничего нет")));
            items.add(UItem.asShadow(tr("Saved deleted messages and edits will appear here.",
                    "Здесь появятся сохранённые удалённые сообщения и правки.")));
            return;
        }
        String lastDay = null;
        for (int i = 0; i < rows.size(); i++) {
            final EdgeStore.Hit h = rows.get(i);
            final String day = dayLabel(h.date);
            if (!day.equals(lastDay)) {
                lastDay = day;
                items.add(UItem.asHeader(day));
            }
            items.add(UItem.asCustom(ID_ROW_BASE + i, buildRow(h)));
        }
        items.add(UItem.asShadow(null));
    }

    private View buildSearchField() {
        final Context ctx = getContext();
        if (searchHolder == null) {
            final boolean dark = Theme.isCurrentThemeDark();
            int hintColor = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2);
            int textColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
            if (hintColor == 0) {
                hintColor = dark ? 0xFF8A97A3 : 0xFF7A848E;
            }
            if (textColor == 0) {
                textColor = dark ? 0xFFFFFFFF : 0xFF000000;
            }
            final GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(AndroidUtilities.dp(18));
            int card = Theme.getColor(Theme.key_windowBackgroundWhite);
            bg.setColor(card == 0 ? (dark ? 0xFF1C1F24 : 0xFFFFFFFF) : card);

            final LinearLayout box = new LinearLayout(ctx);
            box.setOrientation(LinearLayout.HORIZONTAL);
            box.setGravity(Gravity.CENTER_VERTICAL);
            box.setBackground(bg);
            box.setPadding(AndroidUtilities.dp(14), 0, AndroidUtilities.dp(14), 0);

            final android.widget.ImageView icon = new android.widget.ImageView(ctx);
            icon.setImageResource(R.drawable.msg_search);
            icon.setColorFilter(hintColor);
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(AndroidUtilities.dp(20), AndroidUtilities.dp(20));
            ip.rightMargin = AndroidUtilities.dp(10);
            box.addView(icon, ip);

            searchField = new EditText(ctx);
            searchField.setSingleLine(true);
            searchField.setBackground(null);
            searchField.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            searchField.setHint(tr("Search deleted messages", "Поиск по удалёнкам"));
            searchField.setHintTextColor(hintColor);
            searchField.setTextColor(textColor);
            searchField.setPadding(0, 0, 0, 0);
            searchField.setText(query);
            box.addView(searchField, new LinearLayout.LayoutParams(0, AndroidUtilities.dp(48), 1f));
            searchField.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable e) {
                    final String q = e.toString().trim();
                    if (q.equals(query)) {
                        return;
                    }
                    query = q;
                    if (searchHandler != null) {
                        searchHandler.removeCallbacksAndMessages(null);
                        searchHandler.postDelayed(EdgeDeletedActivity.this::reload, 250);
                    }
                }
            });
            searchHolder = box;
        }
        return searchHolder;
    }

    private View buildChips() {
        if (chips == null) {
            chips = new FilterChips(getContext());
        }
        chips.setFilter(filter);
        return chips;
    }

    private View buildRow(EdgeStore.Hit h) {
        final Context ctx = getContext();
        final boolean dark = Theme.isCurrentThemeDark();
        int textColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        int gray = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2);
        if (textColor == 0) {
            textColor = dark ? 0xFFFFFFFF : 0xFF000000;
        }
        if (gray == 0) {
            gray = dark ? 0xFF8A97A3 : 0xFF7A848E;
        }

        final LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(AndroidUtilities.dp(72));
        row.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(8), AndroidUtilities.dp(16), AndroidUtilities.dp(8));

        final String name = chatName(h.uid);
        final View avatarView;
        final java.io.File mediaFile = h.mediaPath != null
                ? EdgeStore.getInstance(currentAccount).mediaFile(h.mediaPath) : null;
        if (mediaFile != null) {
            final org.telegram.ui.Components.EdgeMediaThumb thumb = new org.telegram.ui.Components.EdgeMediaThumb(ctx);
            thumb.setMedia(mediaFile.getAbsolutePath(), h.mediaType);
            avatarView = thumb;
        } else {
            final TextView avatar = new TextView(ctx);
            avatar.setGravity(Gravity.CENTER);
            avatar.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            avatar.setTextColor(0xFFFFFFFF);
            avatar.setTypeface(AndroidUtilities.bold());
            avatar.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
            final GradientDrawable oval = new GradientDrawable();
            oval.setShape(GradientDrawable.OVAL);
            oval.setColor(avatarColor(h.uid));
            avatar.setBackground(oval);
            avatarView = avatar;
        }
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(AndroidUtilities.dp(42), AndroidUtilities.dp(42));
        ap.rightMargin = AndroidUtilities.dp(12);
        row.addView(avatarView, ap);

        final LinearLayout column = new LinearLayout(ctx);
        column.setOrientation(LinearLayout.VERTICAL);

        final LinearLayout topLine = new LinearLayout(ctx);
        topLine.setOrientation(LinearLayout.HORIZONTAL);
        topLine.setGravity(Gravity.CENTER_VERTICAL);
        final TextView title = new TextView(ctx);
        title.setText(name);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        title.setTypeface(AndroidUtilities.bold());
        title.setTextColor(textColor);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        topLine.addView(title, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        final TextView time = new TextView(ctx);
        time.setText(timeLabel(h.date));
        time.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        time.setTextColor(gray);
        topLine.addView(time);
        column.addView(topLine);

        final LinearLayout bottomLine = new LinearLayout(ctx);
        bottomLine.setOrientation(LinearLayout.HORIZONTAL);
        bottomLine.setGravity(Gravity.CENTER_VERTICAL);
        final TextView badge = new TextView(ctx);
        badge.setText(h.kind == 0 ? tr("deleted", "удалено") : tr("edited", "правка"));
        badge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        badge.setTypeface(AndroidUtilities.bold());
        badge.setTextColor(h.kind == 0 ? 0xFFE0524D : 0xFF3D8BFD);
        final GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(AndroidUtilities.dp(9));
        badgeBg.setColor(h.kind == 0 ? 0x22E0524D : 0x223D8BFD);
        badge.setBackground(badgeBg);
        badge.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(1), AndroidUtilities.dp(8), AndroidUtilities.dp(1));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bp.rightMargin = AndroidUtilities.dp(8);
        bottomLine.addView(badge, bp);

        final TextView body = new TextView(ctx);
        if (h.kind == 1) {
            // edits show the change itself: removed in red, added in green
            final org.telegram.messenger.EdgeDiff.Result diff =
                    org.telegram.messenger.EdgeDiff.build(h.oldText, h.text);
            final android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder();
            sb.append(diff.before).append("  \u2192  ").append(diff.after);
            body.setText(sb);
        } else {
            body.setText(rowText(h));
        }
        body.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        body.setTextColor(gray);
        body.setSingleLine(true);
        body.setEllipsize(TextUtils.TruncateAt.END);
        bottomLine.addView(body, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        column.addView(bottomLine);

        row.addView(column, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    private String rowText(EdgeStore.Hit h) {
        if (h.kind == 1) {
            final String was = h.oldText == null || h.oldText.isEmpty() ? "—" : h.oldText;
            final String now = h.text == null || h.text.isEmpty() ? "—" : h.text;
            return was + " → " + now;
        }
        final String base = h.text == null || h.text.isEmpty() ? tr("no text", "без текста") : h.text;
        if (h.mediaType != 0 && h.mediaSize > 0) {
            return base + " \u00B7 " + org.telegram.ui.Components.EdgeStorageChart.formatSize(h.mediaSize);
        }
        return base;
    }

    private String chatName(long did) {
        final String cached = names.get(did);
        if (cached != null) {
            return cached;
        }
        String name = null;
        try {
            final MessagesController mc = MessagesController.getInstance(currentAccount);
            if (did > 0) {
                final TLGen_User user = mc.getUser(did);
                if (user != null) {
                    name = ContactsController.formatName(user.first_name, user.last_name);
                }
            } else {
                final TLGen_Chat chat = mc.getChat(-did);
                if (chat != null) {
                    name = chat.title;
                }
            }
        } catch (Throwable ignore) {
        }
        if (name == null || name.isEmpty()) {
            name = tr("chat", "чат") + " " + did;
        }
        names.put(did, name);
        return name;
    }

    private static int avatarColor(long did) {
        final int[] palette = {0xFF5B8DEF, 0xFF9B6BF2, 0xFF34A853, 0xFFE58A2B, 0xFFE0524D, 0xFF2AA1A1, 0xFF7A848E};
        int idx = (int) Math.abs(did % palette.length);
        return palette[idx];
    }

    private String dayLabel(int unix) {
        final Calendar now = Calendar.getInstance();
        final Calendar c = Calendar.getInstance();
        c.setTimeInMillis(unix * 1000L);
        if (now.get(Calendar.YEAR) == c.get(Calendar.YEAR)) {
            final int diff = now.get(Calendar.DAY_OF_YEAR) - c.get(Calendar.DAY_OF_YEAR);
            if (diff == 0) {
                return tr("Today", "Сегодня");
            }
            if (diff == 1) {
                return tr("Yesterday", "Вчера");
            }
        }
        try {
            return new SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(new Date(unix * 1000L));
        } catch (Throwable e) {
            return "";
        }
    }

    private static String timeLabel(int unix) {
        try {
            return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(unix * 1000L));
        } catch (Throwable e) {
            return "";
        }
    }

    private void reload() {
        final int gen = ++generation;
        if (rows.isEmpty()) {
            loading = true;
            refresh();
        }
        final String q = query;
        final int mode = filter == FILTER_EDITS ? 2 : filter == FILTER_DELETED ? 1 : 0;
        final int wanted = filter;
        Utilities.globalQueue.postRunnable(() -> {
            ArrayList<EdgeStore.Hit> hits;
            try {
                hits = EdgeStore.getInstance(currentAccount).search(q, mode, 500);
            } catch (Throwable e) {
                hits = new ArrayList<>();
            }
            if (wanted == FILTER_MEDIA) {
                final ArrayList<EdgeStore.Hit> onlyMedia = new ArrayList<>();
                for (int i = 0; i < hits.size(); i++) {
                    final EdgeStore.Hit h = hits.get(i);
                    if (h.kind == 0 && (h.mediaType != 0 || isMediaText(h.text))) {
                        onlyMedia.add(h);
                    }
                }
                hits = onlyMedia;
            }
            final ArrayList<EdgeStore.Hit> result = hits;
            AndroidUtilities.runOnUIThread(() -> {
                if (gen != generation) {
                    return;
                }
                rows.clear();
                rows.addAll(result);
                loading = false;
                refresh();
            });
        });
    }

    private static boolean isMediaText(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        final String[] labels = {"без текста", "фото", "файл", "геометка", "контакт", "опрос", "служебное",
                "no text", "photo", "file", "location", "contact", "poll", "service message"};
        for (int i = 0; i < labels.length; i++) {
            if (labels[i].equalsIgnoreCase(text.trim())) {
                return true;
            }
        }
        return false;
    }

    private void refresh() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(false);
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_CHIPS) {
            final int f = chips == null ? -1 : chips.filterAt(x);
            if (f >= 0 && f != filter) {
                filter = f;
                reload();
            }
            return;
        }
        if (item.id == ID_EXCLUDED) {
            presentFragment(new EdgeSettingsActivity(EdgeSettingsActivity.PAGE_NO_SAVE));
            return;
        }
        if (item.id >= ID_ROW_BASE) {
            final int index = item.id - ID_ROW_BASE;
            if (index >= 0 && index < rows.size()) {
                final EdgeStore.Hit h = rows.get(index);
                if (org.telegram.messenger.DialogObject.isEncryptedDialog(h.uid)) {
                    return;
                }
                if (h.kind == 1) {
                    presentFragment(new EdgeEditHistoryActivity(h.uid, h.mid, chatName(h.uid)));
                    return;
                }
                presentFragment(ChatActivity.of(h.uid, h.mid));
            }
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        if (item.id >= ID_ROW_BASE) {
            final int index = item.id - ID_ROW_BASE;
            if (index >= 0 && index < rows.size()) {
                final long did = rows.get(index).uid;
                final boolean nowNoSave = !EdgeConfig.isNoSaveDialog(currentAccount, did);
                EdgeConfig.setNoSaveDialog(currentAccount, did, nowNoSave);
                android.widget.Toast.makeText(getContext(), nowNoSave
                                ? tr("Deleted messages are no longer kept in this chat", "Удалёнки в этом чате больше не сохраняются")
                                : tr("Deleted messages are kept again", "Удалёнки в этом чате снова сохраняются"),
                        android.widget.Toast.LENGTH_SHORT).show();
                reload();
                return true;
            }
        }
        return false;
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    /** The four filter chips, drawn by hand so they look the same in any theme. */
    private class FilterChips extends View {
        private final String[] labels = {
                tr("All", "Всё"),
                tr("Deleted", "Удалёнки"),
                tr("Edits", "Правки"),
                tr("Media", "Медиа")
        };
        private final RectF[] rects = new RectF[]{new RectF(), new RectF(), new RectF(), new RectF()};
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int active;

        FilterChips(Context context) {
            super(context);
            textPaint.setTextSize(AndroidUtilities.dp(12));
            textPaint.setTypeface(AndroidUtilities.bold());
        }

        void setFilter(int value) {
            active = value;
            invalidate();
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            final int width = MeasureSpec.getSize(widthMeasureSpec);
            final int pad = AndroidUtilities.dp(12);
            final int gap = AndroidUtilities.dp(8);
            int x = pad;
            final float textY = AndroidUtilities.dp(9);
            int h = AndroidUtilities.dp(28);
            for (int i = 0; i < labels.length; i++) {
                final int w = (int) Math.ceil(textPaint.measureText(labels[i])) + AndroidUtilities.dp(24);
                rects[i].set(x, textY, x + w, textY + h);
                x += w + gap;
            }
            setMeasuredDimension(width, h + AndroidUtilities.dp(9) * 2);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int accent = Theme.getColor(Theme.key_chats_actionBackground);
            final int card = Theme.getColor(Theme.key_windowBackgroundWhite);
            final int gray = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2);
            for (int i = 0; i < labels.length; i++) {
                bgPaint.setColor(active == i ? accent : card);
                canvas.drawRoundRect(rects[i], AndroidUtilities.dp(14), AndroidUtilities.dp(14), bgPaint);
                textPaint.setColor(active == i ? 0xFFFFFFFF : gray);
                final float tw = textPaint.measureText(labels[i]);
                final float ty = rects[i].centerY() - (textPaint.descent() + textPaint.ascent()) / 2f;
                canvas.drawText(labels[i], rects[i].centerX() - tw / 2f, ty, textPaint);
            }
        }

        int filterAt(float x) {
            for (int i = 0; i < rects.length; i++) {
                if (x >= rects[i].left - AndroidUtilities.dp(4) && x <= rects[i].right + AndroidUtilities.dp(4)) {
                    return i;
                }
            }
            return -1;
        }
    }
}
