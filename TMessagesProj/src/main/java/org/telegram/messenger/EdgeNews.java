package org.telegram.messenger;

import java.util.ArrayList;

/** Cards for the What's new screen: a drawn preview plus two lines of text. */
public class EdgeNews {

    public static final int PREVIEW_SWITCHES = 0;
    public static final int PREVIEW_CHIPS = 1;
    public static final int PREVIEW_STORAGE = 2;
    public static final int PREVIEW_MEDIA = 3;
    public static final int PREVIEW_SMALL_SWITCHES = 4;
    public static final int PREVIEW_YEAR = 5;
    public static final int PREVIEW_EDIT_DIFF = 6;
    public static final int PREVIEW_COMMUNITY = 7;
    /** No drawing above the text: a text-only card. */
    public static final int PREVIEW_NONE = -1;

    public static class Card {
        public final int preview;
        public final String title;
        public final String desc;
        /** Version code the change shipped in, so older cards can be pushed into the history list. */
        public final int since;

        Card(int preview, int since, String title, String desc) {
            this.preview = preview;
            this.since = since;
            this.title = title;
            this.desc = desc;
        }
    }

    public static ArrayList<Card> cards() {
        final ArrayList<Card> list = new ArrayList<>();
        // The newest release cards come from the same source as the changelog, OTA and README.
        final EdgeChangelog.Entry latest = EdgeChangelog.latest();
        if (latest != null) {
            for (String bullet : latest.bullets()) {
                String title = bullet;
                String desc = "";
                final int cut = bullet.indexOf(": ");
                if (cut > 0 && cut <= 80) {
                    title = bullet.substring(0, cut);
                    desc = bullet.substring(cut + 2);
                }
                list.add(new Card(PREVIEW_NONE, latest.versionCode, title, desc));
            }
        }
        list.add(new Card(PREVIEW_NONE, 74339,
                EdgeConfig.tr("Transcription button on voice", "Кнопка расшифровки у голосовых"),
                EdgeConfig.tr("Accounts without Premium get the \u00AB\u2192A\u00BB button on voice messages: tap it and the transcript opens right in the bubble. EdgeGram \u2192 Tools \u2192 Transcription button on voice.",
                        "У аккаунтов без Premium на голосовых появляется кнопка «→A»: тап — и расшифровка открывается прямо в пузыре. EdgeGram → Инструменты → Кнопка расшифровки у голосовых.")));
        list.add(new Card(PREVIEW_NONE, 74339,
                EdgeConfig.tr("Ghost per chat", "Призрак по чатам"),
                EdgeConfig.tr("In the selected chats your read receipts and typing status are never sent. Choose them in Ghost mode \u2192 Ghost in selected chats.",
                        "В выбранных чатах не уходят отметки о прочтении и статус «печатает». Выбор чатов — Режим призрака → Призрак в выбранных чатах.")));
        list.add(new Card(PREVIEW_NONE, 74339,
                EdgeConfig.tr("Channel and chat in FAQ", "Канал и чат в FAQ"),
                EdgeConfig.tr("The Channel and Chat tiles at the top of the FAQ open the channel and the chat inside the app again.",
                        "Плитки «Канал» и «Чат» вверху FAQ снова открывают канал и чат внутри приложения.")));
        list.add(new Card(PREVIEW_YEAR, 74309,
                EdgeConfig.tr("Year in review", "Итоги года"),
                EdgeConfig.tr("Your year in numbers, as a story you swipe through. Messages, gigabytes and the person you talk to most. Counted on this phone only.",
                        "Твой год в цифрах в формате сторис: сообщения, гигабайты и главный человек года. Считается только на телефоне.")));
        list.add(new Card(PREVIEW_EDIT_DIFF, 74309,
                EdgeConfig.tr("Edits show what changed", "Правки показывают изменения"),
                EdgeConfig.tr("Removed words are struck through in red, added ones glow green. In All deleted and by long pressing a message.",
                        "Убранное зачёркнуто красным, добавленное — зелёным. Видно в «Все удалёнки» и по долгому нажатию на сообщение.")));
        list.add(new Card(PREVIEW_COMMUNITY, 74309,
                EdgeConfig.tr("Channel and chat", "Канал и чат"),
                EdgeConfig.tr("The EdgeGram channel with releases and the chat for questions and bug reports, right at the top of the FAQ.",
                        "Канал EdgeGram с релизами и чат для вопросов и багов — в самом верху FAQ.")));
        list.add(new Card(PREVIEW_SWITCHES, 73269,
                EdgeConfig.tr("MagicOS switches", "Тумблеры в стиле MagicOS"),
                EdgeConfig.tr("Bigger, with a white thumb and a soft shadow. Do not like them? The old ones are one tap away in settings.",
                        "Крупные, с белым бегунком и мягкой тенью. Не нравятся — привычные возвращаются одной настройкой.")));
        list.add(new Card(PREVIEW_SMALL_SWITCHES, 73269,
                EdgeConfig.tr("Switch style of your choice", "Стиль тумблеров на выбор"),
                EdgeConfig.tr("MagicOS or the Telegram look, switched in Look and privacy.",
                        "MagicOS или как в Telegram — переключается в «Виде и приватности».")));
        list.add(new Card(PREVIEW_CHIPS, 73259,
                EdgeConfig.tr("Notes about people", "Заметки о людях"),
                EdgeConfig.tr("Your own text and coloured tags in the profile. Only you can see them.",
                        "Свой текст и цветные теги в профиле. Видно только вам.")));
        list.add(new Card(PREVIEW_STORAGE, 73239,
                EdgeConfig.tr("Storage", "Хранилище"),
                EdgeConfig.tr("What the deleted messages take, and a size limit: 5, 15, 35 GB or none.",
                        "Сколько занимают удалёнки и лимит: 5, 15, 35 ГБ или без него.")));
        list.add(new Card(PREVIEW_MEDIA, 73239,
                EdgeConfig.tr("Media from deleted messages", "Медиа из удалёнок"),
                EdgeConfig.tr("Photos and files from deleted messages are kept with a preview and land in the HTML diary.",
                        "Фото и файлы из удалённых сообщений сохраняются с превью и попадают в дневник.")));
        return list;
    }
}
