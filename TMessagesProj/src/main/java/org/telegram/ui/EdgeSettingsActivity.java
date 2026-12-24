package org.telegram.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.EdgeConfig;
import org.telegram.messenger.EdgeUpdater;
import org.telegram.messenger.EdgeKeepAliveService;
import org.telegram.messenger.EdgeStore;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.EdgePreviewView;
import org.telegram.ui.Components.EdgeGlassPreviewView;
import org.telegram.ui.Components.EdgeGlassMenuBackdropView;
import org.telegram.ui.Components.EdgeStickerPreviewView;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/** EdgeGram settings: a main page with sections and one sub-page for each section. */
public class EdgeSettingsActivity extends UniversalFragment {
    public static final int PAGE_MAIN = 0;
    public static final int PAGE_GHOST = 1;
    public static final int PAGE_SPY = 2;
    public static final int PAGE_CUSTOM = 3;
    public static final int PAGE_SECRET = 4;
    public static final int PAGE_LOOK = 5;
    public static final int PAGE_TOOLS = 6;
    public static final int PAGE_NOTIFY = 9;
    public static final int PAGE_HIDDEN = 10;
    public static final int PAGE_LOCKED_CHATS = 11;
    public static final int PAGE_NO_SAVE = 12;
    public static final int PAGE_STORAGE = 13;
    public static final int PAGE_GHOST_CHATS = 14;

    private static final int ID_OPEN_BASE = 100;

    private static final int ID_KEEP_DELETED = 1;
    private static final int ID_KEEP_EDITS = 2;
    private static final int ID_GHOST_READ = 3;
    private static final int ID_GHOST_TYPING = 4;
    private static final int ID_GHOST_OFFLINE = 5;
    private static final int ID_RESTRICTED = 6;
    private static final int ID_NO_ADS = 7;
    private static final int ID_HD = 8;
    private static final int ID_MARK_TEXT = 9;
    private static final int ID_API_KEYS = 11;
    private static final int ID_SECRET = 12;
    private static final int ID_TTL = 13;
    private static final int ID_STT = 14;
    private static final int ID_STT_BUTTON = 10;
    private static final int ID_GHOST_CHATS = 39;
    private static final int ID_GHOST_CHATS_SEARCH = 51;
    private static final int ID_GHOST_CHATS_BASE = 800;
    private static final int ID_HIDE_PHONE = 15;
    private static final int ID_HIDE_STORIES = 16;
    private static final int ID_HIDE_PREMIUM = 17;
    private static final int ID_GHOST_STORIES = 18;
    private static final int ID_GHOST_ON_ACTION = 19;
    private static final int ID_SEND_SILENT = 20;
    private static final int ID_LAST_SEEN = 21;
    private static final int ID_DIM = 22;
    private static final int ID_LOCAL_PREMIUM = 23;
    private static final int ID_CLEAR = 24;
    private static final int ID_APPEARANCE = 25;
    private static final int ID_STATS = 26;
    private static final int ID_TIME_SECONDS = 27;
    private static final int ID_NO_ROUNDING = 28;
    private static final int ID_TABLET = 29;
    private static final int ID_STICKER_TIME = 30;
    private static final int ID_KB_SCROLL = 31;
    private static final int ID_GLASS = 32;
    private static final int ID_GOOEY = 33;
    private static final int ID_BOTTOM_TABS = 34;
    private static final int ID_MINI_AVATAR = 35;
    private static final int ID_MEDIA_PREVIEW = 36;
    private static final int ID_STICKER_SIZE = 37;
    private static final int ID_SHOW_USER_ID = 38;
    private static final int ID_NOTIF_PERM = 40;
    private static final int ID_BATTERY = 41;
    private static final int ID_APP_SETTINGS = 42;
    private static final int ID_NOTIF_CHANNELS = 43;
    private static final int ID_SPEED_BOOST = 44;
    private static final int ID_KEEP_ALIVE = 46;
    private static final int ID_SNOW = 49;
    private static final int ID_IOS_PANEL = 50;
    private static final int ID_DURESS = 60;
    private static final int ID_DECOY = 61;
    private static final int ID_HIDDEN_BASE = 200;
    private static final int ID_LOCK_BASE = 300;
    private static final int ID_CHECK_UPDATES = 70;
    private static final int ID_UPDATE_URL = 71;
    private static final int ID_WHATS_NEW = 69;
    private static final int ID_REPORT_BUG = 77;
    private static final int ID_DELETED_COUNTER = 78;
    private static final int ID_LOCK_SEARCH = 72;
    private static final int ID_WAKE_LOCK = 73;
    private static final int ID_PIN_SCRAMBLE = 74;
    private static final int ID_KEEP_DIALOGS = 75;
    private static final int ID_KEPT_DIALOGS = 76;
    private static final int ID_BACKUP_EXPORT = 47;
    private static final int ID_BACKUP_IMPORT = 48;
    private static final int ID_DIARY = 79;
    private static final int ID_ALL_DELETED = 80;
    private static final int ID_RETENTION = 82;
    private static final int REQ_BACKUP_EXPORT = 4201;
    private static final int REQ_BACKUP_IMPORT = 4202;
    private static final int REQ_DIARY = 4203;

    private final int page;
    private android.widget.EditText lockSearch;
    private String lockQuery = "";
    private String noSaveQuery = "";
    private String ghostQuery = "";
    private android.widget.EditText settingsSearch;
    private android.widget.LinearLayout settingsSearchHolder;
    private String settingsQuery = "";
    private boolean searchFocusPending;
    /** Flat index of every setting in both languages, built once from the real pages. */
    private static ArrayList<SearchEntry> searchIndex;
    private static final int ID_SEARCH_RESULT_BASE = 2000;
    private static final int ID_GROUP_BASE = 3000;
    private static final int ID_NO_SAVE_SEARCH = 81;
    private static final int ID_NO_SAVE_BASE = 900;
    private static final int ID_STORAGE_TEXT = 85;
    private static final int ID_STORAGE_EDITS = 86;
    private static final int ID_STORAGE_PHOTO = 91;
    private static final int ID_STORAGE_VIDEO = 92;
    private static final int ID_STORAGE_FILES = 93;
    private static final int ID_SWITCH_STYLE = 94;
    private static final int ID_HIDE_ALL_FOLDER = 95;
    private static final int ID_YEAR_REVIEW = 96;
    private static final int ID_MEDIA_PRELOAD = 97;
    private static final int ID_MEDIA_REDOWNLOAD = 98;
    private static final int ID_MEDIA_KIND = 99;
    private static final int ID_MEDIA_NETWORK = 83;
    private static final int ID_MEDIA_LIMIT = 84;
    private static final int ID_GLASS_ENHANCED = 150;
    private static final int ID_GLASS_PRESET = 151;
    private static final int ID_GLASS_OPACITY = 152;
    private static final int ID_GLASS_BLUR = 153;
    private static final int ID_GLASS_HIGHLIGHT = 154;
    private static final int ID_GLASS_BUBBLES = 155;
    private static final int ID_RETENTION_FOREVER = 87;
    private static final int ID_RETENTION_30 = 88;
    private static final int ID_RETENTION_90 = 89;
    private static final int ID_RETENTION_365 = 90;
    private PaletteView palette;
    private EdgePreviewView chatPreview;
    private EdgePreviewView listPreview;
    private EdgeStickerPreviewView stickerPreview;
    private EdgeGlassPreviewView glassPreview;
    private final Paint glassCardFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glassCardStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path glassCardPath = new Path();
    private final float[] glassCardRadii = new float[8];

    public EdgeSettingsActivity() {
        this(PAGE_MAIN);
    }

    public EdgeSettingsActivity(int page) {
        this.page = page;
    }

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        palette = new PaletteView(context, this::refreshPreviewsOnly,
                () -> EdgeMarks.showColorPicker(this, this::refreshPreviewsOnly, this::refreshViews));
        chatPreview = new EdgePreviewView(context, EdgePreviewView.MODE_CHAT);
        listPreview = new EdgePreviewView(context, EdgePreviewView.MODE_LIST);
        stickerPreview = new EdgeStickerPreviewView(context);
        fragmentView = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        applyEdgeGlassMenu();
        return fragmentView;
    }

    /** EdgeGram Glass: the whole Edge menu sits on a soft wallpaper and its section cards become glass panes. */
    private void applyEdgeGlassMenu() {
        if (!EdgeConfig.glassEnhanced() || contentView == null || listView == null) {
            return;
        }
        final EdgeGlassMenuBackdropView backdrop = new EdgeGlassMenuBackdropView(contentView.getContext());
        contentView.addView(backdrop, 0, new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT));
        listView.setBackground(null);
        listView.setSectionsBackgroundColorOverride(Color.TRANSPARENT);
        listView.setSectionsBackgroundDrawer(this::drawEdgeGlassCard);
    }

    private void drawEdgeGlassCard(Canvas canvas, RectF rect, float topRadius, float bottomRadius, float alpha) {
        if (canvas == null || rect == null) {
            return;
        }
        glassCardRadii[0] = glassCardRadii[1] = topRadius;
        glassCardRadii[2] = glassCardRadii[3] = topRadius;
        glassCardRadii[4] = glassCardRadii[5] = bottomRadius;
        glassCardRadii[6] = glassCardRadii[7] = bottomRadius;
        glassCardPath.reset();
        glassCardPath.addRoundRect(rect, glassCardRadii, Path.Direction.CW);

        final int base = org.telegram.ui.ActionBar.Theme.getColor(
                org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhite);
        glassCardFill.setStyle(Paint.Style.FILL);
        glassCardFill.setColor(base);
        glassCardFill.setAlpha(Math.round(Color.alpha(base) * (EdgeConfig.glassOpacityPercent() / 100f) * alpha));
        canvas.drawPath(glassCardPath, glassCardFill);

        final boolean dark = org.telegram.ui.ActionBar.Theme.isCurrentThemeDark();
        final int highlight = Math.min(210, (dark ? 24 : 48) + EdgeConfig.glassHighlightPercent() * 155 / 100);
        glassCardStroke.setStyle(Paint.Style.STROKE);
        glassCardStroke.setStrokeWidth(AndroidUtilities.dp(1));
        glassCardStroke.setColor(0xFFFFFFFF);
        glassCardStroke.setAlpha(Math.round(highlight * alpha));
        canvas.drawPath(glassCardPath, glassCardStroke);
    }

    @Override
    public void onResume() {
        super.onResume();
        // a sub-page was closed (for example, the per-chat list): re-read the switches and counters
        if (listView != null && listView.adapter != null) {
            refreshViews();
        }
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
    protected CharSequence getTitle() {
        final CharSequence title = pageTitle(page);
        return title != null ? title : "EdgeGram";
    }

    private static CharSequence pageTitle(int p) {
        switch (p) {
            case PAGE_GHOST:
                return t("Ghost mode", "Режим призрака");
            case PAGE_SPY:
                return t("Spy mode", "Режим шпиона");
            case PAGE_CUSTOM:
                return t("Customization", "Кастомизация");
            case PAGE_SECRET:
                return t("Secret chats and timers", "Секретные чаты и таймеры");
            case PAGE_LOOK:
                return t("Look and privacy", "Вид и приватность");
            case PAGE_TOOLS:
                return t("Tools", "Инструменты");
            case PAGE_NOTIFY:
                return t("Notifications and background", "Уведомления и фон");
            case PAGE_HIDDEN:
                return t("Hidden mode", "Скрытый режим");
            case PAGE_LOCKED_CHATS:
                return t("Chats with fingerprint", "Чаты с отпечатком");
            case PAGE_NO_SAVE:
                return t("Excluded chats", "Исключения чатов");
            case PAGE_STORAGE:
                return t("Storage", "Хранилище");
            case PAGE_GHOST_CHATS:
                return t("Ghost in selected chats", "Призрак в выбранных чатах");
            default:
                return null;
        }
    }

    private static String t(String en, String ru) {
        return EdgeConfig.tr(en, ru);
    }

    /** Repaints every visible cell, so the switches redraw with the new style right away. */
    private static void invalidateTree(View view) {
        if (view == null) {
            return;
        }
        view.invalidate();
        if (view instanceof android.view.ViewGroup) {
            final android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0, n = group.getChildCount(); i < n; i++) {
                invalidateTree(group.getChildAt(i));
            }
        }
    }
    private void rebuildList() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    /** True while the search index walks the pages: every group is treated as expanded then. */
    private static boolean searchIndexBuilding;

    private boolean isGroupExpanded(String key) {
        if (searchIndexBuilding) {
            return true;
        }
        return org.telegram.messenger.EdgeConfig.get("edge_group_" + key, true);
    }

    /** Members of each collapsible group, kept for the search index and future use. */
    private static final java.util.HashMap<Integer, int[]> groupMembers = new java.util.HashMap<>();
    private static final java.util.HashMap<Integer, String> groupKeys = new java.util.HashMap<>();

    /**
     * One card of related settings: a row that opens or hides its members, with a "1 of 2" counter.
     * Telegram's own expandable-switch cell merges the switch and the arrow into a single touch zone,
     * so a group header here is a plain row: tap it to fold or unfold. A group of one setting is not
     * worth folding and stays flat.
     */
    private void addGroup(ArrayList<UItem> items, int groupId, String key, String title, ArrayList<UItem> members) {
        if (members.size() < 2) {
            items.addAll(members);
            items.add(UItem.asShadow(null));
            return;
        }
        final boolean expanded = isGroupExpanded(key);
        int on = 0;
        final int[] ids = new int[members.size()];
        for (int i = 0; i < members.size(); i++) {
            ids[i] = members.get(i).id;
            if (members.get(i).checked) {
                on++;
            }
        }
        groupMembers.put(groupId, ids);
        groupKeys.put(groupId, key);
        final boolean allOn = on == members.size();
        final UItem header = UItem.asExpandableSwitch(ID_GROUP_BASE + groupId, title,
                t(on + " of " + members.size(), on + " из " + members.size()));
        header.setChecked(allOn);
        header.collapsed = !expanded;
        // tapping the switch turns the whole group on or off, tapping the title folds it
        header.clickCallback = v -> {
            final int[] membersIds = groupMembers.get(groupId);
            if (membersIds != null) {
                final boolean target = !allOn;
                for (int i = 0; i < membersIds.length; i++) {
                    setItemValue(membersIds[i], target);
                }
                refreshViews();
            }
        };
        items.add(header);
        if (expanded) {
            for (int i = 0; i < members.size(); i++) {
                items.add(members.get(i));
            }
        }
        items.add(UItem.asShadow(null));
    }
    /** Switches one setting by its row id: the master switch of a group uses this for its members. */
    private void setItemValue(int id, boolean v) {
        switch (id) {
            case ID_KEEP_DELETED:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.KEEP_DELETED, v);
                break;
            case ID_KEEP_EDITS:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.KEEP_EDITS, v);
                break;
            case ID_MEDIA_PRELOAD:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.DELETED_MEDIA_PRELOAD, v);
                break;
            case ID_MEDIA_REDOWNLOAD:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.DELETED_MEDIA_REDOWNLOAD, v);
                break;
            case ID_GHOST_READ:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.GHOST_READ, v);
                break;
            case ID_STT_BUTTON:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.STT_BUTTON, v);
                break;
            case ID_GHOST_ON_ACTION:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.GHOST_ON_ACTION, v);
                break;
            case ID_GHOST_TYPING:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.GHOST_TYPING, v);
                break;
            case ID_GHOST_OFFLINE:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.GHOST_OFFLINE, v);
                org.telegram.messenger.EdgeConfig.setGhostOfflineSince(v ? (int) (System.currentTimeMillis() / 1000) : 0);
                break;
            case ID_GHOST_STORIES:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.GHOST_STORIES, v);
                break;
            case ID_SEND_SILENT:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.SEND_SILENT, v);
                break;
            case ID_LAST_SEEN:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.SAVE_LAST_SEEN, v);
                break;
            case ID_DIM:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.DIM_DELETED, v);
                break;
            case ID_SHOW_USER_ID:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.SHOW_USER_ID, v);
                break;
            case ID_LOCAL_PREMIUM:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.LOCAL_PREMIUM, v);
                break;
            case ID_RESTRICTED:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.ALLOW_RESTRICTED, v);
                break;
            case ID_NO_ADS:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.NO_ADS, v);
                break;
            case ID_HD:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.HD_PHOTOS, v);
                break;
            case ID_SECRET:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.SECRET_FREE, v);
                break;
            case ID_TTL:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.KEEP_TTL, v);
                break;
            case ID_HIDE_PHONE:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.HIDE_PHONE, v);
                break;
            case ID_HIDE_STORIES:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.HIDE_STORIES, v);
                break;
            case ID_HIDE_PREMIUM:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.HIDE_PREMIUM, v);
                break;
            case ID_IOS_PANEL:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.IOS_PANEL, v);
                break;
            case ID_SNOW:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.SNOWFLAKES, v);
                break;
            case ID_TIME_SECONDS:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.TIME_SECONDS, v);
                break;
            case ID_NO_ROUNDING:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.NO_ROUNDING, v);
                break;
            case ID_STICKER_TIME:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.STICKER_NO_TIME, v);
                break;
            case ID_KB_SCROLL:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.HIDE_KEYBOARD_SCROLL, v);
                break;
            case ID_GLASS:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.GLASS_STROKE, v);
                break;
            case ID_GOOEY:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.GOOEY_AVATAR, v);
                break;
            case ID_BOTTOM_TABS:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.HIDE_BOTTOM_TABS, v);
                break;
            case ID_HIDE_ALL_FOLDER:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.HIDE_ALL_FOLDER, v);
                break;
            case ID_KEEP_DIALOGS:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.KEEP_DIALOGS, v);
                break;
            case ID_PIN_SCRAMBLE:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.PIN_SCRAMBLE, v);
                break;
            case ID_DELETED_COUNTER:
                org.telegram.messenger.EdgeConfig.set(org.telegram.messenger.EdgeConfig.DELETED_COUNTER, v);
                org.telegram.messenger.NotificationCenter.getInstance(currentAccount).postNotificationName(
                        org.telegram.messenger.NotificationCenter.edgeDeletedCountsLoaded);
                break;
        }
    }

    private static UItem section(int page, IconBackgroundColors c, int icon, String title, String sub) {
        return SettingsActivity.SettingCell.Factory.of(ID_OPEN_BASE + page, c.top, c.bottom, icon, title, sub);
    }

    private static UItem check(int id, String title, String sub, boolean value) {
        UItem item = UItem.asButtonCheck(id, title, sub).setChecked(value);
        item.multiline = true;
        return item;
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        fillItemsForPage(page, items);
    }

    /** Same content as fillItems, but for any page: the settings search walks all pages this way. */
    private void fillItemsForPage(int p, ArrayList<UItem> items) {
        switch (p) {
            case PAGE_GHOST:
                fillGhost(items);
                break;
            case PAGE_SPY:
                fillSpy(items);
                break;
            case PAGE_CUSTOM:
                fillCustom(items);
                break;
            case PAGE_SECRET:
                fillSecret(items);
                break;
            case PAGE_LOOK:
                fillLook(items);
                break;
            case PAGE_TOOLS:
                fillTools(items);
                break;
            case PAGE_NOTIFY:
                fillNotify(items);
                break;
            case PAGE_HIDDEN:
                fillHidden(items);
                break;
            case PAGE_LOCKED_CHATS:
                fillLockedChats(items);
                break;
            case PAGE_NO_SAVE:
                fillNoSave(items);
                break;
            case PAGE_STORAGE:
                fillStorage(items);
                break;
            case PAGE_GHOST_CHATS:
                fillGhostChats(items);
                break;
            default:
                fillMain(items);
        }
    }

    private void fillMain(ArrayList<UItem> items) {
        addSettingsSearch(items);
        if (!settingsQuery.isEmpty()) {
            fillSettingsSearchResults(items);
            return;
        }
        items.add(UItem.asHeader(t("Privacy", "Приватность")));
        items.add(section(PAGE_GHOST, IconBackgroundColors.PURPLE, R.drawable.settings_privacy, t("Ghost mode", "Режим призрака"),
                t("Don't read, don't type, stay offline", "Не читать, не печатать, быть не в сети")));
        items.add(section(PAGE_SECRET, IconBackgroundColors.GREEN, R.drawable.settings_devices, t("Secret chats and timers", "Секретные чаты и таймеры"),
                t("No limits, timed media stay", "Без ограничений, таймер-медиа остаются")));
        items.add(section(PAGE_HIDDEN, IconBackgroundColors.GRAY, R.drawable.settings_privacy, t("Hidden mode", "Скрытый режим"),
                t("Decoy passcode, invisible accounts", "Второй код и невидимые аккаунты")));
        items.add(section(PAGE_LOCKED_CHATS, IconBackgroundColors.GRAY, R.drawable.permission_locked, t("Chats with fingerprint", "Чаты с отпечатком"),
                t("Ask for biometrics when opening a chat", "Спрашивать отпечаток при открытии чата")));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("History", "История")));
        items.add(section(PAGE_SPY, IconBackgroundColors.RED, R.drawable.settings_data, t("Spy mode", "Режим шпиона"),
                t("Deleted messages, edits, last seen", "Удалённые, правки, последний онлайн")));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("Appearance", "Оформление")));
        items.add(section(PAGE_CUSTOM, IconBackgroundColors.ORANGE, R.drawable.settings_chat, t("Customization", "Кастомизация"),
                t("Deleted mark, colors, ads", "Метка удалённых, цвета, реклама")));
        items.add(section(PAGE_LOOK, IconBackgroundColors.BLUE, R.drawable.settings_features, t("Look and privacy", "Вид и приватность"),
                t("Phone number, stories, photo quality", "Номер, истории, качество фото")));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("More", "Ещё")));
        items.add(section(PAGE_TOOLS, IconBackgroundColors.CYAN, R.drawable.settings_policy, t("Tools", "Инструменты"),
                t("Voice transcription, API keys", "Расшифровка голосовых, API-ключи")));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_OPEN_BASE + 8, IconBackgroundColors.BLUE_ALT.top, IconBackgroundColors.BLUE_ALT.bottom, R.drawable.settings_faq,
                t("FAQ and help", "FAQ и помощь"), t("Every feature explained in plain words", "Про каждую функцию простыми словами")));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_YEAR_REVIEW, IconBackgroundColors.ORANGE.top, IconBackgroundColors.ORANGE.bottom, R.drawable.settings_data,
                t("Year in review", "Итоги года"), t("Your year in numbers, as a story", "Твой год в цифрах, в формате сторис")));
        items.add(UItem.asShadow(t("EdgeGram is built on Telegram for Android. Your data stays on the device.", "EdgeGram построен на Telegram для Android. Ваши данные остаются на устройстве.")));
    }

    private void fillGhost(ArrayList<UItem> items) {
        items.add(UItem.asHeader(t("Ghost mode", "Режим призрака")));

        final ArrayList<UItem> unread = new ArrayList<>();
        unread.add(check(ID_GHOST_READ, t("Don't mark as read", "Не отмечать прочитанным"),
                t("Others do not see that you read their messages", "Собеседники не видят, что вы прочитали сообщение"), EdgeConfig.ghostRead()));
        unread.add(check(ID_GHOST_ON_ACTION, t("Read on action", "Читать при действиях"),
                t("When you send a message, the chat is marked as read automatically", "При отправке сообщения чат автоматически отмечается прочитанным"), EdgeConfig.ghostOnAction()));
        addGroup(items, 0, "ghost_unread", t("Read receipts", "Нечиталка"), unread);

        final ArrayList<UItem> ghost = new ArrayList<>();
        ghost.add(check(ID_GHOST_TYPING, t("Hide typing", "Скрывать набор текста"),
                t("The \"typing\" status is not sent", "Статус «печатает» не отправляется"), EdgeConfig.ghostTyping()));
        ghost.add(check(ID_GHOST_OFFLINE, t("Always offline", "Всегда не в сети"),
                t("Your online status is never sent", "Статус «в сети» не отправляется"), EdgeConfig.ghostOffline()));
        addGroup(items, 1, "ghost_presence", t("Ghost", "Призрак"), ghost);

        items.add(UItem.asHeader(t("Per-chat ghost", "Призрак по чатам")));
        final int ghostCount = EdgeConfig.countGhostChats(currentAccount);
        items.add(UItem.asButton(ID_GHOST_CHATS, t("Ghost in selected chats", "Призрак в выбранных чатах"),
                ghostCount == 0 ? t("None", "Нет") : chatsSelectedLabel(ghostCount)));
        items.add(UItem.asShadow(t("In these chats your read receipts and typing status are not sent. Works independently of the switches above.",
                "В этих чатах не отправляются отметки о прочтении и статус «печатает». Работает независимо от переключателей выше.")));

        items.add(check(ID_GHOST_STORIES, t("Silent stories", "Тихие истории"),
                t("Stories are watched without a view mark", "Истории просматриваются без отметки о просмотре"), EdgeConfig.ghostStories()));
        items.add(UItem.asShadow(null));
        items.add(check(ID_SEND_SILENT, t("Send without sound", "Отправлять без звука"),
                t("All your messages are sent silently by default", "Все ваши сообщения по умолчанию уходят без звука"), EdgeConfig.sendSilent()));
        items.add(UItem.asShadow(t("Without \"Read on action\" you stay unseen even after replying.", "Без «Читать при действиях» вы остаётесь непрочитавшим даже после ответа.")));
    }

    /** One setting as seen by the search: both languages, the page it lives on. */
    private static class SearchEntry {
        final int page;
        String enTitle = "", ruTitle = "", enSub = "", ruSub = "";

        SearchEntry(int page) {
            this.page = page;
        }

        boolean matches(String q) {
            return contains(enTitle, q) || contains(ruTitle, q) || contains(enSub, q) || contains(ruSub, q);
        }

        CharSequence title() {
            return t(enTitle, ruTitle);
        }

        CharSequence section() {
            final CharSequence name = pageTitle(page);
            return name == null ? "EdgeGram" : name;
        }

        private static boolean contains(String s, String q) {
            return s != null && s.length() > 0 && s.toLowerCase(java.util.Locale.ROOT).contains(q);
        }
    }

    private void addSettingsSearch(ArrayList<UItem> items) {
        final Context ctx = getParentActivity() != null ? getParentActivity() : getContext();
        if (ctx == null) {
            return;
        }
        final boolean dark = org.telegram.ui.ActionBar.Theme.isCurrentThemeDark();
        int hintColor = org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteGrayText2);
        int textColor = org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhiteBlackText);
        int iconColor = hintColor;
        if (hintColor == 0) {
            hintColor = dark ? 0xFF8A97A3 : 0xFF7A848E;
        }
        if (textColor == 0) {
            textColor = dark ? 0xFFFFFFFF : 0xFF000000;
        }
        if (iconColor == 0) {
            iconColor = hintColor;
        }
        int cardColor = org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_windowBackgroundWhite);
        if (cardColor == 0) {
            cardColor = dark ? 0xFF1C1F24 : 0xFFFFFFFF;
        }
        if (settingsSearch == null) {
            final android.widget.LinearLayout box = new android.widget.LinearLayout(ctx);
            box.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            box.setGravity(android.view.Gravity.CENTER_VERTICAL);
            box.setPadding(AndroidUtilities.dp(14), 0, AndroidUtilities.dp(14), 0);

            final android.widget.ImageView icon = new android.widget.ImageView(ctx);
            icon.setImageResource(R.drawable.msg_search);
            icon.setColorFilter(iconColor);
            android.widget.LinearLayout.LayoutParams ip = new android.widget.LinearLayout.LayoutParams(AndroidUtilities.dp(20), AndroidUtilities.dp(20));
            ip.rightMargin = AndroidUtilities.dp(10);
            box.addView(icon, ip);

            settingsSearch = new android.widget.EditText(ctx);
            settingsSearch.setSingleLine(true);
            settingsSearch.setBackground(null);
            settingsSearch.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 15);
            settingsSearch.setHint(t("Search settings", "Поиск по настройкам"));
            settingsSearch.setHintTextColor(hintColor);
            settingsSearch.setTextColor(textColor);
            settingsSearch.setPadding(0, 0, 0, 0);
            settingsSearch.setText(settingsQuery);
            box.addView(settingsSearch, new android.widget.LinearLayout.LayoutParams(0, AndroidUtilities.dp(48), 1f));
            settingsSearchHolder = box;

            settingsSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(android.text.Editable e) {
                    final String q = e.toString().trim();
                    if (!q.equals(settingsQuery)) {
                        settingsQuery = q;
                        searchFocusPending = true;
                        rebuildList();
                    }
                }
            });
        }
        if (settingsSearchHolder != null) {
            final android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable();
            bg.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
            bg.setCornerRadius(AndroidUtilities.dp(18));
            if (EdgeConfig.glassEnhanced()) {
                final int alpha = Math.round(Color.alpha(cardColor) * EdgeConfig.glassOpacityPercent() / 100f);
                bg.setColor(Color.argb(alpha, Color.red(cardColor), Color.green(cardColor), Color.blue(cardColor)));
                final int highlight = Math.min(210, (dark ? 24 : 48) + EdgeConfig.glassHighlightPercent() * 155 / 100);
                bg.setStroke(AndroidUtilities.dp(1), Color.argb(highlight, 255, 255, 255));
            } else {
                bg.setColor(cardColor);
            }
            settingsSearchHolder.setBackground(bg);
            settingsSearch.setTextColor(textColor);
            settingsSearch.setHintTextColor(hintColor);
            if (settingsSearchHolder.getChildCount() > 0
                    && settingsSearchHolder.getChildAt(0) instanceof android.widget.ImageView) {
                ((android.widget.ImageView) settingsSearchHolder.getChildAt(0)).setColorFilter(iconColor);
            }
        }
        items.add(UItem.asCustom(settingsSearchHolder, 62));
        items.add(UItem.asShadow(null));
        if (searchFocusPending) {
            searchFocusPending = false;
            final android.widget.EditText field = settingsSearch;
            field.post(() -> {
                if (field.isAttachedToWindow()) {
                    field.requestFocus();
                    field.setSelection(field.getText().length());
                    AndroidUtilities.showKeyboard(field);
                }
            });
        }
    }

    private void fillSettingsSearchResults(ArrayList<UItem> items) {
        ensureSearchIndex();
        final String q = settingsQuery.toLowerCase(java.util.Locale.ROOT);
        int shown = 0;
        if (searchIndex != null) {
            for (int i = 0, n = searchIndex.size(); i < n && shown < 50; i++) {
                final SearchEntry e = searchIndex.get(i);
                if (!e.matches(q)) {
                    continue;
                }
                items.add(UItem.asButton(ID_SEARCH_RESULT_BASE + i, e.title(), e.section()));
                shown++;
            }
        }
        if (shown == 0) {
            items.add(UItem.asHeader(t("Nothing found", "Ничего не найдено")));
        }
        items.add(UItem.asShadow(null));
    }

    /** Walks every settings page twice, once per language, so the search answers in both. */
    private void ensureSearchIndex() {
        if (searchIndex != null) {
            return;
        }
        final int[] pages = {PAGE_GHOST, PAGE_SPY, PAGE_CUSTOM, PAGE_SECRET, PAGE_LOOK, PAGE_TOOLS, PAGE_NOTIFY, PAGE_HIDDEN};
        final ArrayList<SearchEntry> index = new ArrayList<>();
        searchIndexBuilding = true;
        try {
            final java.util.HashMap<Integer, ArrayList<SearchEntry>> enPages = new java.util.HashMap<>();
            EdgeConfig.trLocaleOverride = "en";
            for (int p : pages) {
                final ArrayList<UItem> pageItems = new ArrayList<>();
                fillItemsForPage(p, pageItems);
                final ArrayList<SearchEntry> entries = new ArrayList<>();
                for (int i = 0, n = pageItems.size(); i < n; i++) {
                    final SearchEntry e = toSearchEntry(p, pageItems.get(i));
                    if (e != null) {
                        entries.add(e);
                    }
                }
                enPages.put(p, entries);
            }
            EdgeConfig.trLocaleOverride = "ru";
            for (int p : pages) {
                final ArrayList<UItem> pageItems = new ArrayList<>();
                fillItemsForPage(p, pageItems);
                final ArrayList<SearchEntry> entries = enPages.get(p);
                int k = 0;
                for (int i = 0, n = pageItems.size(); i < n; i++) {
                    final UItem item = pageItems.get(i);
                    if (!isIndexable(item)) {
                        continue;
                    }
                    if (entries != null && k < entries.size()) {
                        final SearchEntry e = entries.get(k);
                        e.ruTitle = String.valueOf(item.text);
                        e.ruSub = item.subtext == null ? "" : String.valueOf(item.subtext);
                        index.add(e);
                    }
                    k++;
                }
            }
        } catch (Throwable e) {
            org.telegram.messenger.FileLog.e(e);
        } finally {
            EdgeConfig.trLocaleOverride = null;
            searchIndexBuilding = false;
        }
        searchIndex = index;
    }

    private static boolean isIndexable(UItem item) {
        return item != null && item.id > 0 && item.text != null
                && !(item.id >= ID_OPEN_BASE && item.id < ID_OPEN_BASE + 20)
                && !(item.id >= ID_SEARCH_RESULT_BASE);
    }

    private static SearchEntry toSearchEntry(int page, UItem item) {
        if (!isIndexable(item)) {
            return null;
        }
        final SearchEntry e = new SearchEntry(page);
        e.enTitle = String.valueOf(item.text);
        e.enSub = item.subtext == null ? "" : String.valueOf(item.subtext);
        return e;
    }

    private void fillSpy(ArrayList<UItem> items) {
        org.telegram.messenger.EdgeStore.getInstance(currentAccount).pruneIfNeeded();

        items.add(UItem.asHeader(t("Saving", "Сохранение")));
        items.add(check(ID_KEEP_DELETED, t("Keep deleted messages", "Сохранять удалённые сообщения"),
                t("They stay in the chat with a mark", "Остаются в чате с пометкой"), EdgeConfig.keepDeleted()));
        items.add(check(ID_KEEP_DIALOGS, t("Keep deleted chats", "Сохранять удалённые чаты"),
                t("Deleted channels and groups stay in the list, history opens read-only",
                        "Удалённые каналы и группы остаются в списке, история открывается только для чтения"),
                org.telegram.messenger.EdgeConfig.keepDialogs()));
        items.add(UItem.asButton(ID_KEPT_DIALOGS, t("Saved chats", "Сохранённые чаты"),
                String.valueOf(org.telegram.messenger.EdgeKeptDialogs.list(currentAccount).size())));
        items.add(check(ID_KEEP_EDITS, t("Keep edit history", "Сохранять историю правок"),
                t("Long-press an edited message \u2192 \"Edit history\"", "Долгое нажатие на изменённое сообщение \u2192 «История правок»"), EdgeConfig.keepEdits()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("Deleted media", "Медиа удалёнок")));
        items.add(check(ID_MEDIA_PRELOAD, t("Download media in advance", "Скачивать медиа заранее"),
                t("Photos, videos and voice messages are downloaded right after they arrive", "Фото, видео и голосовые скачиваются сразу после получения"),
                EdgeConfig.preloadDeletedMedia()));
        items.add(check(ID_MEDIA_REDOWNLOAD, t("Try downloading when deleted", "Докачивать при удалении"),
                t("If the file is not here yet, try to download it at deletion", "Если файла ещё нет — пробуем скачать в момент удаления"),
                EdgeConfig.redownloadDeletedMedia()));
        items.add(UItem.asButton(ID_MEDIA_KIND, t("What to download", "Что скачивать"), deletedMediaKindLabel()));
        items.add(UItem.asButton(ID_MEDIA_NETWORK, t("When to download", "Когда скачивать"),
                EdgeConfig.deletedMediaWifiOnly() ? t("Wi-Fi only", "Только Wi-Fi") : t("Any network", "Любая сеть")));
        items.add(UItem.asButton(ID_MEDIA_LIMIT, t("File size limit", "Лимит файла"), deletedMediaLimitLabel()));
        items.add(UItem.asShadow(t("Works only in chats where deleted messages are kept. Auto-download uses traffic and storage.",
                "Работает только для чатов, где сохраняются удалёнки. Автозагрузка расходует трафик и место.")));

        items.add(UItem.asHeader(t("Database", "База")));
        items.add(UItem.asButton(ID_ALL_DELETED, t("All deleted", "Все удалёнки"),
                t("Browse, search, export", "Листать, искать, выгружать")));
        items.add(UItem.asButton(ID_DIARY, t("Diary in HTML", "Дневник в HTML"),
                t("All deleted messages and edits in one file", "Все удалёнки и правки одним файлом")));
        items.add(UItem.asButton(ID_STATS, t("Storage", "Хранилище"), statsText()));
        items.add(UItem.asButton(ID_CLEAR, t("Clear saved history", "Очистить сохранённую историю")));
        items.add(UItem.asShadow(t("Only messages already loaded on this device can be kept. Clearing removes the \"deleted\" marks and edit history.",
                "Сохраняются только сообщения, уже загруженные на это устройство. Очистка убирает метки «удалено» и историю правок.")));

        items.add(UItem.asHeader(t("Online status", "Статус в сети")));
        items.add(check(ID_LAST_SEEN, t("Keep last seen", "Сохранять последний онлайн"),
                t("Remembers the last exact time you saw a person online and shows \u00ABapprox. at 21:14\u00BB when their status is hidden",
                        "Запоминает последнее точное время, когда вы видели человека в сети, и показывает \u00ABпримерно в 21:14\u00BB, если статус скрыт"),
                EdgeConfig.get(EdgeConfig.SAVE_LAST_SEEN, true)));
        items.add(UItem.asShadow(null));
    }

    private String glassPresetLabel() {
        final int o = EdgeConfig.glassOpacityPercent();
        final int b = EdgeConfig.glassBlurDp();
        final int h = EdgeConfig.glassHighlightPercent();
        if (o == 55 && b == 16 && h == 60) {
            return t("Obsidian", "Обсидиан");
        }
        if (o == 45 && b == 24 && h == 90) {
            return t("Ice", "Лёд");
        }
        if (o == 65 && b == 12 && h == 50) {
            return t("Frost", "Мороз");
        }
        return t("Custom", "Свой");
    }

    private void afterGlassChange() {
        refreshViews();
        if (getParentActivity() != null) {
            android.widget.Toast.makeText(getParentActivity(),
                    t("Restart EdgeGram to apply the glass changes", "Перезапустите EdgeGram, чтобы применить изменения стекла"),
                    android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private void showGlassPresetDialog() {
        final AlertDialog.Builder dialog = new AlertDialog.Builder(getParentActivity());
        dialog.setTitle(t("Glass preset", "Пресет стекла"));
        dialog.setItems(new CharSequence[]{
                t("Obsidian — smoky dark glass", "Обсидиан — дымчатое тёмное стекло"),
                t("Ice — airy and very transparent", "Лёд — воздушное и самое прозрачное"),
                t("Frost — denser, softer blur", "Мороз — плотнее и мягче размытие")}, (d, which) -> {
            EdgeConfig.applyGlassPreset(which);
            afterGlassChange();
        });
        dialog.setNegativeButton(t("Cancel", "Отмена"), null);
        dialog.show();
    }

    private void showGlassOpacityDialog() {
        final int[] values = {35, 45, 55, 65, 75, 85};
        final CharSequence[] labels = new CharSequence[values.length];
        for (int i = 0; i < values.length; i++) {
            labels[i] = values[i] + "%";
        }
        final AlertDialog.Builder dialog = new AlertDialog.Builder(getParentActivity());
        dialog.setTitle(t("Glass opacity", "Прозрачность стекла"));
        dialog.setItems(labels, (d, which) -> {
            EdgeConfig.setGlassOpacityPercent(values[which]);
            afterGlassChange();
        });
        dialog.setNegativeButton(t("Cancel", "Отмена"), null);
        dialog.show();
    }

    private void showGlassBlurDialog() {
        final int[] values = {6, 10, 12, 16, 20, 24, 28};
        final CharSequence[] labels = new CharSequence[values.length];
        for (int i = 0; i < values.length; i++) {
            labels[i] = values[i] + " dp";
        }
        final AlertDialog.Builder dialog = new AlertDialog.Builder(getParentActivity());
        dialog.setTitle(t("Glass blur", "Размытие стекла"));
        dialog.setItems(labels, (d, which) -> {
            EdgeConfig.setGlassBlurDp(values[which]);
            afterGlassChange();
        });
        dialog.setNegativeButton(t("Cancel", "Отмена"), null);
        dialog.show();
    }

    private void showGlassHighlightDialog() {
        final int[] values = {0, 20, 40, 60, 80, 100};
        final CharSequence[] labels = new CharSequence[values.length];
        for (int i = 0; i < values.length; i++) {
            labels[i] = values[i] + "%";
        }
        final AlertDialog.Builder dialog = new AlertDialog.Builder(getParentActivity());
        dialog.setTitle(t("Glass highlight", "Блик стекла"));
        dialog.setItems(labels, (d, which) -> {
            EdgeConfig.setGlassHighlightPercent(values[which]);
            afterGlassChange();
        });
        dialog.setNegativeButton(t("Cancel", "Отмена"), null);
        dialog.show();
    }

    private String deletedMediaKindLabel() {
        switch (EdgeConfig.deletedMediaKind()) {
            case 0:
                return t("Photos", "Фото");
            case 2:
                return t("Photos, videos, voice and files", "Фото, видео, голосовые и файлы");
            default:
                return t("Photos and videos", "Фото и видео");
        }
    }

    private String deletedMediaLimitLabel() {
        final int mb = EdgeConfig.deletedMediaLimitMb();
        if (mb <= 0) {
            return t("No limit", "Без лимита");
        }
        if (mb == 1024) {
            return t("1 GB", "1 ГБ");
        }
        return mb + " " + t("MB", "МБ");
    }

    private void showDeletedMediaKindDialog() {
        final org.telegram.ui.ActionBar.AlertDialog.Builder builder =
                new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
        builder.setTitle(t("What to download", "Что скачивать"));
        builder.setItems(new CharSequence[]{
            t("Photos", "Фото"),
            t("Photos and videos", "Фото и видео"),
            t("Photos, videos, voice and files", "Фото, видео, голосовые и файлы")}, (dialog, which) -> {
            EdgeConfig.setDeletedMediaKind(which);
            refreshViews();
        });
        builder.setNegativeButton(t("Cancel", "Отмена"), null);
        builder.show();
    }

    private void showDeletedMediaNetworkDialog() {
        final org.telegram.ui.ActionBar.AlertDialog.Builder builder =
                new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
        builder.setTitle(t("When to download", "Когда скачивать"));
        builder.setItems(new CharSequence[]{
                t("Wi-Fi only", "Только Wi-Fi"),
                t("Any network", "Любая сеть")}, (dialog, which) -> {
            EdgeConfig.set(EdgeConfig.DELETED_MEDIA_WIFI_ONLY, which == 0);
            refreshViews();
        });
        builder.setNegativeButton(t("Cancel", "Отмена"), null);
        builder.show();
    }

    private void showDeletedMediaLimitDialog() {
        final int[] values = {40, 200, 400, 600, 1024, 0};
        final String[] labels = {
                "40 " + t("MB", "МБ"),
                "200 " + t("MB", "МБ"),
                "400 " + t("MB", "МБ"),
                "600 " + t("MB", "МБ"),
                t("1 GB", "1 ГБ"),
                t("No limit", "Без лимита")
        };
        final org.telegram.ui.ActionBar.AlertDialog.Builder builder =
                new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
        builder.setTitle(t("File size limit", "Лимит файла"));
        builder.setItems(labels, (dialog, which) -> {
            EdgeConfig.setDeletedMediaLimitMb(values[which]);
            refreshViews();
        });
        builder.setNegativeButton(t("Cancel", "Отмена"), null);
        builder.show();
    }

    /** Screen with the donut chart, the size limit and the list of chats by size. */
    private void fillStorage(ArrayList<UItem> items) {
        final org.telegram.messenger.EdgeStore store = org.telegram.messenger.EdgeStore.getInstance(currentAccount);
        final long deletedBytes = store.deletedBytes();
        final long editsBytes = store.editsBytes();
        final long[] media = store.mediaBytes();
        final long total = deletedBytes + editsBytes + media[0] + media[1] + media[2];

        final org.telegram.ui.Components.EdgeStorageChart chart = new org.telegram.ui.Components.EdgeStorageChart(getContext());
        chart.setData(deletedBytes, editsBytes, media[0], media[1], media[2]);
        items.add(UItem.asCustom(chart, 232));
        items.add(UItem.asShadow(total > 0
                ? t("Space taken by the saved deleted messages and the edit history on this phone.",
                    "Столько занимают сохранённые удалёнки и история правок на этом телефоне.")
                : t("Nothing saved yet.", "Пока ничего не сохранено.")));

        items.add(UItem.asHeader(t("What takes space", "Что занимает место")));
        items.add(UItem.asButton(ID_STORAGE_TEXT, t("Deleted messages", "Удалённые сообщения"), shareOf(deletedBytes, total)));
        items.add(UItem.asButton(ID_STORAGE_EDITS, t("Edit history", "История правок"), shareOf(editsBytes, total)));
        if (media[0] > 0) {
            items.add(UItem.asButton(ID_STORAGE_PHOTO, t("Photos", "Фото"), shareOf(media[0], total)));
        }
        if (media[1] > 0) {
            items.add(UItem.asButton(ID_STORAGE_VIDEO, t("Videos", "Видео"), shareOf(media[1], total)));
        }
        if (media[2] > 0) {
            items.add(UItem.asButton(ID_STORAGE_FILES, t("Files", "Файлы"), shareOf(media[2], total)));
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("Maximum size", "Максимальный размер")));
        final org.telegram.ui.Components.EdgeStorageSlider slider = new org.telegram.ui.Components.EdgeStorageSlider(getContext());
        slider.setSelected(org.telegram.messenger.EdgeConfig.storageLimitMb());
        slider.setOnChange(mb -> {
            org.telegram.messenger.EdgeConfig.setStorageLimitMb(mb);
            if (mb > 0) {
                org.telegram.messenger.Utilities.globalQueue.postRunnable(() ->
                        org.telegram.messenger.EdgeStore.getInstance(currentAccount).pruneToBytes(mb * 1024L * 1024L));
            }
            rebuildList();
        });
        items.add(UItem.asCustom(slider, 66));
        items.add(UItem.asShadow(t("When the limit is reached the oldest records are dropped first.",
                "Когда предел достигнут, первыми стираются самые старые записи.")));

        items.add(UItem.asHeader(t("Keep for", "Хранить")));
        final int days = org.telegram.messenger.EdgeConfig.retentionDays();
        items.add(retentionRow(ID_RETENTION_FOREVER, 0, t("Forever", "Бессрочно"), days));
        items.add(retentionRow(ID_RETENTION_30, 30, t("30 days", "30 дней"), days));
        items.add(retentionRow(ID_RETENTION_90, 90, t("90 days", "90 дней"), days));
        items.add(retentionRow(ID_RETENTION_365, 365, t("A year", "1 год"), days));
        items.add(UItem.asShadow(null));

        final ArrayList<long[]> sizes = store.dialogBytes(6);
        if (!sizes.isEmpty()) {
            items.add(UItem.asHeader(t("Chats", "Чаты")));
            for (int i = 0; i < sizes.size(); i++) {
                final long[] pair = sizes.get(i);
                items.add(UItem.asButton(0, storageDialogName(pair[0]),
                        org.telegram.ui.Components.EdgeStorageChart.formatSize(pair[1])));
            }
            items.add(UItem.asShadow(null));
        }

        items.add(UItem.asButton(ID_CLEAR, t("Clear all saved data", "Очистить всё сохранённое"),
                org.telegram.ui.Components.EdgeStorageChart.formatSize(total)));
        items.add(UItem.asShadow(t("Only the EdgeGram copy is removed. The messages themselves stay in Telegram as they were.",
                "Удаляется только копия EdgeGram. Сами сообщения в Telegram остаются как были.")));
    }

    private void applyRetention(int days) {
        org.telegram.messenger.EdgeConfig.setRetentionDays(days);
        if (days > 0) {
            org.telegram.messenger.Utilities.globalQueue.postRunnable(() ->
                    org.telegram.messenger.EdgeStore.getInstance(currentAccount).pruneOlderThan(days));
        }
        rebuildList();
    }

    private UItem retentionRow(int id, int days, CharSequence label, int currentDays) {
        return UItem.asButton(id, label, days == currentDays ? "\u2713" : "");
    }

    private String shareOf(long bytes, long total) {
        final String size = org.telegram.ui.Components.EdgeStorageChart.formatSize(bytes);
        if (total <= 0 || bytes <= 0) {
            return size;
        }
        final int percent = (int) Math.round(bytes * 100.0 / total);
        return size + " \u00B7 " + percent + "%";
    }

    private String storageDialogName(long did) {
        try {
            final org.telegram.messenger.MessagesController mc = org.telegram.messenger.MessagesController.getInstance(currentAccount);
            if (did > 0) {
                final org.telegram.tgnet.TLRPC.User user = mc.getUser(did);
                if (user != null) {
                    return org.telegram.messenger.ContactsController.formatName(user.first_name, user.last_name);
                }
            } else {
                final org.telegram.tgnet.TLRPC.Chat chat = mc.getChat(-did);
                if (chat != null) {
                    return chat.title;
                }
            }
        } catch (Throwable ignore) {
        }
        return t("chat", "чат") + " " + did;
    }

    private String retentionLabel() {
        final int days = EdgeConfig.retentionDays();
        if (days <= 0) {
            return t("forever", "бесконечно");
        }
        if (days == 30) {
            return t("30 days", "30 дней");
        }
        if (days == 90) {
            return t("90 days", "90 дней");
        }
        if (days == 365) {
            return t("a year", "1 год");
        }
        return days + " " + t("days", "дн.");
    }

    private void showRetentionDialog() {
        final android.content.Context ctx = getParentActivity() != null ? getParentActivity() : getContext();
        if (ctx == null) {
            return;
        }
        final int[] values = {0, 30, 90, 365};
        final String[] labels = {
                t("Forever", "Бесконечно"),
                t("30 days", "30 дней"),
                t("90 days", "90 дней"),
                t("A year", "1 год")
        };
        final org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(ctx);
        builder.setTitle(t("Keep deleted messages for", "Сколько хранить удалёнки"));
        builder.setItems(labels, (dialog, which) -> {
            final int days = values[which];
            EdgeConfig.setRetentionDays(days);
            refreshViews();
            if (days > 0) {
                org.telegram.messenger.Utilities.globalQueue.postRunnable(() -> {
                    final int removed = org.telegram.messenger.EdgeStore.getInstance(currentAccount).pruneOlderThan(days);
                    org.telegram.messenger.AndroidUtilities.runOnUIThread(() -> {
                        if (getContext() != null) {
                            android.widget.Toast.makeText(getContext(),
                                    removed > 0
                                            ? t("Removed old records: ", "Удалено старых записей: ") + removed
                                            : t("Nothing older than that", "Старше этого ничего нет"),
                                    android.widget.Toast.LENGTH_SHORT).show();
                        }
                        refreshViews();
                    });
                });
            }
        });
        builder.setNegativeButton(t("Cancel", "Отмена"), null);
        builder.show();
    }

    private String statsText() {
        try {
            int[] st = EdgeStore.getInstance(currentAccount).counts();
            return t(st[0] + " deleted, " + st[1] + " edits", st[0] + " удалено, " + st[1] + " правок");
        } catch (Throwable e) {
            return "";
        }
    }

    /** Gathers the saved history off the UI thread, resolves chat names on it, then writes the HTML file. */
    private void exportDiary(final android.net.Uri uri) {
        final android.content.Context ctx = getContext();
        android.widget.Toast.makeText(ctx, t("Collecting the diary…", "Собираю дневник…"), android.widget.Toast.LENGTH_SHORT).show();
        org.telegram.messenger.Utilities.globalQueue.postRunnable(() -> {
            final ArrayList<org.telegram.messenger.EdgeStore.Hit> hits =
                    org.telegram.messenger.EdgeStore.getInstance(currentAccount).search("", 0, 100000);
            org.telegram.messenger.AndroidUtilities.runOnUIThread(() -> {
                final java.util.HashMap<Long, String> names = new java.util.HashMap<>();
                try {
                    final org.telegram.messenger.MessagesController mc = org.telegram.messenger.MessagesController.getInstance(currentAccount);
                    for (int i = 0, n = hits.size(); i < n; i++) {
                        final long did = hits.get(i).uid;
                        if (names.containsKey(did)) {
                            continue;
                        }
                        String name = null;
                        if (did > 0) {
                            final org.telegram.tgnet.TLRPC.User user = mc.getUser(did);
                            if (user != null) {
                                name = org.telegram.messenger.ContactsController.formatName(user.first_name, user.last_name);
                            }
                        } else {
                            final org.telegram.tgnet.TLRPC.Chat chat = mc.getChat(-did);
                            if (chat != null) {
                                name = chat.title;
                            }
                        }
                        names.put(did, name);
                    }
                } catch (Throwable e) {
                    org.telegram.messenger.FileLog.e(e);
                }
                org.telegram.messenger.Utilities.globalQueue.postRunnable(() -> {
                    boolean ok = false;
                    try {
                        final String html = EdgeDiary.buildHtml(hits, names, currentAccount);
                        java.io.OutputStream os = ctx.getContentResolver().openOutputStream(uri);
                        if (os != null) {
                            os.write(html.getBytes("UTF-8"));
                            os.close();
                            ok = true;
                        }
                    } catch (Throwable e) {
                        org.telegram.messenger.FileLog.e(e);
                    }
                    final boolean written = ok;
                    org.telegram.messenger.AndroidUtilities.runOnUIThread(() -> {
                        if (ctx != null) {
                            android.widget.Toast.makeText(ctx, written
                                            ? t("Diary saved", "Дневник сохранён")
                                            : t("Could not export", "Не удалось экспортировать"),
                                    android.widget.Toast.LENGTH_SHORT).show();
                        }
                    });
                });
            });
        });
    }

    /** Repaints the live previews and rebuilds the list, so changes show immediately. */
    private void refreshViews() {
        if (chatPreview != null) {
            chatPreview.invalidate();
        }
        if (listPreview != null) {
            listPreview.invalidate();
        }
        if (palette != null) {
            palette.invalidate();
        }
        if (stickerPreview != null) {
            stickerPreview.invalidate();
        }
        if (glassPreview != null) {
            glassPreview.invalidate();
        }
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(false);
        }
    }

    /** Repaints only the preview widgets, without rebuilding the whole list. */
    private void refreshPreviewsOnly() {
        if (chatPreview != null) {
            chatPreview.invalidate();
        }
        if (listPreview != null) {
            listPreview.invalidate();
        }
        if (palette != null) {
            palette.invalidate();
        }
    }

    private void fillCustom(ArrayList<UItem> items) {
        if (chatPreview == null) {
            chatPreview = new EdgePreviewView(getContext(), EdgePreviewView.MODE_CHAT);
        }
        chatPreview.invalidate();
        items.add(UItem.asHeader(t("Preview", "Превью")));
        items.add(UItem.asCustom(chatPreview, 186));
        items.add(UItem.asHeader(t("Deleted messages", "Удалённые сообщения")));
        items.add(check(ID_DIM, t("Semi-transparent deleted", "Полупрозрачные удалёнки"),
                t("Deleted messages are dimmed", "Удалённые сообщения затемняются"), EdgeConfig.dimDeleted()));
        items.add(UItem.asButton(ID_MARK_TEXT, t("Mark", "Метка удалёнок"), EdgeConfig.getMarkText()));
        if (palette == null) {
            palette = new PaletteView(getContext(), this::refreshPreviewsOnly,
                    () -> EdgeMarks.showColorPicker(this, this::refreshPreviewsOnly, this::refreshViews));
        }
        items.add(UItem.asCustom(palette, 70));
        items.add(UItem.asShadow(t("Pick a color for the mark. You can set any text or an emoji, e.g. a trash can.", "Выберите цвет метки. Текст можно задать любой, в том числе смайлик, например мусорное ведро.")));

        items.add(UItem.asHeader(t("Interface", "Интерфейс")));
        items.add(check(ID_TIME_SECONDS, t("Time with seconds", "Время с секундами"),
                t("Message time is shown as 12:34:56", "Время сообщений показывается как 12:34:56"), EdgeConfig.timeWithSeconds()));
        items.add(check(ID_NO_ROUNDING, t("No number rounding", "Без сокращения чисел"),
                t("4.8K becomes 4777", "4.8K превращается в 4777"), EdgeConfig.noRounding()));
        items.add(cycle(ID_TABLET, t("Tablet mode", "Планшетный режим"), tabletLabel()));
        items.add(check(ID_STICKER_TIME, t("Hide time on stickers", "Скрывать время на стикерах"),
                t("No clock in the corner of stickers", "Без часов в углу стикеров"), EdgeConfig.stickerNoTime()));
        items.add(check(ID_SHOW_USER_ID, t("Show user ID in profile", "Показывать ID пользователя в профиле"),
                t("Adds an item with the numeric ID to the profile menu, tap it to copy", "Добавляет в меню профиля пункт с числовым ID, нажатие копирует его"), EdgeConfig.showUserId()));
        items.add(check(ID_MINI_AVATAR, t("Mini sender avatars", "Мини-аватарки отправителей"),
                t("Small avatar next to the sender name in the chat list", "Маленький аватар рядом с именем отправителя в списке чатов"), EdgeConfig.miniSenderAvatar()));
        items.add(check(ID_MEDIA_PREVIEW, t("Media preview in chat list", "Превью медиа в списке чатов"),
                t("Show thumbnails of the last photo or video", "Показывать миниатюры последнего фото или видео"), EdgeConfig.mediaPreview()));
        if (stickerPreview == null) {
            stickerPreview = new EdgeStickerPreviewView(getContext());
        }
        stickerPreview.invalidate();
        items.add(UItem.asCustomShadow(stickerPreview, 210));
        items.add(UItem.asButton(ID_STICKER_SIZE, t("Sticker size", "Размер стикеров"), EdgeConfig.stickerSize() + " dp"));
        items.add(UItem.asButton(ID_SPEED_BOOST, t("Download speed", "Скорость загрузки"), EdgeConfig.speedBoostName()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("Layout", "Раскладка")));
        items.add(check(ID_BOTTOM_TABS, t("Hide bottom tabs", "Скрыть нижние вкладки"),
                t("The tab bar at the bottom of the chat list disappears", "Нижняя панель вкладок в списке чатов пропадает"), EdgeConfig.hideBottomTabs()));
        items.add(check(ID_HIDE_ALL_FOLDER, t("Hide the \u00ABAll\u00BB tab", "Скрыть вкладку «Все»"),
                t("The chat list opens on the first folder and \u00ABAll\u00BB is gone. Chats outside every folder would not be visible", "Список чатов открывается на первой папке, «Все» исчезает. Чаты вне всех папок станут не видны"), EdgeConfig.hideAllFolder()));
        items.add(check(ID_KB_SCROLL, t("Hide keyboard on scroll", "Скрывать клавиатуру при прокрутке"),
                t("The keyboard closes when you scroll the chat", "Клавиатура закрывается при прокрутке чата"), EdgeConfig.hideKeyboardOnScroll()));
        items.add(check(ID_GOOEY, t("\"Sticky\" avatar animation", "«Липкая» анимация аватара"),
                t("Profile avatar melts into the header when you scroll", "Аватар профиля «растворяется» в шапке при прокрутке"), EdgeConfig.gooeyAvatar()));
        items.add(check(ID_GLASS, t("Glass outlines", "Контуры стеклянных элементов"),
                t("Thin light outline around glass panels", "Тонкая светлая обводка у стеклянных панелей"), EdgeConfig.glassStroke()));
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("EdgeGram Glass", "Стекло EdgeGram")));
        items.add(check(ID_GLASS_ENHANCED, t("Stronger glass", "Более выраженное стекло"),
                t("More transparent panels, stronger blur and a brighter rim over Telegram's glass",
                        "Прозрачнее панели, сильнее размытие и ярче блик поверх стекла Telegram"),
                EdgeConfig.glassEnhanced()));
        if (EdgeConfig.glassEnhanced()) {
            if (glassPreview == null) {
                glassPreview = new EdgeGlassPreviewView(getContext());
                glassPreview.setOnClickListener(v -> showGlassPresetDialog());
            }
            glassPreview.invalidate();
            items.add(UItem.asCustomShadow(glassPreview, 238));
            items.add(UItem.asShadow(t("Tap the preview to change the preset. Lower opacity lets more wallpaper through; more blur softens the background; more highlight brightens the rim.",
                    "Нажмите на превью, чтобы сменить пресет. Меньше прозрачность — сильнее видны обои; больше размытие — мягче фон; больше блик — ярче светлая кайма.")));
            items.add(UItem.asButton(ID_GLASS_PRESET, t("Glass preset", "Пресет стекла"), glassPresetLabel()));
            items.add(UItem.asButton(ID_GLASS_OPACITY, t("Glass opacity", "Прозрачность стекла"),
                    EdgeConfig.glassOpacityPercent() + "%"));
            items.add(UItem.asButton(ID_GLASS_BLUR, t("Glass blur", "Размытие стекла"),
                    EdgeConfig.glassBlurDp() + " dp"));
            items.add(UItem.asButton(ID_GLASS_HIGHLIGHT, t("Glass highlight", "Блик стекла"),
                    EdgeConfig.glassHighlightPercent() + "%"));
            items.add(check(ID_GLASS_BUBBLES, t("Glass message bubbles", "Стеклянные пузыри сообщений"),
                    t("Text bubbles become translucent and let the wallpaper show through",
                            "Текстовые пузыри становятся полупрозрачными, видно обои"),
                    EdgeConfig.glassBubbles()));
            items.add(UItem.asShadow(t("Changes to blur apply after restarting the app", "Изменения размытия применятся после перезапуска приложения")));
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("Useful", "Полезное")));
        items.add(check(ID_NO_ADS, t("Hide ads", "Отключить рекламу"),
                t("Sponsored messages are not shown", "Спонсорские сообщения не показываются"), EdgeConfig.noAds()));
        items.add(check(ID_RESTRICTED, t("Allow saving and copying", "Разрешить сохранение и копирование"),
                t("Works in chats with restricted content", "Работает и в чатах с запретом копирования"), EdgeConfig.allowRestricted()));
        items.add(check(ID_LOCAL_PREMIUM, t("Local Premium", "Локальный Premium"),
                t("Unlocks Premium interface locally. Server features still need a real subscription", "Открывает Premium-интерфейс локально. Серверные функции требуют настоящей подписки"), EdgeConfig.localPremium()));
        items.add(UItem.asShadow(null));
    }

    private void openNotificationSettings() {
        if (getParentActivity() == null) {
            return;
        }
        try {
            android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            intent.putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, getParentActivity().getPackageName());
            getParentActivity().startActivity(intent);
        } catch (Throwable e) {
            openAppDetails();
        }
    }

    private void openAppDetails() {
        if (getParentActivity() == null) {
            return;
        }
        try {
            android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(android.net.Uri.parse("package:" + getParentActivity().getPackageName()));
            getParentActivity().startActivity(intent);
        } catch (Throwable ignore) {
        }
    }

    private void requestIgnoreBattery() {
        if (getParentActivity() == null) {
            return;
        }
        try {
            android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            intent.setData(android.net.Uri.parse("package:" + getParentActivity().getPackageName()));
            getParentActivity().startActivity(intent);
        } catch (Throwable e) {
            openAppDetails();
        }
    }

    private void openSection(int index) {
        if (index == 8) {
            presentFragment(new EdgeFaqActivity());
        } else {
            presentFragment(new EdgeSettingsActivity(index));
        }
    }

    private static UItem cycle(int id, String title, String value) {
        return UItem.asButton(id, title, value);
    }

    private String tabletLabel() {
        switch (EdgeConfig.tabletMode()) {
            case 1:
                return t("On", "Включён");
            case 2:
                return t("Off", "Выключен");
            default:
                return t("Auto", "Автоматически");
        }
    }

    private void fillSecret(ArrayList<UItem> items) {
        items.add(UItem.asHeader(t("Secret chats", "Секретные чаты")));
        items.add(check(ID_SECRET, t("No limits", "Без ограничений"),
                t("Screenshots, forwarding and saving are allowed; screenshot notices are not sent", "Скриншоты, пересылка и сохранение разрешены, уведомления о скриншотах не отправляются"), EdgeConfig.secretFree()));
        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader(t("Timed media", "Медиа с таймером")));
        items.add(check(ID_TTL, t("Keep timed photos and videos", "Не удалять одноразовые фото и видео"),
                t("They stay on your device. A \"Mark as read\" button appears in the viewer", "Остаются у вас. В просмотрщике появляется кнопка «Прочитано»"), EdgeConfig.keepTtl()));
        items.add(UItem.asShadow(t("Nothing is marked as read until you press the button, so the sender does not see that you opened it.", "Пока вы не нажмёте кнопку, отправитель не узнает, что вы открыли медиа.")));
    }

    private void fillLook(ArrayList<UItem> items) {
        if (listPreview == null) {
            listPreview = new EdgePreviewView(getContext(), EdgePreviewView.MODE_LIST);
        }
        listPreview.invalidate();
        items.add(UItem.asHeader(t("Chat list preview", "Превью списка чатов")));
        items.add(UItem.asCustom(listPreview, 80));
        items.add(UItem.asShadow(t("This is how your chat list looks with the current settings.", "Так выглядит ваш список чатов с текущими настройками.")));
        items.add(UItem.asHeader(t("Privacy", "Приватность")));
        items.add(check(ID_PIN_SCRAMBLE, t("Shuffle PIN keypad", "Перемешивать цифры PIN"),
                t("Digits change places every time the passcode screen opens", "Цифры меняются местами при каждом открытии экрана кода"),
                org.telegram.messenger.EdgeConfig.pinScramble()));
        items.add(check(ID_HIDE_PHONE, t("Hide my phone number", "Скрывать мой номер телефона"),
                t("Masks the number in settings and profile", "Скрывает номер в настройках и профиле"), EdgeConfig.hidePhone()));
        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader(t("Interface", "Интерфейс")));
        final ArrayList<UItem> hide = new ArrayList<>();
        hide.add(check(ID_HIDE_STORIES, t("Hide stories", "Скрывать истории"),
                t("Removes the stories row from the chat list", "Убирает ленту историй из списка чатов"), EdgeConfig.hideStories()));
        hide.add(check(ID_HIDE_PREMIUM, t("Hide Premium offers", "Скрывать предложения Premium"),
                t("Removes Premium buttons and promos", "Убирает кнопки и рекламу Premium"), EdgeConfig.hidePremium()));
        addGroup(items, 2, "look_hide", t("Hide", "Скрывать"), hide);

        final ArrayList<UItem> look = new ArrayList<>();
        look.add(check(ID_IOS_PANEL, t("iOS-style input panel", "Панель ввода в стиле iOS"),
                t("Rounded input field with the emoji button inside. Takes effect when you reopen a chat",
                        "Скруглённое поле ввода, смайлик внутри поля. Применяется при следующем открытии чата"), EdgeConfig.iosPanel()));
        look.add(check(ID_SNOW, t("Snowflakes", "Снежинки"),
                t("Snow falls over the chat list and chats", "Снег падает в списке чатов и в переписках"), EdgeConfig.snowflakes()));
        look.add(check(ID_DELETED_COUNTER, t("Deleted counter in the chat list", "Счётчик удалёнок в списке чатов"),
                t("Grey number next to the time: deleted messages in this chat that you have not read yet. Disappears once you open the chat", "Серая цифра рядом со временем: удалёнки в этом чате, которые вы ещё не читали. Пропадает, когда откроете чат"), EdgeConfig.deletedCounter()));
        addGroup(items, 3, "look_ui", t("Chat list and input", "Список чатов и ввод"), look);

        items.add(UItem.asButton(ID_SWITCH_STYLE, t("Switch style", "Стиль тумблеров"),
                EdgeConfig.switchStyle() ? t("MagicOS", "MagicOS") : t("Telegram", "как в Telegram")));
        items.add(UItem.asButton(ID_APPEARANCE, t("Telegram themes and corners", "Темы и скругления Telegram")));
        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader(t("Media", "Медиа")));
        items.add(check(ID_HD, t("Larger photos", "Фото в большем размере"),
                t("Photos are sent in up to 2560 px. Takes effect after restart", "Фото отправляются до 2560 px. Вступит в силу после перезапуска"), EdgeConfig.hdPhotos()));
        items.add(UItem.asShadow(null));
    }

    private void fillNotify(ArrayList<UItem> items) {
        final android.content.Context ctx = getContext();
        final boolean notifGranted = ctx != null && androidx.core.content.ContextCompat.checkSelfPermission(ctx,
                android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED;
        boolean batteryOk = true;
        try {
            android.os.PowerManager pm = (android.os.PowerManager) ctx.getSystemService(android.content.Context.POWER_SERVICE);
            batteryOk = pm != null && pm.isIgnoringBatteryOptimizations(ctx.getPackageName());
        } catch (Throwable ignore) {
        }

        items.add(UItem.asHeader(t("State", "Состояние")));
        items.add(UItem.asButton(ID_NOTIF_PERM, t("Notifications", "Уведомления"),
                notifGranted ? t("Granted", "Разрешено") : t("Denied — tap to fix", "Запрещено — нажмите, чтобы исправить")));
        items.add(UItem.asButton(ID_BATTERY, t("Background work", "Работа в фоне"),
                batteryOk ? t("Allowed", "Разрешена") : t("Restricted — tap to allow", "Ограничена — нажмите, чтобы разрешить")));
        items.add(UItem.asHeader(t("Your phone", "Ваш телефон") + ": " + android.os.Build.MANUFACTURER));
        items.add(UItem.asShadow(brandHint()));
        items.add(check(ID_WAKE_LOCK, t("Active connection (wake lock)", "Активное соединение (wake lock)"),
                t("Keeps the CPU awake so notifications arrive even in Doze. Uses noticeably more battery.",
                        "Не даёт процессору засыпать, чтобы уведомления шли и в Doze. Заметно расходует батарею."),
                org.telegram.messenger.EdgeConfig.wakeLock()));
        items.add(check(ID_KEEP_ALIVE, t("Stay connected in background", "Держать соединение в фоне"),
                t("A quiet permanent notification; messages arrive even after the app is swiped away. Uses more battery.",
                        "Тихое постоянное уведомление; сообщения приходят даже после закрытия приложения. Расходует батарею."), EdgeConfig.keepAlive()));
        items.add(UItem.asButton(ID_APP_SETTINGS, t("Open app settings", "Открыть настройки приложения")));
        items.add(UItem.asShadow(t("If notifications do not arrive while the app is closed, the phone is killing it. Open the app settings and allow: Autostart (Автозапуск), Run in background (Работа в фоне), and remove battery restrictions.",
                "Если уведомления не приходят при закрытом приложении, телефон его убивает. Откройте настройки приложения и разрешите: «Автозапуск», «Работа в фоне», и снимите ограничения батареи.")));

        items.add(UItem.asHeader(t("Channels", "Каналы")));
        items.add(UItem.asButton(ID_NOTIF_CHANNELS, t("Notification channels", "Каналы уведомлений")));
        items.add(UItem.asShadow(t("Turn on the channels you need: messages, groups, channels, calls.",
                "Включите нужные каналы: сообщения, группы, каналы, звонки.")));
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (resultCode != android.app.Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        final android.net.Uri uri = data.getData();
        if (requestCode == REQ_BACKUP_EXPORT) {
            try {
                final String json = EdgeConfig.exportSettings();
                if (json == null) {
                    return;
                }
                java.io.OutputStream os = getContext().getContentResolver().openOutputStream(uri);
                if (os == null) {
                    return;
                }
                os.write(json.getBytes("UTF-8"));
                os.close();
                android.widget.Toast.makeText(getContext(), t("Settings exported", "Настройки экспортированы"), android.widget.Toast.LENGTH_SHORT).show();
            } catch (Throwable e) {
                org.telegram.messenger.FileLog.e(e);
                android.widget.Toast.makeText(getContext(), t("Could not export", "Не удалось экспортировать"), android.widget.Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQ_DIARY) {
            exportDiary(uri);
        } else if (requestCode == REQ_BACKUP_IMPORT) {
            try {
                java.io.InputStream is = getContext().getContentResolver().openInputStream(uri);
                if (is == null) {
                    return;
                }
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = is.read(buffer)) > 0) {
                    bos.write(buffer, 0, read);
                }
                is.close();
                final int applied = EdgeConfig.importSettings(new String(bos.toByteArray(), "UTF-8"));
                if (applied >= 0) {
                    refreshViews();
                    android.widget.Toast.makeText(getContext(), t("Imported", "Импортировано") + ": " + applied, android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    android.widget.Toast.makeText(getContext(), t("Wrong file", "Неверный файл"), android.widget.Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable e) {
                org.telegram.messenger.FileLog.e(e);
            }
        }
    }

    private static String chatsSelectedLabel(int n) {
        if (n <= 0) {
            return t("Not selected", "Не выбрано");
        }
        if ("ru".equals(EdgeConfig.tr("en", "ru"))) {
            final int m100 = n % 100;
            final int m10 = n % 10;
            if (m100 >= 11 && m100 <= 14) {
                return n + " чатов";
            }
            if (m10 == 1) {
                return n + " чат";
            }
            if (m10 >= 2 && m10 <= 4) {
                return n + " чата";
            }
            return n + " чатов";
        }
        return n + (n == 1 ? " chat" : " chats");
    }

    private void fillGhostChats(ArrayList<UItem> items) {
        items.add(UItem.asHeader(t("Chats", "Чаты")));
        items.add(UItem.asButton(ID_GHOST_CHATS_SEARCH, t("Search chats", "Поиск по чатам"),
                ghostQuery.isEmpty() ? t("All chats", "Все чаты") : ghostQuery));
        items.add(UItem.asShadow(t("Turn the switch on and in this chat you are not seen as having read its messages or as typing. Works even after you reply.",
                "Включите переключатель — в этом чате вас не видят прочитавшим сообщения и не видят, что вы печатаете. Работает даже после ответа.")));
        final ArrayList<org.telegram.tgnet.TLRPC.Dialog> dialogs =
                org.telegram.messenger.MessagesController.getInstance(currentAccount).getAllDialogs();
        int shown = 0;
        for (int i = 0; i < dialogs.size() && shown < 100; i++) {
            final org.telegram.tgnet.TLRPC.Dialog dialog = dialogs.get(i);
            if (dialog == null || dialog.id == 0
                    || org.telegram.messenger.DialogObject.isEncryptedDialog(dialog.id)
                    || dialog.id > 1_000_000_000_000L) {
                continue;
            }
            final String name = chatNameForLock(dialog.id);
            if (!ghostQuery.isEmpty() && !name.toLowerCase().contains(ghostQuery.toLowerCase())) {
                continue;
            }
            final UItem row = check(ID_GHOST_CHATS_BASE + shown, name, null,
                    org.telegram.messenger.EdgeConfig.isGhostChat(currentAccount, dialog.id));
            row.dialogId = dialog.id;
            items.add(row);
            shown++;
        }
        if (shown == 0) {
            items.add(UItem.asShadow(t("No chats yet.", "Чатов пока нет.")));
        }
        items.add(UItem.asShadow(null));
    }

    private void fillLockedChats(ArrayList<UItem> items) {
        items.add(UItem.asHeader(t("Chats", "Чаты")));
        items.add(UItem.asButton(ID_LOCK_SEARCH, t("Search chats", "Поиск по чатам"),
                lockQuery.isEmpty() ? t("All chats", "Все чаты") : lockQuery));
        items.add(UItem.asShadow(t("Turn the switch on and the chat will ask for a fingerprint when opened. The lock resets when the app is locked.",
                "Включите переключатель — чат будет спрашивать отпечаток при открытии. Блокировка сбрасывается при блокировке приложения.")));
        final ArrayList<org.telegram.tgnet.TLRPC.Dialog> dialogs =
                org.telegram.messenger.MessagesController.getInstance(currentAccount).getAllDialogs();
        int shown = 0;
        for (int i = 0; i < dialogs.size() && shown < 100; i++) {
            final org.telegram.tgnet.TLRPC.Dialog dialog = dialogs.get(i);
            if (dialog == null || dialog.id == 0
                    || org.telegram.messenger.DialogObject.isEncryptedDialog(dialog.id)
                    || dialog.id > 1_000_000_000_000L) {
                continue;
            }
            final String name = chatNameForLock(dialog.id);
            if (!lockQuery.isEmpty() && !name.toLowerCase().contains(lockQuery.toLowerCase())) {
                continue;
            }
            items.add(check(ID_LOCK_BASE + i, name, null,
                    org.telegram.messenger.EdgeConfig.isChatLocked(currentAccount, dialog.id)));
            shown++;
        }
        if (shown == 0) {
            items.add(UItem.asShadow(t("No chats yet.", "Чатов пока нет.")));
        }
        items.add(UItem.asShadow(null));
    }

    private void fillNoSave(ArrayList<UItem> items) {
        items.add(UItem.asHeader(t("Chats", "Чаты")));
        items.add(UItem.asButton(ID_NO_SAVE_SEARCH, t("Search chats", "Поиск по чатам"),
                noSaveQuery.isEmpty() ? t("All chats", "Все чаты") : noSaveQuery));
        items.add(UItem.asShadow(t("Turn the switch on and deleted messages are not kept in this chat: no mark, no counter, no diary entry.",
                "Включите переключатель — удалёнки в этом чате не сохраняются: ни метки, ни счётчика, ни записи в дневнике.")));
        final ArrayList<org.telegram.tgnet.TLRPC.Dialog> dialogs =
                org.telegram.messenger.MessagesController.getInstance(currentAccount).getAllDialogs();
        int shown = 0;
        for (int i = 0; i < dialogs.size() && shown < 200; i++) {
            final org.telegram.tgnet.TLRPC.Dialog dialog = dialogs.get(i);
            if (dialog == null || dialog.id == 0
                    || org.telegram.messenger.DialogObject.isEncryptedDialog(dialog.id)
                    || dialog.id > 1_000_000_000_000L) {
                continue;
            }
            final String name = chatNameForLock(dialog.id);
            if (!noSaveQuery.isEmpty() && !name.toLowerCase().contains(noSaveQuery.toLowerCase())) {
                continue;
            }
            final UItem noSaveRow = check(ID_NO_SAVE_BASE + i, name, null,
                    org.telegram.messenger.EdgeConfig.isNoSaveDialog(currentAccount, dialog.id));
            noSaveRow.dialogId = dialog.id;
            items.add(noSaveRow);
            shown++;
        }
        if (shown == 0) {
            items.add(UItem.asShadow(t("No chats yet.", "Чатов пока нет.")));
        }
        items.add(UItem.asShadow(null));
    }

    private String chatNameForLock(long dialogId) {
        try {
            final org.telegram.messenger.MessagesController controller = org.telegram.messenger.MessagesController.getInstance(currentAccount);
            if (dialogId > 0) {
                final org.telegram.tgnet.TLRPC.User user = controller.getUser(dialogId);
                if (user != null) {
                    final String name = org.telegram.messenger.ContactsController.formatName(user.first_name, user.last_name);
                    if (name != null && !name.isEmpty()) {
                        return name;
                    }
                }
            } else {
                final org.telegram.tgnet.TLRPC.Chat chat = controller.getChat(-dialogId);
                if (chat != null && chat.title != null && !chat.title.isEmpty()) {
                    return chat.title;
                }
            }
        } catch (Throwable ignore) {
        }
        return String.valueOf(dialogId);
    }

    private void fillHidden(ArrayList<UItem> items) {
        items.add(UItem.asHeader(t("Accounts", "Аккаунты")));
        boolean any = false;
        for (int a = 0; a < org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT; a++) {
            final org.telegram.messenger.UserConfig config = org.telegram.messenger.UserConfig.getInstance(a);
            if (!config.isClientActivated()) {
                continue;
            }
            any = true;
            final org.telegram.tgnet.TLRPC.User user = config.getCurrentUser();
            final String name = user != null
                    ? org.telegram.messenger.ContactsController.formatName(user.first_name, user.last_name)
                    : t("Account", "Аккаунт") + " " + (a + 1);
            items.add(check(ID_HIDDEN_BASE + a, name,
                    t("Hidden from the switcher, no notifications", "Скрыт из переключателя, без уведомлений"),
                    org.telegram.messenger.EdgeConfig.isAccountHidden(a)));
        }
        if (!any) {
            items.add(UItem.asShadow(t("Add a second account first, then hide it here.", "Сначала добавьте второй аккаунт, потом скройте его здесь.")));
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(t("Hidden passcode", "Код скрытого режима")));
        items.add(UItem.asButton(ID_DURESS, t("Hidden mode code", "Код скрытого режима"),
                org.telegram.messenger.EdgeConfig.hasDuressCode() ? t("Set", "Задан") : t("Not set", "Не задан")));
        items.add(UItem.asButton(ID_DECOY, t("Decoy account", "Подставной аккаунт"), decoyAccountName()));
        items.add(UItem.asShadow(t("With this code the app opens only the decoy account. The regular passcode keeps hidden accounts invisible and silent.",
                "С этим кодом приложение откроет только подставной аккаунт. Обычный код оставляет скрытые аккаунты невидимыми и беззвучными.")));
    }

    private String decoyAccountName() {
        final int decoy = org.telegram.messenger.EdgeConfig.getDecoyAccount();
        if (decoy < 0) {
            return t("Not selected", "Не выбран");
        }
        final org.telegram.messenger.UserConfig config = org.telegram.messenger.UserConfig.getInstance(decoy);
        final org.telegram.tgnet.TLRPC.User user = config.getCurrentUser();
        if (user == null) {
            return t("Not selected", "Не выбран");
        }
        return org.telegram.messenger.ContactsController.formatName(user.first_name, user.last_name);
    }

    private void showDuressCodeDialog() {
        final android.content.Context ctx = getParentActivity() != null ? getParentActivity() : getContext();
        if (ctx == null) {
            return;
        }
        final int textColor = org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack);
        final int hintColor = org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextHint);

        final android.widget.LinearLayout box = new android.widget.LinearLayout(ctx);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(4), AndroidUtilities.dp(22), 0);

        final android.widget.TextView info = new android.widget.TextView(ctx);
        info.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 14);
        info.setTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextGray2));
        info.setText(t("The main code turns on the app lock itself, no need to set it in Telegram. Both codes must be different.",
                "Основной код сам включит блокировку приложения, в настройки Telegram идти не нужно. Коды должны отличаться."));
        box.addView(info);

        final android.widget.EditText mainInput = new android.widget.EditText(ctx);
        mainInput.setSingleLine(true);
        mainInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        mainInput.setHint(t("Main code (unlocks everything)", "Основной код (открывает всё)"));
        mainInput.setTextColor(textColor);
        mainInput.setHintTextColor(hintColor);
        box.addView(mainInput);

        final android.widget.EditText hiddenInput = new android.widget.EditText(ctx);
        hiddenInput.setSingleLine(true);
        hiddenInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        hiddenInput.setHint(t("Hidden mode code (opens the decoy)", "Код скрытого режима (открывает подставной)"));
        hiddenInput.setTextColor(textColor);
        hiddenInput.setHintTextColor(hintColor);
        box.addView(hiddenInput);

        final org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(ctx);
        builder.setTitle(t("Codes", "Коды"));
        builder.setView(box);
        builder.setPositiveButton(t("Save", "Сохранить"), (d, w) -> {
            final String main = mainInput.getText().toString().trim();
            final String hidden = hiddenInput.getText().toString().trim();
            if (!main.isEmpty() && org.telegram.messenger.SharedConfig.passcodeHash.isEmpty()) {
                org.telegram.messenger.SharedConfig.enablePasscode(main);
            }
            if (!hidden.isEmpty()) {
                org.telegram.messenger.EdgeConfig.setDuressCode(hidden);
            }
            refreshViews();
        });
        builder.setNeutralButton(t("Remove", "Удалить"), (d, w) -> {
            org.telegram.messenger.EdgeConfig.setDuressCode("");
            refreshViews();
        });
        builder.setNegativeButton(t("Cancel", "Отмена"), null);
        builder.show();
    }

    private void showNoSaveSearchDialog() {
        final android.content.Context ctx = getParentActivity() != null ? getParentActivity() : getContext();
        if (ctx == null) {
            return;
        }
        final android.widget.LinearLayout box = new android.widget.LinearLayout(ctx);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(4), AndroidUtilities.dp(22), 0);
        final android.widget.EditText input = new android.widget.EditText(ctx);
        input.setSingleLine(true);
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 16);
        input.setHint(t("Chat name", "Название чата"));
        input.setText(noSaveQuery);
        input.setTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
        input.setHintTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextHint));
        box.addView(input);
        final org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(ctx);
        builder.setTitle(t("Search chats", "Поиск по чатам"));
        builder.setView(box);
        builder.setPositiveButton(t("Apply", "Применить"), (d, w) -> {
            noSaveQuery = input.getText().toString().trim();
            refreshViews();
        });
        builder.setNeutralButton(t("Reset", "Сбросить"), (d, w) -> {
            noSaveQuery = "";
            refreshViews();
        });
        builder.setNegativeButton(t("Cancel", "Отмена"), null);
        builder.show();
    }

    private void showGhostSearchDialog() {
        final android.content.Context ctx = getParentActivity() != null ? getParentActivity() : getContext();
        if (ctx == null) {
            return;
        }
        final android.widget.LinearLayout box = new android.widget.LinearLayout(ctx);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(4), AndroidUtilities.dp(22), 0);
        final android.widget.EditText input = new android.widget.EditText(ctx);
        input.setSingleLine(true);
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 16);
        input.setHint(t("Chat name", "Название чата"));
        input.setText(ghostQuery);
        input.setTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
        input.setHintTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextHint));
        box.addView(input);
        final org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(ctx);
        builder.setTitle(t("Search chats", "Поиск по чатам"));
        builder.setView(box);
        builder.setPositiveButton(t("Apply", "Применить"), (d, w) -> {
            ghostQuery = input.getText().toString().trim();
            refreshViews();
        });
        builder.setNeutralButton(t("Reset", "Сбросить"), (d, w) -> {
            ghostQuery = "";
            refreshViews();
        });
        builder.setNegativeButton(t("Cancel", "Отмена"), null);
        builder.show();
    }

    private void showLockSearchDialog() {
        final android.content.Context ctx = getParentActivity() != null ? getParentActivity() : getContext();
        if (ctx == null) {
            return;
        }
        final android.widget.LinearLayout box = new android.widget.LinearLayout(ctx);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(4), AndroidUtilities.dp(22), 0);
        final android.widget.EditText input = new android.widget.EditText(ctx);
        input.setSingleLine(true);
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 16);
        input.setHint(t("Chat name", "Название чата"));
        input.setText(lockQuery);
        input.setTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack));
        input.setHintTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextHint));
        box.addView(input);
        final org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(ctx);
        builder.setTitle(t("Search chats", "Поиск по чатам"));
        builder.setView(box);
        builder.setPositiveButton(t("Apply", "Применить"), (d, w) -> {
            lockQuery = input.getText().toString().trim();
            refreshViews();
        });
        builder.setNeutralButton(t("Reset", "Сбросить"), (d, w) -> {
            lockQuery = "";
            refreshViews();
        });
        builder.setNegativeButton(t("Cancel", "Отмена"), null);
        builder.show();
    }

    private void showUpdateUrlDialog() {
        final android.content.Context ctx = getParentActivity() != null ? getParentActivity() : getContext();
        if (ctx == null) {
            return;
        }
        final int textColor = org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextBlack);
        final android.widget.EditText input = new android.widget.EditText(ctx);
        input.setSingleLine(true);
        input.setHint("https://…/latest.json");
        input.setTextColor(textColor);
        input.setHintTextColor(org.telegram.ui.ActionBar.Theme.getColor(org.telegram.ui.ActionBar.Theme.key_dialogTextHint));
        input.setText(EdgeConfig.getString("updateUrl", ""));
        input.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(8), AndroidUtilities.dp(22), 0);
        final org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(ctx);
        builder.setTitle(t("Update server", "Сервер обновлений"));
        builder.setView(input);
        builder.setPositiveButton(t("Save", "Сохранить"), (d, w) -> {
            EdgeConfig.setString("updateUrl", input.getText().toString().trim());
            refreshViews();
        });
        builder.setNeutralButton(t("GitHub", "GitHub"), (d, w) -> {
            EdgeConfig.setString("updateUrl", "");
            refreshViews();
        });
        builder.setNegativeButton(t("Cancel", "Отмена"), null);
        builder.show();
    }

    private void showDecoyDialog() {
        final android.content.Context ctx = getParentActivity() != null ? getParentActivity() : getContext();
        if (ctx == null) {
            return;
        }
        final java.util.ArrayList<Integer> accounts = new java.util.ArrayList<>();
        final java.util.ArrayList<CharSequence> names = new java.util.ArrayList<>();
        for (int a = 0; a < org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT; a++) {
            final org.telegram.messenger.UserConfig config = org.telegram.messenger.UserConfig.getInstance(a);
            if (!config.isClientActivated()) {
                continue;
            }
            final org.telegram.tgnet.TLRPC.User user = config.getCurrentUser();
            accounts.add(a);
            names.add(user != null
                    ? org.telegram.messenger.ContactsController.formatName(user.first_name, user.last_name)
                    : t("Account", "Аккаунт") + " " + (a + 1));
        }
        if (accounts.isEmpty()) {
            return;
        }
        final org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(ctx);
        builder.setTitle(t("Decoy account", "Подставной аккаунт"));
        builder.setItems(names.toArray(new CharSequence[0]), (d, which) -> {
            org.telegram.messenger.EdgeConfig.setDecoyAccount(accounts.get(which));
            refreshViews();
        });
        builder.setNegativeButton(t("Cancel", "Отмена"), null);
        builder.show();
    }

    private String brandHint() {
        final String brand = (android.os.Build.MANUFACTURER + " " + android.os.Build.BRAND).toLowerCase();
        if (brand.contains("samsung")) {
            return t("Samsung: Settings - Apps - EdgeGram - Battery - Unrestricted. Also Settings - Battery - Background usage limits - remove EdgeGram from Sleeping apps.",
                    "Samsung: Настройки - Приложения - EdgeGram - Батарея - «Без ограничений». Ещё Настройки - Батарея - Ограничения фоновой работы - уберите EdgeGram из «Спящих приложений».");
        }
        if (brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco")) {
            return t("Xiaomi/Redmi/POCO: Security - Permissions - Autostart - enable EdgeGram. Then Settings - Battery - Battery saver - No restrictions.",
                    "Xiaomi/Redmi/POCO: Безопасность - Разрешения - Автозапуск - включите EdgeGram. Затем Настройки - Батарея - Экономия - «Без ограничений».");
        }
        if (brand.contains("huawei") || brand.contains("honor")) {
            return t("Honor/Huawei: Settings - Battery - App launch - EdgeGram - Manage automatically OFF, then enable Auto-launch, Secondary launch and Run in background.",
                    "Honor/Huawei: Настройки - Батарея - Запуск приложений - EdgeGram - «Управлять автоматически» выключить, включить «Автозапуск», «Косвенный запуск» и «Работа в фоне».");
        }
        if (brand.contains("meizu")) {
            return t("Meizu: Settings - Power - Background app management - EdgeGram - Allow. Also enable Autostart in Security - Permissions.",
                    "Meizu: Настройки - Питание - Управление фоновыми приложениями - EdgeGram - «Разрешить». Ещё включите автозапуск в Безопасность - Разрешения.");
        }
        if (brand.contains("oppo") || brand.contains("realme") || brand.contains("oneplus")) {
            return t("OPPO/realme/OnePlus: Settings - Battery - Battery optimization - EdgeGram - Don't optimize. Also allow Auto-launch in app management.",
                    "OPPO/realme/OnePlus: Настройки - Батарея - Оптимизация батареи - EdgeGram - «Не оптимизировать». Также разрешите автозапуск в управлении приложениями.");
        }
        if (brand.contains("vivo") || brand.contains("iqoo")) {
            return t("vivo/iQOO: Settings - Battery - Power saving - EdgeGram - No restriction. Also enable Auto-start in app permissions.",
                    "vivo/iQOO: Настройки - Батарея - Энергосбережение - EdgeGram - «Не ограничивать». Также включите автозапуск в разрешениях приложения.");
        }
        return t("Allow autostart, background work and remove battery restrictions for EdgeGram in the system settings.",
                "Разрешите автозапуск, работу в фоне и снимите ограничения батареи для EdgeGram в настройках системы.");
    }

    private void fillTools(ArrayList<UItem> items) {
        items.add(UItem.asHeader(t("Tools", "Инструменты")));
        items.add(UItem.asButton(ID_STT, t("Voice transcription", "Расшифровка голосовых"), EdgeConfig.getSttKey().isEmpty() ? t("Not set up", "Не настроена") : t("On", "Включена")));
        items.add(check(ID_STT_BUTTON, t("Transcription button on voice", "Кнопка расшифровки у голосовых"),
                t("Shows the \u00AB\u2192A\u00BB button on voice messages for non-Premium accounts", "Показывать «→A» на голосовых без Premium"),
                EdgeConfig.isSttButtonEnabled()));
        items.add(UItem.asButton(ID_API_KEYS, t("API keys", "API-ключи"), EdgeConfig.hasCustomApiKeys() ? t("Custom", "Свои") : t("Built-in", "Встроенные")));
        items.add(UItem.asButton(ID_OPEN_BASE + PAGE_NOTIFY, t("Notifications", "Уведомления"), t("Check", "Проверить")));
        items.add(UItem.asButton(ID_CHECK_UPDATES, t("Check for updates", "Проверить обновления"),
                t("Version", "Версия") + " " + EdgeUpdater.currentVersionCode(getParentActivity())));
        items.add(UItem.asButton(ID_WHATS_NEW, t("What's new", "Что нового")));
        items.add(UItem.asButton(ID_REPORT_BUG, t("Report a bug", "Сообщить о баге"),
                t("Opens a GitHub form", "Открывает форму на GitHub")));
        items.add(UItem.asButton(ID_UPDATE_URL, t("Update server", "Сервер обновлений"),
                EdgeConfig.getString("updateUrl", "").isEmpty() ? t("GitHub", "GitHub") : t("Custom", "Свой")));
        items.add(UItem.asShadow(t("Updates are installed over the app, data stays. A custom URL must return the update JSON.",
                "Обновление ставится поверх приложения, данные сохраняются. Свой URL должен отдавать JSON обновления.")));
        items.add(UItem.asButton(ID_BACKUP_EXPORT, t("Export settings", "Экспорт настроек"), t("Save to a file", "Сохранить в файл")));
        items.add(UItem.asButton(ID_BACKUP_IMPORT, t("Import settings", "Импорт настроек"), t("Restore from a file", "Восстановить из файла")));
        items.add(UItem.asShadow(t("Everything from this screen, including colours and marks. API keys and the speech key are never exported.",
                "Всё с этого экрана, включая цвета и метки. API-ключи и ключ расшифровки не экспортируются.")));
        items.add(UItem.asShadow(t("Up to 10 accounts can be added in the same app.", "В приложение можно добавить до 10 аккаунтов.")));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id >= ID_GROUP_BASE) {
            // fold or unfold a group of settings
            final String key = groupKeys.get(item.id - ID_GROUP_BASE);
            if (key != null) {
                org.telegram.messenger.EdgeConfig.set("edge_group_" + key, !isGroupExpanded(key));
                rebuildList();
            }
            return;
        }
        if (item.id >= ID_SEARCH_RESULT_BASE) {
            ensureSearchIndex();
            final int index = item.id - ID_SEARCH_RESULT_BASE;
            if (searchIndex != null && index >= 0 && index < searchIndex.size()) {
                settingsQuery = "";
                if (settingsSearch != null) {
                    settingsSearch.setText("");
                }
                openSection(searchIndex.get(index).page);
            }
            return;
        }
        if (item.id >= ID_GHOST_CHATS_BASE && item.id < ID_GHOST_CHATS_BASE + 100) {
            long dialogId = item.dialogId;
            if (dialogId == 0) {
                final ArrayList<org.telegram.tgnet.TLRPC.Dialog> gcDialogs =
                        org.telegram.messenger.MessagesController.getInstance(currentAccount).getAllDialogs();
                final int index = item.id - ID_GHOST_CHATS_BASE;
                if (index >= 0 && index < gcDialogs.size()) {
                    dialogId = gcDialogs.get(index).id;
                }
            }
            if (dialogId != 0) {
                org.telegram.messenger.EdgeConfig.setGhostChat(currentAccount, dialogId,
                        !org.telegram.messenger.EdgeConfig.isGhostChat(currentAccount, dialogId));
                refreshViews();
            }
            return;
        }
        if (item.id >= ID_NO_SAVE_BASE && item.id < ID_SEARCH_RESULT_BASE) {
            long dialogId = item.dialogId;
            if (dialogId == 0) {
                final ArrayList<org.telegram.tgnet.TLRPC.Dialog> nsDialogs =
                        org.telegram.messenger.MessagesController.getInstance(currentAccount).getAllDialogs();
                final int index = item.id - ID_NO_SAVE_BASE;
                if (index >= 0 && index < nsDialogs.size()) {
                    dialogId = nsDialogs.get(index).id;
                }
            }
            if (dialogId != 0) {
                org.telegram.messenger.EdgeConfig.setNoSaveDialog(currentAccount, dialogId,
                        !org.telegram.messenger.EdgeConfig.isNoSaveDialog(currentAccount, dialogId));
                refreshViews();
            }
            return;
        }
        if (item.id >= ID_LOCK_BASE && item.id < ID_LOCK_BASE + 500) {
            final ArrayList<org.telegram.tgnet.TLRPC.Dialog> dialogs =
                    org.telegram.messenger.MessagesController.getInstance(currentAccount).getAllDialogs();
            final int index = item.id - ID_LOCK_BASE;
            if (index >= 0 && index < dialogs.size()) {
                final long dialogId = dialogs.get(index).id;
                org.telegram.messenger.EdgeConfig.setChatLocked(currentAccount, dialogId,
                        !org.telegram.messenger.EdgeConfig.isChatLocked(currentAccount, dialogId));
                refreshViews();
            }
            return;
        }
        if (item.id >= ID_HIDDEN_BASE && item.id < ID_HIDDEN_BASE + org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT) {
            final int account = item.id - ID_HIDDEN_BASE;
            org.telegram.messenger.EdgeConfig.setAccountHidden(account, !org.telegram.messenger.EdgeConfig.isAccountHidden(account));
            refreshViews();
            return;
        }
        if (item.id == ID_KEPT_DIALOGS) {
            presentFragment(new EdgeKeptChatsActivity());
            return;
        }
        if (item.id == ID_KEEP_DIALOGS) {
            org.telegram.messenger.EdgeConfig.toggle(org.telegram.messenger.EdgeConfig.KEEP_DIALOGS, false);
            refreshViews();
            return;
        }
        if (item.id == ID_PIN_SCRAMBLE) {
            org.telegram.messenger.EdgeConfig.toggle(org.telegram.messenger.EdgeConfig.PIN_SCRAMBLE, false);
            refreshViews();
            return;
        }
        if (item.id == ID_DURESS) {
            showDuressCodeDialog();
            return;
        }
        if (item.id == ID_DECOY) {
            showDecoyDialog();
            return;
        }
        if (item.id >= ID_OPEN_BASE && item.id < ID_OPEN_BASE + 20) {
            openSection(item.id - ID_OPEN_BASE);
            return;
        }
        if (item.id == ID_STATS) {
            presentFragment(new EdgeSettingsActivity(PAGE_STORAGE));
            return;
        }
        if (item.id == ID_RETENTION_FOREVER) {
            applyRetention(0);
            return;
        }
        if (item.id == ID_RETENTION_30) {
            applyRetention(30);
            return;
        }
        if (item.id == ID_RETENTION_90) {
            applyRetention(90);
            return;
        }
        if (item.id == ID_RETENTION_365) {
            applyRetention(365);
            return;
        }
        switch (item.id) {
            case ID_KEEP_DELETED:
                EdgeConfig.toggle(EdgeConfig.KEEP_DELETED, true);
                break;
            case ID_KEEP_EDITS:
                EdgeConfig.toggle(EdgeConfig.KEEP_EDITS, true);
                break;
            case ID_MEDIA_PRELOAD:
                EdgeConfig.toggle(EdgeConfig.DELETED_MEDIA_PRELOAD, true);
                break;
            case ID_MEDIA_REDOWNLOAD:
                EdgeConfig.toggle(EdgeConfig.DELETED_MEDIA_REDOWNLOAD, true);
                break;
            case ID_MEDIA_KIND:
                showDeletedMediaKindDialog();
                return;
            case ID_MEDIA_NETWORK:
                showDeletedMediaNetworkDialog();
                return;
            case ID_MEDIA_LIMIT:
                showDeletedMediaLimitDialog();
                return;
            case ID_GHOST_READ:
                EdgeConfig.toggle(EdgeConfig.GHOST_READ, false);
                break;
            case ID_GHOST_TYPING:
                EdgeConfig.toggle(EdgeConfig.GHOST_TYPING, false);
                break;
            case ID_GHOST_OFFLINE: {
                final boolean on = EdgeConfig.toggle(EdgeConfig.GHOST_OFFLINE, false);
                // remembers the last moment the server could see us online, to show it in our own profile
                EdgeConfig.setGhostOfflineSince(on ? (int) (System.currentTimeMillis() / 1000) : 0);
                break;
            }
            case ID_GHOST_STORIES:
                EdgeConfig.toggle(EdgeConfig.GHOST_STORIES, false);
                break;
            case ID_GHOST_ON_ACTION:
                EdgeConfig.toggle(EdgeConfig.GHOST_ON_ACTION, true);
                break;
            case ID_SEND_SILENT:
                EdgeConfig.toggle(EdgeConfig.SEND_SILENT, false);
                break;
            case ID_LAST_SEEN:
                EdgeConfig.toggle(EdgeConfig.SAVE_LAST_SEEN, true);
                break;
            case ID_DIM:
                EdgeConfig.toggle(EdgeConfig.DIM_DELETED, true);
                break;
            case ID_SHOW_USER_ID:
                EdgeConfig.toggle(EdgeConfig.SHOW_USER_ID, true);
                break;
            case ID_LOCAL_PREMIUM:
                EdgeConfig.toggle(EdgeConfig.LOCAL_PREMIUM, false);
                break;
            case ID_SWITCH_STYLE: {
                final org.telegram.ui.ActionBar.AlertDialog.Builder styleBuilder =
                        new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
                styleBuilder.setTitle(t("Switch style", "Стиль тумблеров"));
                styleBuilder.setItems(new CharSequence[]{
                        t("MagicOS (recommended)", "MagicOS (рекомендую)"),
                        t("Like in Telegram", "Как в Telegram")}, (dialog, which) -> {
                    EdgeConfig.set(EdgeConfig.SWITCH_STYLE, which == 0);
                    presentFragment(new EdgeSettingsActivity(page), true, true);
                });
                styleBuilder.setNegativeButton(t("Cancel", "Отмена"), null);
                styleBuilder.show();
                return;
            }
            case ID_RESTRICTED:
                EdgeConfig.toggle(EdgeConfig.ALLOW_RESTRICTED, true);
                break;
            case ID_NO_ADS:
                EdgeConfig.toggle(EdgeConfig.NO_ADS, true);
                break;
            case ID_HD:
                EdgeConfig.toggle(EdgeConfig.HD_PHOTOS, false);
                break;
            case ID_SECRET:
                EdgeConfig.toggle(EdgeConfig.SECRET_FREE, true);
                break;
            case ID_TTL:
                EdgeConfig.toggle(EdgeConfig.KEEP_TTL, true);
                break;
            case ID_HIDE_PHONE:
                EdgeConfig.toggle(EdgeConfig.HIDE_PHONE, false);
                org.telegram.messenger.NotificationCenter.getGlobalInstance().postNotificationName(
                        org.telegram.messenger.NotificationCenter.updateInterfaces, 0);
                break;
            case ID_HIDE_STORIES:
                EdgeConfig.toggle(EdgeConfig.HIDE_STORIES, false);
                org.telegram.messenger.NotificationCenter.getGlobalInstance().postNotificationName(
                        org.telegram.messenger.NotificationCenter.storiesEnabledUpdate);
                break;
            case ID_HIDE_PREMIUM:
                EdgeConfig.toggle(EdgeConfig.HIDE_PREMIUM, false);
                org.telegram.messenger.NotificationCenter.getGlobalInstance().postNotificationName(
                        org.telegram.messenger.NotificationCenter.updateInterfaces, 0);
                break;
            case ID_TIME_SECONDS:
                EdgeConfig.toggle(EdgeConfig.TIME_SECONDS, false);
                break;
            case ID_DELETED_COUNTER: {
                EdgeConfig.toggle(EdgeConfig.DELETED_COUNTER, false);
                org.telegram.messenger.NotificationCenter.getInstance(currentAccount).postNotificationName(
                        org.telegram.messenger.NotificationCenter.edgeDeletedCountsLoaded);
                break;
            }
            case ID_NO_ROUNDING:
                EdgeConfig.toggle(EdgeConfig.NO_ROUNDING, false);
                break;
            case ID_STICKER_TIME:
                EdgeConfig.toggle(EdgeConfig.STICKER_NO_TIME, false);
                break;
            case ID_KB_SCROLL:
                EdgeConfig.toggle(EdgeConfig.HIDE_KEYBOARD_SCROLL, false);
                break;
            case ID_GLASS:
                EdgeConfig.toggle(EdgeConfig.GLASS_STROKE, true);
                break;
            case ID_GLASS_ENHANCED:
                EdgeConfig.toggle(EdgeConfig.GLASS_ENHANCED, true);
                afterGlassChange();
                return;
            case ID_GLASS_PRESET:
                showGlassPresetDialog();
                return;
            case ID_GLASS_OPACITY:
                showGlassOpacityDialog();
                return;
            case ID_GLASS_BLUR:
                showGlassBlurDialog();
                return;
            case ID_GLASS_HIGHLIGHT:
                showGlassHighlightDialog();
                return;
            case ID_GLASS_BUBBLES:
                EdgeConfig.toggle(EdgeConfig.GLASS_BUBBLES, true);
                afterGlassChange();
                return;
            case ID_GOOEY:
                EdgeConfig.toggle(EdgeConfig.GOOEY_AVATAR, true);
                break;
            case ID_BOTTOM_TABS: {
                final boolean nowHidden = EdgeConfig.toggle(EdgeConfig.HIDE_BOTTOM_TABS, false);
                if (nowHidden && getParentActivity() != null) {
                    org.telegram.ui.Components.BulletinFactory.of(this).createSimpleBulletin(R.raw.info,
                            t("To bring the tabs back: menu \u22EE on the chat list \u2192 Settings", "Вернуть вкладки: меню \u22EE в списке чатов \u2192 Настройки")).show();
                }
                break;
            }
            case ID_HIDE_ALL_FOLDER:
                EdgeConfig.toggle(EdgeConfig.HIDE_ALL_FOLDER, false);
                org.telegram.messenger.NotificationCenter.getInstance(getCurrentAccount()).postNotificationName(org.telegram.messenger.NotificationCenter.dialogFiltersUpdated);
                break;
            case ID_MINI_AVATAR:
                EdgeConfig.toggle(EdgeConfig.MINI_SENDER_AVATAR, false);
                break;
            case ID_MEDIA_PREVIEW:
                EdgeConfig.toggle(EdgeConfig.MEDIA_PREVIEW, true);
                break;
            case ID_TABLET: {
                int m = EdgeConfig.tabletMode();
                m = (m + 1) % 3;
                EdgeConfig.setTabletMode(m);
                android.widget.Toast.makeText(getParentActivity(), t("Restart the app to apply", "Перезапустите приложение, чтобы применить"), android.widget.Toast.LENGTH_SHORT).show();
                break;
            }
            case ID_SPEED_BOOST:
                EdgeConfig.cycleSpeedBoost();
                break;
            case ID_STICKER_SIZE:
                EdgeMarks.showStickerSizeDialog(this, this::refreshViews);
                return;
            case ID_MARK_TEXT:
                EdgeMarks.showMarkTextDialog(this, this::refreshViews);
                return;
            case ID_STT:
                EdgeMarks.showSttKeyDialog(this);
                return;
            case ID_STT_BUTTON:
                EdgeConfig.toggle(EdgeConfig.STT_BUTTON, false);
                break;
            case ID_GHOST_CHATS:
                presentFragment(new EdgeSettingsActivity(PAGE_GHOST_CHATS));
                return;
            case ID_GHOST_CHATS_SEARCH:
                showGhostSearchDialog();
                return;
            case ID_API_KEYS:
                EdgeMarks.showApiKeyDialog(this, false);
                return;
            case ID_IOS_PANEL:
                EdgeConfig.toggle(EdgeConfig.IOS_PANEL, false);
                break;
            case ID_SNOW:
                EdgeConfig.toggle(EdgeConfig.SNOWFLAKES, false);
                break;
            case ID_CHECK_UPDATES: {
                final android.content.Context ctx = getParentActivity();
                EdgeUpdater.check(ctx, (info, upToDate) -> {
                    if (ctx == null) {
                        return;
                    }
                    if (info != null && !upToDate) {
                        EdgeUpdater.showDialog(getParentActivity(), info);
                    } else {
                        android.widget.Toast.makeText(ctx, t("You are on the latest version", "У вас последняя версия"),
                                android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }
            case ID_LOCK_SEARCH: {
                showLockSearchDialog();
                return;
            }
            case ID_NO_SAVE_SEARCH: {
                showNoSaveSearchDialog();
                return;
            }
            case ID_WHATS_NEW: {
            presentFragment(new EdgeWhatsNewActivity());
            break;
        }
        case ID_YEAR_REVIEW: {
            presentFragment(new EdgeYearStoryActivity());
            break;
        }
        case ID_REPORT_BUG: {
            try {
                final String version = org.telegram.messenger.EdgeUpdater.currentVersionCode(getParentActivity()) + "";
                final String title = "[" + t("Bug", "Баг") + "] " + version + " ";
                final String url = "https://github.com/fraylist/EdgeGram/issues/new?template=bug_report.yml&title="
                        + android.net.Uri.encode(title);
                final android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(url));
                getParentActivity().startActivity(intent);
            } catch (Throwable e) {
                org.telegram.messenger.FileLog.e(e);
            }
            break;
        }
        case ID_UPDATE_URL: {
                showUpdateUrlDialog();
                return;
            }
            case ID_BACKUP_EXPORT: {
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                intent.putExtra(android.content.Intent.EXTRA_TITLE, "edgegram-settings.json");
                startActivityForResult(intent, REQ_BACKUP_EXPORT);
                return;
            }            case ID_BACKUP_IMPORT: {
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                startActivityForResult(intent, REQ_BACKUP_IMPORT);
                return;
            }
            case ID_DIARY: {
                android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
                intent.setType("text/html");
                intent.putExtra(android.content.Intent.EXTRA_TITLE, EdgeDiary.suggestedFileName());
                startActivityForResult(intent, REQ_DIARY);
                return;
            }
            case ID_ALL_DELETED: {
                presentFragment(new EdgeDeletedActivity());
                return;
            }
            case ID_RETENTION: {
                showRetentionDialog();
                return;
            }
            case ID_WAKE_LOCK: {
                org.telegram.messenger.EdgeConfig.toggle(org.telegram.messenger.EdgeConfig.WAKE_LOCK, false);
                EdgeKeepAliveService.start(getParentActivity());
                break;
            }
            case ID_KEEP_ALIVE: {
                final boolean on = EdgeConfig.toggle(EdgeConfig.KEEP_ALIVE, false);
                if (on) {
                    EdgeKeepAliveService.start(getParentActivity());
                } else {
                    EdgeKeepAliveService.stop(getParentActivity());
                }
                break;
            }
            case ID_NOTIF_PERM:
                openNotificationSettings();
                return;
            case ID_BATTERY:
                requestIgnoreBattery();
                return;
            case ID_APP_SETTINGS:
                openAppDetails();
                return;
            case ID_NOTIF_CHANNELS:
                openNotificationSettings();
                return;
            case ID_APPEARANCE:
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                return;
            case ID_CLEAR:
                if (getParentActivity() == null) {
                    return;
                }
                AlertDialog.Builder b = new AlertDialog.Builder(getParentActivity());
                b.setTitle(t("Clear saved history?", "Очистить сохранённую историю?"));
                b.setMessage(t("Marks of deleted messages and the edit history will be removed from this device.", "Метки удалённых сообщений и история правок будут удалены с этого устройства."));
                b.setPositiveButton(t("Clear", "Очистить"), (d, w) -> {
                    EdgeStore.getInstance(currentAccount).clearAll();
                    refreshViews();
                });
                b.setNegativeButton(org.telegram.messenger.LocaleController.getString(R.string.Cancel), null);
                showDialog(b.create());
                return;
            default:
                return;
        }
        refreshViews();
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    /** Preset colors plus a wheel that opens the full HSV picker. */
    private static class PaletteView extends View {
        private final Runnable onChanged;
        private final Runnable onPick;
        private static final int[] COLORS = {
                EdgeConfig.COLOR_RED, 0xFFFF7043, 0xFFFFB300, 0xFF43A047,
                EdgeConfig.COLOR_BLUE, 0xFF7E57C2, EdgeConfig.COLOR_PINK
        };
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);

        PaletteView(Context context, Runnable onChanged, Runnable onPick) {
            super(context);
            this.onChanged = onChanged;
            this.onPick = onPick;
            ring.setStyle(Paint.Style.STROKE);
            ring.setStrokeWidth(AndroidUtilities.dp(3));
        }

        private int count() {
            return COLORS.length + 1;
        }

        private float cell() {
            return (getWidth() - AndroidUtilities.dp(32)) / (float) count();
        }

        private float cx(int i) {
            return AndroidUtilities.dp(16) + cell() * i + cell() / 2f;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int w = getWidth();
            final int h = getHeight();
            final float cell = cell();
            final float r = Math.min(cell / 2f - AndroidUtilities.dp(3), AndroidUtilities.dp(21));
            final int selected = EdgeConfig.getMarkColor();
            boolean selectedIsPreset = false;
            for (int i = 0; i < COLORS.length; i++) {
                float x = cx(i);
                paint.setColor(COLORS[i]);
                canvas.drawCircle(x, h / 2f, r, paint);
                if (COLORS[i] == selected) {
                    selectedIsPreset = true;
                    ring.setColor(0xFFFFFFFF);
                    canvas.drawCircle(x, h / 2f, r + AndroidUtilities.dp(4), ring);
                }
            }
            // the wheel: any color
            final float x = cx(COLORS.length);
            int[] sweep = new int[]{
                    Color.HSVToColor(new float[]{0, 1, 1}),
                    Color.HSVToColor(new float[]{90, 1, 1}),
                    Color.HSVToColor(new float[]{180, 1, 1}),
                    Color.HSVToColor(new float[]{270, 1, 1}),
                    Color.HSVToColor(new float[]{360, 1, 1})
            };
            paint.setShader(new android.graphics.SweepGradient(x, h / 2f, sweep, null));
            canvas.drawCircle(x, h / 2f, r, paint);
            paint.setShader(null);
            paint.setColor(0xCC000000);
            canvas.drawCircle(x, h / 2f, r * 0.52f, paint);
            paint.setColor(0xFFFFFFFF);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(AndroidUtilities.dp(2.2f));
            canvas.drawLine(x - r * 0.26f, h / 2f, x + r * 0.26f, h / 2f, paint);
            canvas.drawLine(x, h / 2f - r * 0.26f, x, h / 2f + r * 0.26f, paint);
            paint.setStyle(Paint.Style.FILL);
            if (!selectedIsPreset) {
                ring.setColor(0xFFFFFFFF);
                canvas.drawCircle(x, h / 2f, r + AndroidUtilities.dp(4), ring);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_UP) {
                int i = (int) ((e.getX() - AndroidUtilities.dp(16)) / cell());
                if (i >= 0 && i < COLORS.length) {
                    EdgeConfig.setMarkColor(COLORS[i]);
                    invalidate();
                    if (onChanged != null) {
                        onChanged.run();
                    }
                } else if (i == COLORS.length && onPick != null) {
                    onPick.run();
                }
            }
            return true;
        }
    }
}
