# Архитектура

> Отвечает на вопрос «кто кого вызывает». Раздел «Сейчас» описывает код как есть, «Цель» — куда идём. После каждой архитектурной фазы (2, 3, 4, 8) переносим готовое из «Цели» в «Сейчас».

## Сейчас (2026-10-23)

- Несколько Activity; фрагменты показываются и прячутся вручную по id.
- UI вызывает `Action`-классы (`ActionBinder` вешает их на кнопки).
- `ContactRepository` работает через single-thread executor и колбэки.
- `KEEP_THEM_APP` (Application) хранит БД в статических полях.

### Граф модулей

Дублирует колонку «Зависит от» в `MODULES.md`; перерисовывается только в архитектурных фазах (2, 3, 4, 8).

```
activity_main ─► actions ─► KEEP_THEM_APP ─► repository ─► contact/data ─► contact/domain
     ├─► activity_add_contact ─► actions          └─► database ─► contact/data
     ├─► activity_contacts ─► helpers ─► contact/domain
     └─► activity_settings, activity_statistics
notes (entities + frontend/notes) — ни к чему не подключены
```

## Цель

```
UI (Fragments + Adapters, только отрисовка)
   │ observe
ViewModels → LiveData<UiState>
   │ call
Use cases (CreateContact, LogInteraction, …)
   │
Domain models (Contact, Interaction, Note, ConnectionStatus) — неизменяемые
   │
Repositories (чтение: LiveData из DAO, запись: executor)
   │
Room v3 (DAO · Entity · Mapper · Migration)

AppContainer (в Application) создаёт и раздаёт: db, executor, repos, use cases, VM Factory
ReminderWorker (WorkManager) → уведомление
:telegram → MessengerActivitySource → LogInteractionUseCase
```

Навигация: одна `MainActivity` + `nav_graph.xml` (Main / Contacts / AddContact / ContactDetail / Statistics / Settings).

## Правила зависимостей между слоями

| Слой | Может зависеть от | Не может зависеть от |
|---|---|---|
| UI | ViewModel, domain | repository, data, Room |
| ViewModel | use cases, domain | Android View, data |
| Use case | repository, domain | UI, ViewModel |
| Domain | ничего (чистая Java) | Android, Room |
| Repository / data | domain, Room | UI, ViewModel |

## Соглашения

- Доменные модели неизменяемые: final-поля, проверка в конструкторе, static `create(...)`, неизменяемые списки.
- Ошибки валидации — через `Listener.onFailed(String)`; логирование `Log.w/e` с `TAG` класса.
- Время (`now`) передаётся снаружи, чтобы расчёт статуса был тестируемым.
- Тесты: JUnit4 в `app/src/test/java/com/example/keepthem/`, на устройстве — `androidTest`.

## Команды

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest   # телефон через adb
./gradlew :app:lintDebug
```
