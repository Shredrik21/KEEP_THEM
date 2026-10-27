# Worst-case catalog (Android, RU + EN)

Pick what applies to the fields on screen. Every value is something a real user produces.

## Names and text

| Case | Values | Breaks |
|---|---|---|
| Long full name | «Александра Вишневская-Ковальчик», «Мария-Антуанетта Константинопольская», "Bartholomew Fitzgerald-Montgomery III" | row width, ellipsize, avatar squash |
| One letter / very short | «Я», «Ян», "Jo" | initials, alignment, centred layouts that look empty |
| Single long word | «Достопримечательность», «Высокопревосходительство», an email `bartholomew.fitzgerald@northwind-holdings.example.com` | no break opportunity, overflow |
| Emoji and symbols | «🐱», «Мама ❤️», «👨‍👩‍👧 Семья», «Вася (работа)» | initials from a surrogate pair/ZWJ sequence, sorting, line height |
| Mixed scripts | «Lena Петрова», «李雷», «محمد» | font fallback, RTL embedding, sorting |
| Diacritics and tall glyphs | «Ёжиков Ёрш», "Nguyễn Thị Ánh" | clipping with tight line height |
| Leading/trailing spaces, double spaces | « Анна », «Анна  Ли» | alignment, initials, duplicates |
| Duplicates | two «Анна» | identical rows, wrong item opened |
| Missing optional | no note, no channel, no avatar, no phone | empty lines, «null», placeholder dashes |
| Multiline note | 5 lines, 2000 characters, a pasted URL | card height, clamp, preview |

## Numbers and counts (plurals)

- Russian forms: **one** (1, 21, 101), **few** (2–4, 22–24), **many** (0, 5–20, 11–14, 25–30, 111). Sweep: 0, 1, 2, 4, 5, 11, 12, 14, 21, 22, 25, 101, 111.
- Large: 999, 1 000, 12 345, 1 000 000 (grouping, width of badges and counters).
- Zero everywhere: a dashboard with all counters 0 (does it look broken or welcoming?).
- Negative / overflow: days overdue −3, percent 0% and 100% and 150%.

## Time

- Today, yesterday, exactly N days ago where N is the limit, limit − 1, limit + 1.
- Very old: 3 years ago; very new: 1 minute ago; in the future (clock skew, imported data).
- Midnight and DST boundaries; device time zone changes; 12/24h setting.

## Collections

- 0 items (first run), 1 item, exactly a screenful, screenful + 1 (scroll appears), 500–1000 items.
- All items in one category/status; none in a category (empty sections, empty chart segments).
- All items equal on the sort key (tie order stable?).

## Media

- No avatar, broken image URI, very wide or very tall image, transparent PNG on dark background.

## Environment and conditions

- Font scale 1.3 / 2.0; display size largest; ~320dp width; landscape.
- Dark and light theme; RTL.
- No network, slow network, airplane mode mid-action.
- Permission denied (notifications, contacts), permission revoked later.
- Process death and restore (Developer options → Don't keep activities): typed input, scroll position, open sheet.
- Rotation / fold while a dialog or sheet is open.
- Remove animations on; animator scale 5× (for timing issues).

## Input

- Paste 1000 characters into a name field; paste text with newlines into a single-line field.
- Only spaces; emoji-only; numbers in a name; a name that equals an existing one.
- Keyboard covering the field; Done/Next actions; back while the keyboard is open.
