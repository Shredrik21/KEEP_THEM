# Заметки (backend/entities + frontend/notes)

**Пакеты:** `backend/entities/`, `frontend/notes/` (от `app/src/main/java/com/example/keepthem/`)
**Назначение:** заметки с датой напоминания.
**Файлы:** `backend/entities/Note`, `NoteDao`; `frontend/notes/NoteAdapter`, `ui/AddNoteFragment`, `ui/EditNoteFragment`.
**Зависимости:** Room; `NoteAdapter` → `Note`.
**Проблемы:** `Note` не в `@Database`, таблица не создаётся, нет `contact_id`; оба фрагмента закомментированы целиком и не соберутся (нет нужных методов и конструктора репозитория, БД с главного потока); `NoteAdapter` нигде не используется, слушатель не доходит до созданных holder'ов.
**Планы:** фаза 3 — `backend/note` с `contact_id`; фаза 5c — CRUD заметок заново.
**Сверено с кодом:** 2026-10-23, фаза 0b (после чистки рефакторинга). Статус — в [MODULES.md](../MODULES.md).
