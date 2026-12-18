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
            new Entry(74339, "13.4.6 build 33",
                    new String[]{
                            "Voice transcription button: accounts without Premium get the \u00AB\u2192A\u00BB button on voice messages — the text opens right in the bubble. EdgeGram \u2192 Tools \u2192 Transcription button (off by default)",
                            "Per-chat ghost: in the selected chats your read receipts and typing status are never sent. Ghost mode \u2192 Ghost in selected chats",
                            "Fixed the Channel and Chat tiles at the top of the FAQ: they open the channel and the chat inside the app again",
                            "iOS input panel: in groups the text now starts right after the \u00ABSend as\u2026\u00BB avatar, like in private chats",
                            "Deleted media: if the media was not saved before the message was deleted, a clear message is shown instead of an endless loading loop"
                    },
                    new String[]{
                            "Кнопка расшифровки у голосовых: для аккаунтов без Premium на голосовых появляется кнопка «→A» — текст открывается прямо в пузыре. EdgeGram → Инструменты → Кнопка расшифровки у голосовых (по умолчанию выключена)",
                            "Призрак по чатам: в выбранных чатах не отправляются отметки о прочтении и статус «печатает». Режим призрака → Призрак в выбранных чатах",
                            "Исправлены плитки «Канал» и «Чат» вверху FAQ: снова открывают канал и чат внутри приложения",
                            "iOS-панель ввода: в группах текст теперь начинается сразу после аватара «Отправить как…», как в личных чатах",
                            "Медиа удалёнок: если медиа не успело сохраниться до удаления сообщения, показывается понятное сообщение вместо бесконечной загрузки"
                    }),
            new Entry(74329, "13.4.6 build 32",
                    new String[]{
                            "Deleted media: photos, videos and files are downloaded in advance (Wi-Fi by default) and saved even if the message is deleted",
                            "Spy mode: choose what to download, Wi-Fi or any network, and the file size limit — 40, 200, 400, 600 MB, 1 GB or no limit",
                            "Fixed deleted video notes and photos: opening them no longer loops with \"Message doesn't exist\", the saved copy is used instead"
                    },
                    new String[]{
                            "Медиа удалёнок: фото, видео и файлы скачиваются заранее (по умолчанию по Wi-Fi) и сохраняются, даже если сообщение удалили",
                            "В «Режиме шпиона»: что скачивать, Wi-Fi или любая сеть, и лимит файла — 40, 200, 400, 600 МБ, 1 ГБ или без лимита",
                            "Исправлены удалённые кружки и фото: при открытии больше нет цикла «Сообщение не найдено» — используется сохранённая копия"
                    }),
            new Entry(74319, "13.4.6 build 31",
                    new String[]{
                            "Fixed What's new: the cards of this release are now separated from the history of older versions, before they went in one continuous list",
                            "Fixed What's new: the version chip is no longer cut off by the header",
                            "Fixed the year review: the \"longest message\" line always showed 0 characters, now the number of media messages is shown",
                            "Fixed the year review preview on What's new: it shows your real message count instead of a made up number"
                    },
                    new String[]{
                            "Исправлено «Что нового»: карточки этой версии отделены от истории прошлых версий — раньше всё шло одним сплошным списком",
                            "Исправлено «Что нового»: номер версии больше не обрезается шапкой экрана",
                            "Исправлены «Итоги года»: строка «самое длинное сообщение» всегда показывала 0 символов — теперь там число медиа-сообщений",
                            "Исправлено превью «Итогов года» в «Что нового»: показывается твоё реальное число сообщений, а не выдуманное"
                    }),
            new Entry(74309, "13.4.6 build 30",
                    new String[]{
                            "Year in review: your numbers as a story, in EdgeGram settings",
                            "Edits show what changed: removed in red strikethrough, added in green, in All deleted and in the chat menu",
                            "EdgeGram channel and chat links at the top of the FAQ"
                    },
                    new String[]{
                            "«Итоги года»: твой год в цифрах в формате сторис — в настройках EdgeGram",
                            "Правки показывают изменения: убрано красным зачёркнутым, добавлено зелёным — в «Все удалёнки» и в меню сообщения",
                            "Канал и чат EdgeGram — ссылки в самом верху FAQ"
                    }),
            new Entry(74299, "13.4.6 build 29",
                    new String[]{
                            "New Telegram base 13.4.6: the news tab, speech to text and the fixes that came with it",
                            "Sign in with the official Telegram identity: a new login no longer ends with \"try again later\"",
                            "Hide the \u00ABAll\u00BB tab: the chat list opens on your first folder",
                            "iOS input panel: the paperclip is back in its round button"
                    },
                    new String[]{
                            "Новая база Telegram 13.4.6: лента «Новости», расшифровка голосовых и исправления от Telegram",
                            "Вход с официальной личностью Telegram: новый вход больше не заканчивается «попробуйте позже»",
                            "Скрыть вкладку «Все»: список чатов открывается сразу на первой папке",
                            "iOS-панель ввода: скрепка снова в своём кружке и видна"
                    }),
            new Entry(73289, "13.2.2 r28",
                    new String[]{
                            "Sign in with the official Telegram identity: a new login no longer ends with \"try again later\"",
                            "Hide the \u00ABAll\u00BB tab: the chat list opens on your first folder"
                    },
                    new String[]{
                            "Вход с официальной личностью Telegram: новый вход больше не заканчивается «попробуйте позже»",
                            "Скрыть вкладку «Все»: список чатов открывается сразу на первой папке"
                    }),
            new Entry(73279, "13.2.2 r27",
                    new String[]{"login fix"},
                    new String[]{"фикс входа"}),
            new Entry(73269, "13.2.2 r26",
                    new String[]{
                            "MagicOS style switches: bigger, white thumb, soft shadow",
                            "Switch style of your choice: MagicOS or the Telegram look, in Look and privacy",
                            "New What's new screen with cards and hand drawn previews instead of a bare list",
                            "Coloured note tags: debt, work, family, no reply",
                            "The grey separator line next to the switches is gone"
                    },
                    new String[]{
                            "Тумблеры в стиле MagicOS: крупные, с белым бегунком и мягкой тенью",
                            "Стиль тумблеров на выбор: MagicOS или как в Telegram — в «Виде и приватности»",
                            "Новый экран «Что нового» с карточками и рисованными превью вместо списка",
                            "Цветные теги в заметках: должник, работа, семья, «не отвечать»",
                            "Убрана серая полоска-разделитель рядом с тумблерами"
                    }),
            new Entry(73259, "13.2.2 r25",
                    new String[]{
                            "Private notes on the profile: your own tags and text, only you can see them",
                            "Bold, italic, underline and strike through buttons inside the note",
                            "Storage screen: what the deleted messages take, a size limit and auto cleanup",
                            "Media of deleted messages is kept: thumbnails in All deleted, photos in the HTML diary",
                            "The storage slider no longer moves when you scroll the list"
                    },
                    new String[]{
                            "Заметки о людях в профиле: свои теги и текст, видно только тебе",
                            "Кнопки жирного, курсива, подчёркивания и зачёркивания прямо в заметке",
                            "Экран «Хранилище»: сколько занимают удалёнки, лимит размера и автоочистка",
                            "Медиа удалённых сообщений сохраняется: превью в «Все удалёнки», фото в HTML-дневнике",
                            "Ползунок в хранилище больше не срабатывает при прокрутке списка"
                    }),
            new Entry(73249, "13.2.2 r24",
                    new String[]{
                            "All deleted: one screen with everything kept, search and filters",
                            "Chat exclusions: pick the chats that should not be kept",
                            "Auto cleanup by age: keep deleted messages for 30, 90 or 365 days",
                            "Spy mode is split into cards, and last seen reads like a human, not a timestamp",
                            "The FAQ inside the app is now in both Russian and English"
                    },
                    new String[]{
                            "«Все удалёнки»: всё сохранённое в одном списке, с поиском и фильтрами",
                            "Исключения чатов: ненужные чаты можно не сохранять",
                            "Автоочистка по возрасту: хранить удалёнки 30, 90 или 365 дней",
                            "«Режим шпиона» разбит на карточки, а «последний онлайн» читается по-человечески",
                            "FAQ в приложении теперь на русском и на английском"
                    }),
            new Entry(73239, "13.2.2 r23",
                    new String[]{
                            "Settings search that finds both Russian and English names",
                            "Foldable setting groups with a counter and a switch for the whole group",
                            "Chat diary in HTML: all saved deleted messages and edits in one file",
                            "The deleted stripe no longer repeats on every album tile",
                            "Your own profile shows the last seen time when ghost mode is on"
                    },
                    new String[]{
                            "Поиск по настройкам — ищет и по русским, и по английским названиям",
                            "Сворачиваемые группы настроек со счётчиком и тумблером на всю группу",
                            "Дневник чатов в HTML: все сохранённые удалёнки и правки одним файлом",
                            "Полоса у удалёнок больше не повторяется на каждой плитке альбома",
                            "Свой профиль показывает время последнего визита, когда включён призрак"
                    }),
            new Entry(73229, "13.2.2 r22",
                    new String[]{
                            "Deleted messages get a colored stripe on the left inside the bubble",
                            "Grey counter next to the time: deleted messages in the chat you have not read yet",
                            "The counter disappears once you open the chat. The switch is in Look and privacy, off by default"
                    },
                    new String[]{
                            "Удалённые сообщения помечены цветной полосой слева в пузыре",
                            "Серая цифра у времени: сколько удалёнок в этом чате вы ещё не читали",
                            "Цифра гаснет, когда откроете чат. Тумблер — в «Вид и приватность», по умолчанию выключен"
                    }),
            new Entry(73219, "13.2.2 r21",
                    new String[]{
                            "Ghost mark instead of the verified check for the official channel and the author",
                            "Tap the mark to see the caption",
                            "Local only: ordinary Telegram does not show it"
                    },
                    new String[]{
                            "Призрак вместо галочки у официального канала и у автора",
                            "Тап по значку показывает подпись",
                            "Только в EdgeGram — в обычном Telegram значка нет"
                    }),
            new Entry(73209, "13.2.2 r20",
                    new String[]{
                            "New app icon, plus a Ghost variant in the icon picker",
                            "Text no longer runs under the emoji button in the input field",
                            "Hide my phone number applies instantly, no restart needed"
                    },
                    new String[]{
                            "Новая иконка приложения и вариант «Призрак» в пикере иконок",
                            "Текст в поле ввода больше не заезжает под кнопку эмодзи",
                            "«Скрывать номер телефона» применяется сразу, без перезапуска"
                    }),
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
