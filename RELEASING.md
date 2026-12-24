# Выпуск релиза EdgeGram

Актуальный порядок описан в [docs/RELEASE.md](docs/RELEASE.md).

Коротко: версия в `gradle.properties` → новая запись первой в `docs/release-notes.json` →
`python Tools/sync_release_notes.py` → коммит и тег → CI собирает APK, публикует Release и обновляет `latest.json`.
