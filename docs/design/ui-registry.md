# Реестр UI-решений

> Сюда любой исполнитель заносит решение, которое видно в UI: цвет, шрифт, размер, отступ, анимация, переход, где и чем красится View.
> Заносить в том же шаге, что и правку кода (как карточки модулей). Дизайнер сверяет реестр с кодом и переносит устоявшееся в [tokens.md](tokens.md).

## Формат строки
`Дата | Где (класс / ресурс) | Что видно | Значение | Кто | Почему`

- **Где** — класс и метод либо ресурс: `MainActivity#onCreate`, `drawable/button_primary.xml`, `ConnectionStatusColorHelper`.
- **Значение** — конкретика: имя ресурса и hex, sp/dp, мс.
- **Кто** — «разработчик» или название треда/фазы исполнителя.
- Новое решение меняет старое → старую строку зачеркнуть `~~…~~`, добавить новую.

## Реестр

| Дата | Где | Что видно | Значение | Кто | Почему |
|---|---|---|---|---|---|
| до 2026-10-23 | `MainActivity#onCreate` → `StatusCircleHelper.doCircle` | кружки статусов на главной | HOT hot_orange `#FF8A00`, WARM neon_pink `#FF4FD8`, CHILLY brand_violet `#7B61FF`, COLD cold_blue `#4FACFE` | разработчик | шкала выбрана ради красоты |
| до 2026-10-23 | `GradientTextHelper#doGradientTextForLogo` | логотип | линейный градиент hot_orange → neon_pink → brand_violet → cold_blue | разработчик | логотип = шкала температуры |
| до 2026-10-23 | `GradientTextHelper#doGradientTextForButton` | текст кнопки «Контакты» | brand_blue → cold_blue → inactive_gray | разработчик | |
| ~~до 2026-10-23~~ | ~~`ConnectionStatusColorHelper` → `ContactAdapter`~~ | ~~фон строки контакта~~ | ~~HOT hot_orange, WARM **warm_yellow**, CHILLY **neon_pink**, COLD cold_blue~~ | ~~разработчик~~ | ~~⚠ расходится со шкалой главной, решить~~ |
| до 2026-10-23 | `values/colors.xml`, `drawable/*` | фон, кнопки, карточки | фон `#090C10`, кнопка `#151A22` + обводка brand_blue 1dp, нажатие cold_blue | разработчик | тема «неоновая ночь» |
| 2026-10-23 | `MainActivity#renderStatusCounts` → `StatusCircleHelper.doCircle` | число в кружках статусов на главной | количество контактов в статусе из БД (`MainViewModel` → `StatusCounts`), до первых данных `0`; цвета кружков прежние (строка выше) | Фаза 2: MVVM и DI | вместо захардкоженных 15/16/13/1 |
| ~~2026-10-23~~ | ~~`ContactAdapter` (`ListAdapter` + `DiffUtil`) → `ConnectionStatusColorHelper`~~ | ~~фон строки контакта в списке~~ | ~~цвета без изменений: HOT hot_orange `#FF8A00`, WARM warm_yellow `#FFE66D`, CHILLY neon_pink `#FF4FD8`, COLD cold_blue `#4FACFE`; статус берётся из `ContactListItem` (считается в `ContactsViewModel` при одном `now`)~~ | ~~Фаза 2: MVVM и DI~~ | ~~список стал реальным; ⚠ расхождение со шкалой главной не решалось (вне объёма)~~ |
| 2026-10-23 | `ConnectionStatusColorHelper.of` → `ContactAdapter` и `StatusCircleHelper.doCircle` | ~~фон строки контакта~~ (см. строку фазы 2.5) и кружки статусов на главной | одна шкала по [tokens.md](tokens.md): HOT hot_orange `#FF8A00`, WARM neon_pink `#FF4FD8`, CHILLY brand_violet `#7B61FF`, COLD cold_blue `#4FACFE`; `MainActivity` больше не держит свою карту; `warm_yellow` удалён из `colors.xml` (нигде не использовался) | Фаза 2: MVVM и DI | решение разработчика: шкала оранжевый → розовый → фиолетовый → синий; единственный источник цвета статуса — правило tokens.md; тест `ConnectionStatusColorHelperTest`. Заливка строки списка осталась (акцент вместо заливки — отдельная задача) |
| 2026-10-23 | `ContactAdapter` / `RecyclerView` в `ContactsActivity` | появление, удаление, перекраска строк | стандартный `DefaultItemAnimator` RecyclerView: `DiffUtil` даёт точечные insert/remove/change вместо полной перерисовки | Фаза 2: MVVM и DI | побочный эффект `ListAdapter`, свой аниматор не задавался |
| 2026-10-23 | `layout/contact_item.xml` (`contact_status_accent`) → `ContactAdapter.ContactViewHolder#bind` | статус контакта в списке | полоска 4dp на всю высоту строки слева, цвет из `ConnectionStatusColorHelper.of` (шкала [tokens.md](tokens.md)); строка без заливки — фон экрана `background` `#090C10`, имя `primary_text` `#FFFFFF` 18sp bold, отступы имени 16dp, ripple `selectableItemBackground` | Фаза 2.5: UI-чистка списка | правило tokens.md «цвет статуса — акцент, а не заливка»; из вариантов tokens.md выбрана полоска 4dp (Дизайнер может заменить на кружок/кольцо) |
| 2026-10-23 | `res/font`, `values/preloaded_fonts.xml` | — (шрифт нигде не применялся) | Codystar (`font/codystar_light.xml`) удалён; в предзагрузке остался только Contrail One | Фаза 2.5: UI-чистка списка | решение разработчика, tokens.md «Codystar удалить» |
| 2026-10-23 | `AddContactFragment#onCreated`, `values/strings.xml` | тост после сохранения контакта | `R.string.contact_created_message` = «Контакт добавлен» вместо хардкода «Contact was successfully created!» | Фаза 2.5: UI-чистка списка | весь UI на русском; строки только в `strings.xml` |
| 2026-10-24 | `ContactsFragment` (`layout/fragment_contacts.xml`, бывший `activity_contacts.xml`), временно внутри `ContactsActivity` | экран «Контакты» | вид не изменился: та же разметка, полоска статуса и анимации `RecyclerView`; корневой id `contacts_activity_underlay` → `contacts_fragment_underlay` | Фаза 4, кусок A | экран станет страницей `ViewPager2` в куске C |
| 2026-10-24 | `layout/fragment_statistics.xml`, `layout/fragment_settings.xml`, `values/strings.xml` | заглушки экранов Статистики и Настроек | текст по центру 24sp: «Это экран Статистики» (`statistics_stub_message`) и «Это экран Настроек» (`settings_stub_message`); раньше Статистика ошибочно показывала «Это экран Настроек» хардкодом, а Настройки были пустыми | Фаза 4b: экраны во фрагментах | страницы различимы при проверке свайпов в куске C; строки только в `strings.xml` |
| 2026-10-24 | `PagerFragment`, `nav_graph.xml`, `layout/fragment_home.xml`, `activity_main.xml` | вся навигация | страницы листаются свайпом: Главная → Контакты → Статистика → Настройки; кнопки меню листают на страницу; «Добавить контакт» открывается на весь экран поверх страниц (фон хоста `@color/background`), «Назад» закрывает его; «Назад» не на Главной → Главная, на Главной → выход; вид Главной не изменился | Фаза 4C | ADR-7, ADR-16 |
