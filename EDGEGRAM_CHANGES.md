# Что изменено относительно Telegram

База: **Telegram for Android 13.4.6** (репозиторий `DrKLO/Telegram`, коммит `4a0740dc`, влит 10 декабря 2026).

Этот файл нужен для обновлений: когда выйдет новая версия Telegram, по нему видно, что и где мы дописывали, чтобы перенести изменения на новую базу.

Всего: **20 новых файлов** и **57 изменённых** файлов апстрима.

## Новые файлы

| Файл | Что делает |
|---|---|
| `messenger/MashaConfig.java` | Все настройки EdgeGram в SharedPreferences, фильтр «призрачных» запросов, ключи API, метка удалёнок |
| `messenger/MashaStore.java` | Локальная база: сохранённые удалённые сообщения и история правок |
| `ui/MashaSettingsActivity.java` | Экран настроек EdgeGram: главная с разделами и подстраницы |
| `ui/MashaFaqActivity.java` | FAQ с поиском, оглавлением и превью-иллюстрациями |
| `ui/MashaMarks.java` | Метка «удалено», подсветка, диалоги истории правок, расшифровки, размера стикеров, ключей API |
| `ui/Components/MashaPreviewView.java` | Превью чата и списка чатов для настроек |
| `ui/Components/MashaStickerPreviewView.java` | Превью размера стикера |
| `res/drawable-nodpi/masha_sticker.png` | Картинка для превью стикера |
| `res/mipmap-*/mg_icon_*.png` | Передний и задний слой иконки с котиками |
| `.github/workflows/build.yml` | Сборка APK и публикация релиза |
| `HOW_TO_BUILD.md` | Инструкция по сборке |

## Изменённые файлы апстрима

**Настройки и ключи**
- `BuildVars.java` — вписаны `APP_ID` и `APP_HASH`.
- `ApplicationLoader.java` — `MashaConfig.applyApiKeys()` при старте.
- `gradle.properties`, `TMessagesProj_App/build.gradle` — подпись EdgeGram, суффикс пакета `.edgegram`.
- `TMessagesProj_App/google-services.json` — добавлен клиент для пакета `org.telegram.messenger.edgegram`.

**Удалённые сообщения и правки**
- `MessagesController.java` — не удалять сообщения при `updateDeleteMessages` (и при push-удалении), запись правок в `MashaStore`, `mashaReadDialogNow` и `mashaMarkTtlRead`.
- `MessagesStorage.java` — `mashaResolveDialogs`, `mashaGetMessage`, отказ от очистки таймер-медиа.
- `NotificationCenter.java` — событие `mashaMessagesDeleted`.
- `ChatActivity.java` — пропуск удаления из UI, пункт «История правок», «Расшифровать».
- `ChatMessageCell.java` — метка и цвет метки, затемнение удалёнок, скрытие времени на стикерах, размер стикеров.

**Призрак и приватность**
- `MashaConfig.shouldDropRequest` + `tgnet/ConnectionsManager.java` — блокировка read-запросов, «печатает», oффлайн-статуса, просмотров историй; тихая отправка.
- `SendMessagesHelper.java` — «читать при действиях», тихие сообщения, подавление уведомлений о скриншотах.
- `MediaController.java` — не отправлять «сделал скриншот» в секретных чатах.
- `UserConfig.java` — лимит аккаунтов до 10, локальный Premium.
- `jni/tgnet/Defines.h`, `jni/tgnet/ConnectionsManager.cpp` — `MAX_ACCOUNT_COUNT 10` и экземпляры 5–9.

**Секретные чаты и медиа**
- `MessageObject.java`, `TLRPC.java` — снятие запрета пересылки и сохранения при включённой настройке.
- `SecretMediaViewer.java` — кнопка «Прочитано», отключаемый `FLAG_SECURE`.
- `SecretVoicePlayer.java`, `PhotoViewer.java`, `ProfileActivity.java`, `ChatActivity.java` — тот же флаг.

**Интерфейс и кастомизация (часть идей сверена с Nekogram)**
- `LocaleController.java` — время с секундами, без сокращения чисел, память последнего онлайна.
- `AndroidUtilities.java` — планшетный режим, размеры фото.
- `DialogCell.java` — мини-аватарки отправителей, превью медиа.
- `MainTabsActivity.java` — скрытие нижней панели вкладок.
- `DialogsActivity.java` — пункт «Настройки» в меню, когда вкладки скрыты.
- `ThemeActivity.java` — скругление пузырей до 30.
- `GlassRimRenderer.java` — отключаемые контуры стекла.
- `SettingsActivity.java`, `UserInfoActivity.java` — строка EdgeGram, скрытие номера.
- `LoginActivity.java` — диалог своих API-ключей при `API_ID_PUBLISHED_FLOOD`.
- `res/values*/strings.xml` — имя приложения EdgeGram во всех локалях.
- `res/mipmap-anydpi-v26/ic_launcher*.xml`, `res/mipmap-*/ic_launcher*.png` — новая иконка.
- `TMessagesProj/build.gradle` — сборка только под arm64.

## Как обновить на новую версию Telegram

1. Добавить апстрим и получить новую версию:
   ```
   git remote add upstream https://github.com/DrKLO/Telegram.git
   git fetch upstream master --depth 1
   ```
2. Создать ветку от нового коммита апстрима и перенести новые файлы `Masha*` (они не конфликтуют, это отдельные классы).
3. Пройти по списку изменённых файлов выше и перенести правки. Смотреть, что именно менялось, удобно так:
   ```
   git diff 21f7d10 HEAD -- <путь к файлу>
   ```
4. Обновить `APP_VERSION_CODE` и `APP_VERSION_NAME` в `gradle.properties`.
5. Собрать, исправить ошибки компиляции (обычно это переименованные методы в новых версиях).
6. Поставить тег `v<версия>` — GitHub Actions соберёт APK и приложит к релизу.

## Стиль тумблеров (MagicOS) — для будущих переносов на новую базу

Что появилось:
- новый файл `ui/Components/EdgeSwitch.java` — единственное место, где задан размер тумблера в ячейке (50 × 32 dp);
- настройка `Вид и приватность → Стиль тумблеров` (MagicOS / как в Telegram), ключ `switchStyleMagic` в `EdgeConfig`;
- `Switch.java` рисует два варианта: 44 × 26 с бегунком Ø 22 (наш) и 31 × 14 с бегунком Ø 20 (как в Telegram).

Что правили в файлах апстрима (только чтобы влез новый размер):
- `ui/Components/Switch.java` — геометрия, блик, тень, белый бегунок в тёмной теме;
- `ui/Cells/TextCell.java` (2 места), `TextCheckCell.java` (2), `TextCheckCell2.java`, `NotificationsCheckCell.java`, `CheckBoxUserCell.java`, `PollCreateCheckCell.java`, `AvailableReactionCell.java`;
- `ui/Components/MultilineTextCheckCell.java`, `PhonebookShareAlert.java`, `ui/SessionBottomSheet.java`, `ui/LiteModeSettingsActivity.java` — только замена чисел в `LayoutHelper.createFrame` на `EdgeSwitch.width()/height()`;
- из `TextCheckCell2` и `NotificationsCheckCell` убран вертикальный разделитель рядом с тумблером.

При обновлении Telegram: если апстрим меняет `Switch.java` — переносим наш участок `onDraw` (ветку `magic`) на новый код; если меняет ячейки — достаточно сохранить вызовы `EdgeSwitch.width()/height()`.

## Официальная личность для входа — для будущих переносов на новую базу

Сервер отвечает `API_ID_PUBLISHED_FLOOD` на новый вход, если клиент представляется «чужим». Поэтому EdgeGram представляется официальным клиентом Telegram, оставаясь отдельным приложением со своим пакетом.

Где это:
- `BuildVars.java` — `APP_ID = 4`, `APP_HASH = 014b35…`, флаг `OFFICIAL_IDENTITY` и константы `OFFICIAL_PACKAGE_ID`, `OFFICIAL_INSTALLER`, `OFFICIAL_APP_VERSION`, `OFFICIAL_CERT_SHA256`;
- `AndroidUtilities.getCertificateSHA256Fingerprint()` — возвращает официальный отпечаток сертификата, он уходит в `params.data`;
- `ConnectionsManager.init(...)` — при `OFFICIAL_IDENTITY` подставляет официальные `installer`, `package_id` и `app_version`.

При обновлении Telegram: проверить, что `native_init` по-прежнему принимает `installer` и `packageId`, и что `initConnection` в `jni/tgnet/ConnectionsManager.cpp` шлёт `params.installer` и `params.package_id`. После мержа обязательно проверить вход в аккаунт с нуля — это единственный надёжный тест.

## Скрытие вкладки «Все»

- `EdgeConfig.hideAllFolder()` — ключ `hideAllFolder`, по умолчанию выключен;
- строка в `EdgeSettingsActivity.fillCustom()` в разделе «Раскладка»;
- `DialogsActivity.updateFilterTabs()` — не добавляет вкладку фильтра по умолчанию, переносит выбранную страницу на первую папку, не применяет stableId-переключение и умеет работать без вкладок, когда папка всего одна.

При обновлении Telegram: это три участка в `updateFilterTabs()` плюс два маленьких помощника `defaultFilterIndex()` и `firstVisibleFilterIndex()`; если апстрим перепишет сборку вкладок — переносим их вместе.
