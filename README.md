# EdgeGram

![release](https://img.shields.io/github/v/release/fraylist/EdgeGram?label=release&color=blue)
![downloads](https://img.shields.io/github/downloads/fraylist/EdgeGram/total?label=downloads&color=brightgreen)
![license](https://img.shields.io/github/license/fraylist/EdgeGram?label=license&color=lightgrey)
![platform](https://img.shields.io/badge/platform-Android%206%2B-informational)

Форк Telegram для Android **13.2.2** с тем, чего нет в оригинале: удалённые сообщения остаются в чате, режим призрака, история правок и своё оформление.

Пакет `org.telegram.messenger.edgegram` — ставится **рядом** с обычным Telegram, ничего не затирает.

---

## Скриншоты

| Поиск и группы в настройках | Дневник чатов в HTML |
|---|---|
| <img src="docs/screenshots/01-settings.png" width="300"> | <img src="docs/screenshots/03-diary.png" width="420"> |

<img src="docs/screenshots/02-groups.png" width="300">

*На скриншотах настройки и демо-данные — чужие переписки не публикуются.*

---

## Что внутри

### 🗑 Удалённые сообщения
- Сообщение, удалённое собеседником, остаётся в чате с пометкой «удалено».
- **Цветная полоса** слева в пузыре — удалёнку видно сразу. Цвет берётся из настройки метки.
- **Счётчик непрочитанных удалёнок** у времени в списке чатов: серая цифра, гаснет, когда открыл чат.
- **Дневник чатов в HTML** — все сохранённые удалёнки и правки одним файлом: по чатам, с датами, правки как «было → стало`.
- **Экран «Все удалёнки»** — всё сохранённое по всем чатам: поиск, фильтры (удалёнки / правки / медиа), группировка по дням, тап открывает чат на этом сообщении.
- **Исключения чатов** — отметь чат, и удалёнки в нём не сохраняются: ни метки, ни счётчика, ни записи в дневнике.

### ✏️ История правок
Долгое нажатие на изменённое сообщение → «История правок»: видно, что было написано раньше.

### 👻 Режим призрака
- Не отмечать прочитанным, скрывать «печатает», не показывать «в сети».
- «Читать при действиях» — статус двигается только когда реально пишешь.
- При включённом «всегда не в сети» свой профиль тоже показывает «был(а) в сети …», а не «онлайн».

### 🕵️ Режим шпиона
- Поиск по сохранённому: «Скрытое от меня» — удалёнки и правки по всем чатам.
- Сохранение удалённых каналов и групп (открываются только для чтения).
- Запоминание последнего точного онлайна и показ его как «примерно», если статус скрыт.

### 🎭 Скрытый режим
- Второй код для входа и невидимые аккаунты.
- Чаты под отпечатком пальца.

### 🎨 Оформление
- Своя метка удалёнок: любой текст или эмодзи и цвет.
- Иконки приложения, размер стикеров, iOS-панель ввода, снежинки, скругления.
- Поиск по настройкам — ищет и по русским, и по английским названиям.
- Сворачиваемые группы настроек со счётчиком и тумблером на всю группу.

### 🚫 Без лишнего
- Реклама отключена.
- Скрытие своего номера, историй и предложений Premium.
- Расшифровка голосовых в текст (свой ключ Groq или любого OpenAI-совместимого сервиса).

---

## Скачать

Актуальная сборка: **[Releases →](https://github.com/fraylist/EdgeGram/releases/latest)**

- **arm64** — для современных телефонов, ~40 МБ.
- **universal** — для старых 32-битных и на всякий случай, ~77 МБ.

Установка: скачать APK → разрешить установку из неизвестных источников → поставить. Приложение встанет отдельной иконкой, обычный Telegram останется.

Обновления приходят прямо в приложение: Настройки → EdgeGram → Проверить обновления.

---

## Проверка сборки

- Исходники открыты, лицензия **GPL-2.0**.
- Подпись: **CN=EdgeGram**
- SHA-256 сертификата: `5a85ecbaafba76b8954c4e188d9a12d8dbde5f90f266f9101a267680f65ff54b`
- Хэши APK — в `SHA256SUMS.txt` рядом с релизом, отпечаток — в `CERTIFICATES.txt`.

---

## Сборка из исходников

Нужны JDK 17, Android SDK и Gradle 8.13.

```bash
git clone --recursive https://github.com/fraylist/EdgeGram.git
cd EdgeGram
./gradlew :TMessagesProj_App:assembleAfatRelease -PedgeAbi=arm64-v8a
```

APK появится в `TMessagesProj_App/build/outputs/apk/afat/release/`.

---

## FAQ

**Это официальный клиент?** Нет. Неофициальный форк, с Telegram не связан.
**Можно ставить вместе с обычным Telegram?** Да, другой пакет — обе версии живут рядом.
**Удалёнки видит собеседник?** Нет, всё хранится только на устройстве.
**Фото и видео из удалёнок сохраняются?** Пока нет — сохраняется текст, у медиа стоит пометка. Файлы — в планах.
**Почему нет в Google Play?** Такие клиенты там не размещают.

---

## Контакты

- Канал: [@EdgeGramOriginal](https://t.me/EdgeGramOriginal)
- Автор: [@fru2nyanya](https://t.me/fru2nyanya)
- Баги и идеи: [Issues](https://github.com/fraylist/EdgeGram/issues)
- Зеркало: [gitlab.com/fraylist/edgegram](https://gitlab.com/fraylist/edgegram)

---

## English

EdgeGram is a third-party Telegram client for Android (fork of Telegram 13.2.2) with kept deleted messages, edit history, a ghost mode, per-chat fingerprint lock, hidden accounts and a customizable look.

Highlights: deleted messages stay with a colored stripe, an unread-deleted counter in the chat list, an "All deleted" screen with search and filters, an HTML "chat diary" export, per-chat exclusions, ghost mode (no read receipts, no typing, always offline), and a settings search that works in Russian and English. In-app FAQ answers every of these in both languages.

Package `org.telegram.messenger.edgegram` installs next to the official Telegram app. Download the latest APK from [Releases](https://github.com/fraylist/EdgeGram/releases/latest) — pick `arm64` for modern phones.

GPL-2.0. Not affiliated with Telegram.

---

## Лицензия

GPL-2.0. Проект основан на исходном коде Telegram for Android (GPL-2.0), авторство оригинального кода сохранено. «Telegram» — товарный знак Telegram FZ-LLC; проект неофициальный и не связан с Telegram.
