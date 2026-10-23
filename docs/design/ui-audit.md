# Аудит UI в Java-коде — 2026-10-23

> Разовый срез: где код в `app/src/main/java` меняет вид UI (цвета, шейдеры, видимость, тексты-сообщения). Код не правился.
> Шкала для сверки — [vision.md](vision.md#гамма-температура-связи): HOT `hot_orange` → WARM `warm_yellow` → CHILLY `cold_blue` → COLD `brand_violet` (приглушённый).
> Цвета из `res/values/colors.xml`: hot_orange `#FF8A00`, warm_yellow `#FFE66D`, cold_blue `#4FACFE`, brand_violet `#7B61FF`, neon_pink `#FF4FD8`, brand_blue `#00E5FF`, inactive_gray `#555555`.

## Таблица

| Класс#метод:строка | Что красит / меняет | Значение или ресурс | Заметка |
|---|---|---|---|
| `ConnectionStatusColorHelper#of:12` | цвет статуса HOT (для списка) | `R.color.hot_orange` | совпадает со шкалой |
| `ConnectionStatusColorHelper#of:13` | цвет статуса WARM | `R.color.warm_yellow` | совпадает со шкалой |
| `ConnectionStatusColorHelper#of:14` | цвет статуса CHILLY | `R.color.neon_pink` | **расхождение:** по шкале `cold_blue` |
| `ConnectionStatusColorHelper#of:15` | цвет статуса COLD | `R.color.cold_blue` | **расхождение:** по шкале `brand_violet` (приглушённый). В коде `//TODO: Поправить цвета` |
| `ContactAdapter.ContactViewHolder#bind:60` | `setBackgroundColor` всей строки контакта | цвет из `ConnectionStatusColorHelper.of(status)` | заливает весь элемент сплошным цветом; в vision — кольцо/свечение. Белый текст на `warm_yellow` — низкий контраст. Перекрывает фон из макета `contact_item` |
| `MainActivity#renderStatusCounts:53` | тинт круга HOT | `R.color.hot_orange` | совпадает со шкалой |
| `MainActivity#renderStatusCounts:54` | тинт круга WARM | `R.color.neon_pink` | **расхождение:** по шкале `warm_yellow`; и не равен `ConnectionStatusColorHelper` (там `warm_yellow`) |
| `MainActivity#renderStatusCounts:55` | тинт круга CHILLY | `R.color.brand_violet` | **расхождение:** по шкале `cold_blue`; в хелпере `neon_pink` |
| `MainActivity#renderStatusCounts:56` | тинт круга COLD | `R.color.cold_blue` | **расхождение:** по шкале `brand_violet`; **дубль** соответствия «статус→цвет», вместо вызова `ConnectionStatusColorHelper` |
| `StatusCircleHelper#doCircle:17` | `setBackgroundTintList(ColorStateList.valueOf(...))` у `circleView` | `colorResId` от вызывающего | сам цвет не выбирает, зависит от `MainActivity`; объясняет «белый `status_circle`» из vision.md |
| `StatusCircleHelper#doCircle:25` | текст счётчика | `String.valueOf(count)` | только данные, без анимации счёта (в vision — счёт вверх) |
| `GradientTextHelper#doGradientText:40` | `Paint.setShader` у `TextView` (градиент текста) | `LinearGradient` горизонтальный, `CLAMP`; RADIAL/SWEEP помечены «Unused and unchecked» | ставится через `post()` один раз: при `w==0` молча пропускается, при смене размера/текста не пересчитывается |
| `GradientTextHelper#doGradientTextForButton:54` | градиент текста кнопок | `brand_blue` → `cold_blue` → `inactive_gray` | `inactive_gray #555` на фоне `#090C10` — контраст ~2.6:1 (vision, п.7); кнопочный акцент циан размыт в серый |
| `GradientTextHelper#doGradientTextForLogo:62` | градиент логотипа | `hot_orange` → `neon_pink` → `brand_violet` → `cold_blue` | порядок не совпадает со шкалой (нет `warm_yellow`, есть `neon_pink`); если логотип = «термометр», стоит выстроить HOT→COLD |
| `GradientTextHelper` (закомм.):46 | старая версия градиента логотипа | `hot_orange` → `neon_pink` → `brand_blue` | мёртвый код, кандидат на удаление |
| `MainActivity#onCreate:37` | применяет градиент к `R.id.logo` | `doGradientTextForLogo` | |
| `MainActivity#onCreate:38–41` | применяет градиент к 4 кнопкам меню | `doGradientTextForButton` | 4 одинаковых вызова; кнопки — `TextView` (нет ripple, vision п.5) |
| `OpenFragmentAction#execute:48` | `setVisibility(GONE)` у основного контейнера экрана | `viewToHideId` | ручная смена экранов без переходов и анимаций (vision п.8) |
| `OpenFragmentAction#execute:59` | `setVisibility(VISIBLE)` у контейнера фрагмента | `containerId` | `replace(...)` без `setCustomAnimations` / `MaterialSharedAxis` |
| `FragmentBackAction#execute:31` | `setVisibility(GONE)` у контейнера фрагмента | `containerToHide` | пара к предыдущему; без анимации |
| `FragmentBackAction#execute:35` | `setVisibility(VISIBLE)` у основного экрана | `viewToShow` | |
| `AddContactFragment:47` | Toast об успехе | хардкод `"Contact was successfully created!"` | английский текст в коде, не в `strings.xml`; остальной UI русский |
| `AddContactFragment:55` | Toast об ошибке | текст ошибки валидатора | |
| `WelcomeMessageHelper#setWelcomeMessage:14` | текст приветственной карточки | `R.string.default_welcome_message` | только текст, оформление в макете |
| `AddNoteFragment:106`, `EditNoteFragment` | `setVisibility(GONE)` кнопки удаления, тосты | — | файлы целиком закомментированы, не действуют |

## Чего в коде нет
- `Color.parseColor`, `setTextColor`, программных `Drawable`, `Typeface`, `setTextSize`, `LayoutParams`, `setPadding`/размеров, `animate()`, `Animation`, `Transition`, `overridePendingTransition`, `getWindow()` (статус-бар) — не найдено. Шрифты, размеры и прочее оформление целиком в XML.

## Итог для Планировщика
1. **Две разные карты «статус→цвет»** (`ConnectionStatusColorHelper` и `MainActivity#renderStatusCounts`), и обе расходятся со шкалой vision.md. Нужен один источник (хелпер или атрибуты темы), `MainActivity` должен им пользоваться.
2. Список контактов красит всю строку сплошным цветом статуса — противоречит идее кольца/свечения и даёт плохой контраст на жёлтом.
3. Градиенты: серый `inactive_gray` в кнопках и `neon_pink` в логотипе — вне шкалы; пересчёт градиента при смене размера отсутствует.
4. Переходы между экранами — ручной `setVisibility`, анимаций нет нигде; закрывается фазой 4 (Navigation).
5. Хардкод строки в `AddContactFragment:47`.
