package org.telegram.messenger;

import java.util.ArrayList;

/** Cards for the What's new screen: a drawn preview plus two lines of text. */
public class EdgeNews {

    public static final int PREVIEW_SWITCHES = 0;
    public static final int PREVIEW_CHIPS = 1;
    public static final int PREVIEW_STORAGE = 2;
    public static final int PREVIEW_MEDIA = 3;
    public static final int PREVIEW_SMALL_SWITCHES = 4;

    public static class Card {
        public final int preview;
        public final String title;
        public final String desc;

        Card(int preview, String title, String desc) {
            this.preview = preview;
            this.title = title;
            this.desc = desc;
        }
    }

    public static ArrayList<Card> cards() {
        final ArrayList<Card> list = new ArrayList<>();
        list.add(new Card(PREVIEW_SWITCHES,
                EdgeConfig.tr("MagicOS switches", "Тумблеры в стиле MagicOS"),
                EdgeConfig.tr("Bigger, with a white thumb and a soft shadow. Do not like them? The old ones are one tap away in settings.",
                        "Крупные, с белым бегунком и мягкой тенью. Не нравятся — привычные возвращаются одной настройкой.")));
        list.add(new Card(PREVIEW_SMALL_SWITCHES,
                EdgeConfig.tr("Switch style of your choice", "Стиль тумблеров на выбор"),
                EdgeConfig.tr("MagicOS or the Telegram look, switched in Look and privacy.",
                        "MagicOS или как в Telegram — переключается в «Виде и приватности».")));
        list.add(new Card(PREVIEW_CHIPS,
                EdgeConfig.tr("Notes about people", "Заметки о людях"),
                EdgeConfig.tr("Your own text and coloured tags in the profile. Only you can see them.",
                        "Свой текст и цветные теги в профиле. Видно только вам.")));
        list.add(new Card(PREVIEW_STORAGE,
                EdgeConfig.tr("Storage", "Хранилище"),
                EdgeConfig.tr("What the deleted messages take, and a size limit: 5, 15, 35 GB or none.",
                        "Сколько занимают удалёнки и лимит: 5, 15, 35 ГБ или без него.")));
        list.add(new Card(PREVIEW_MEDIA,
                EdgeConfig.tr("Media from deleted messages", "Медиа из удалёнок"),
                EdgeConfig.tr("Photos and files from deleted messages are kept with a preview and land in the HTML diary.",
                        "Фото и файлы из удалённых сообщений сохраняются с превью и попадают в дневник.")));
        return list;
    }
}