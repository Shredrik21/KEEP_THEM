# Фаза 2 — черновик коммитов

> Коммитит разработчик. Порядок важен: после каждого коммита сборка зелёная.
> `docs/reviews/*.diff` в `.gitignore`; этот файл можно не коммитить.

## 1. Код фазы 2 (без исправления цветов)

```bash
git add app gradle .gitignore
git restore --staged app/src/main/java/com/example/keepthem/frontend/helpers/ConnectionStatusColorHelper.java app/src/main/res/values/colors.xml app/src/test/java/com/example/keepthem/frontend/helpers/ConnectionStatusColorHelperTest.java
```

```
refactor: MVVM и ручной DI для главного экрана и списка контактов

- AppContainer (пакет di) вместо статических полей KEEP_THEM_APP: создаёт БД, ContactRepository, use case и ViewModelFactory
- ContactDao.observeAll() и ContactRepository.observeAll() на LiveData
- MainViewModel: счётчики по ConnectionStatus из БД вместо 15/16/13/1
- ContactsViewModel и ContactAdapter на ListAdapter/DiffUtil
- CreateContactAction заменён на usecase/contact/CreateContactUseCase, ContactInputValidator переехал туда же (ADR-10)
- main-executor репозитория приходит из AppContainer, конструктор с Handler удалён (ADR-11)
- StatusCircleHelper.doCircle принимает статус и берёт цвет из ConnectionStatusColorHelper
- тесты: MainViewModelTest, ContactsViewModelTest, CreateContactUseCaseTest, observeAll в ContactRepositoryTest; общие фейки в testutil
- зависимость arch.core:core-testing, unitTests.returnDefaultValues
- .gitignore: docs/reviews/*.diff
```

## 2. Исправление цветов статусов

```bash
git add app/src/main/java/com/example/keepthem/frontend/helpers/ConnectionStatusColorHelper.java app/src/main/res/values/colors.xml app/src/test/java/com/example/keepthem/frontend/helpers/ConnectionStatusColorHelperTest.java
```

```
fix: единая шкала цветов статусов по design/tokens.md

- ConnectionStatusColorHelper: WARM neon_pink, CHILLY brand_violet (было warm_yellow и neon_pink)
- helper — единственная карта «статус → цвет»: список контактов и кружки главного экрана берут цвет только из него
- удалён неиспользуемый цвет warm_yellow
- ConnectionStatusColorHelperTest сторожит шкалу (51 тест)
```

## 3. Форматирование Java на 4 пробела

```bash
git add .editorconfig .claude/settings.json
```

```
chore: 4 пробела для Java в проекте

- .claude/settings.json: GJF_AOSP=1, хук google-java-format форматирует в стиле AOSP (4 пробела)
- .editorconfig: indent_size=4 для *.java
```

## 4. Документация

```bash
git add docs CLAUDE.md .claude/commands/sync-docs.md
```

```
docs: фаза 2 — карточки di и usecase, ADR-10/11, реестр UI, перевод спецификации

- новые карточки modules/di.md, modules/usecase.md; сверены карточки app, repository, actions, contact-data, helpers, screen-main, screen-contacts, screen-add-contact
- MODULES, DATA_MODEL, LIBRARIES, ARCHITECTURE, DECISIONS (ADR-10, ADR-11)
- docs/design: реестр UI-решений фазы 2, токены и аудит покраски UI (Дизайнер)
- роли потоков и перевод документов для агентов на английский (Библиотекарь)
```

В `git add docs` попадают и правки других потоков: Библиотекаря (перевод, STATUS, фазы, шаблоны) и Дизайнера (`docs/design/`). Если их нужно коммитить отдельно, разбейте коммит 4.
