package org.telegram.messenger;

/** Human-readable changelog bundled with the app, newest first. */
public class EdgeChangelog {

    public static class Entry {
        public final int versionCode;
        public final String version;
        public final String[] en;
        public final String[] ru;

        Entry(int versionCode, String version, String[] en, String[] ru) {
            this.versionCode = versionCode;
            this.version = version;
            this.en = en;
            this.ru = ru;
        }

        public String[] bullets() {
            return EdgeConfig.tr("en", "ru").equals("ru") ? ru : en;
        }
    }

    public static final Entry[] ENTRIES = new Entry[]{
            new Entry(73199, "13.2.2 r19",
                    new String[]{
                            "Hide stories applies instantly and now really hides the stories row",
                            "Setting descriptions wrap instead of being cut off",
                            "New screen: What's new, plus a popup after updating",
                            "Update progress bar follows the theme instead of being black"
                    },
                    new String[]{
                            "«Скрывать истории» применяется сразу и теперь действительно убирает ленту",
                            "Описания в настройках переносятся, а не обрезаются",
                            "Новый экран «Что нового» и окно после обновления",
                            "Полоса прогресса обновления в цвет темы, а не чёрная"
                    }),
            new Entry(73189, "13.2.2 r18",
                    new String[]{
                            "FAQ search bar stays pinned while scrolling",
                            "Download progress and cancel for app updates",
                            "The downloaded update is checked before install"
                    },
                    new String[]{
                            "Строка поиска в FAQ закреплена сверху и не «плавает»",
                            "Прогресс и отмена при скачивании обновления",
                            "Скачанный файл обновления проверяется перед установкой"
                    }),
            new Entry(73179, "13.2.2 r17",
                    new String[]{
                            "Percentage and progress bar while downloading an update",
                            "Clear error messages when the download fails"
                    },
                    new String[]{
                            "Проценты и полоса загрузки при скачивании обновления",
                            "Понятные сообщения об ошибке, если скачать не удалось"
                    }),
            new Entry(73169, "13.2.2 r16",
                    new String[]{
                            "Deleted channels and groups stay in the chat list, history opens read-only",
                            "New screen: saved chats, with permanent delete",
                            "Off by default \u2014 enable in Settings, EdgeGram, History"
                    },
                    new String[]{
                            "Удалённые каналы и группы остаются в списке, история открывается только для чтения",
                            "Новый экран «Сохранённые чаты» с удалением навсегда",
                            "По умолчанию выключено \u2014 включается в Настройки, EdgeGram, История"
                    }),
    };

    public static Entry latest() {
        return ENTRIES.length == 0 ? null : ENTRIES[0];
    }
}
