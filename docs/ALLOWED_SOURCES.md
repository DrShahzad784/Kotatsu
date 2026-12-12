# Allowed manga sources

**This build of the app exposes only the sources listed here.** All other parsers shipped in the
parsers library are ignored by the app. Do not "restore" or re-enable sources that are not on this
list.

This file is the record for future sessions and contributors. The code that enforces it is
`app/src/main/kotlin/org/koitharu/kotatsu/core/model/AllowedSources.kt`.

## Rule

- The only sources that may appear in the catalog, search, suggestions, welcome setup, or any other
  source list are the parser keys in `AllowedSources.names`.
- The parsers repository (`kotatsu-parsers-redo`) is **not to be modified for source filtering**. All
  filtering happens in the Kotatsu app repository. Parser code is changed only to repair a requested
  source (for example Lua Comic below), never to enable or hide sources.
- If you need to add a source, add it to **both** `AllowedSources.names` and the table below in the
  same change. If a source is removed, remove it from both.

## How to add a source

1. In the parsers repo, find its `@MangaSourceParser("KEY", "Title", "locale", ...)`
   annotation. Use the `KEY`, not the displayed title.
2. Add the `KEY` to `AllowedSources.names` in
   `app/src/main/kotlin/org/koitharu/kotatsu/core/model/AllowedSources.kt` (keep the list sorted).
3. Add or update a row in the table below with the name you use for it and the parser key.
4. Do not edit the parsers repo to enable or hide a source. Change parser code only when a
   requested source is broken and the repair cannot live in the app; bump the `parsers` version
   afterwards.
5. Do not enable whole families of sources ("all Webtoons locales", "all Asura variants") unless
   they are explicitly listed here.

## Current sources

The 32 names below are the requested list, in the original order, plus Lua Comic, AquaManga, Mist Scans, and Toonkotsu.

| # | Source | Parser key(s) | Notes |
|---:|---|---|---|
| 1 | Asura Scans | `ASURASCANS` | "AsuraComic" (asurascans.com); `ASURASCANSGG` removed as broken |
| 2 | Flame Comics | `FLAMECOMICS` | |
| 3 | Vortex Scans | `VORTEXSCANS` | |
| 4 | Webtoons.com | `WEBTOONS_EN` | English only; other locales intentionally excluded |
| 5 | Qi Scans | `QISCANS` | |
| 6 | Lagoon Scans | `LAGOONSCANS` | |
| 7 | Drake Scans | `DRAKESCANS` | Shown as "DrakeComic" |
| 8 | Hive Scans | `HIVECOMIC`, `VOIDSCANS` | Both candidates: "HiveComic" and "HiveToon" |
| 9 | Manga Demon | — | **Unavailable**: no parser exists in the library |
| 10 | Mangabat | `HMANGABAT` | Shown as "MangaBat" |
| 11 | MangaDex | `MANGADEX` | |
| 12 | Mangahere | `MANGAHERE` | |
| 13 | MangaK | `MANGAKIO` | mangak.io |
| 14 | Mangakakalot | `MANGAKAKALOTTV` | Mangakakalot.tv; `MANGAKAKALOT` (.gg) removed as broken |
| 15 | MangaKatana | `MANGAKATANA` | |
| 16 | Manganato | `MANGANATO` | |
| 17 | Mangataro | `MANGATARO` | |
| 18 | Mangatop | `MANGATOP` | mangatop.org |
| 19 | ManhuaTop | `TOPMANHUA` | |
| 20 | ManhwaTop | `MANHWATOP` | |
| 21 | Read Comics online | `READCOMICONLINE`, `READCOMICSONLINE` | Both the .li and .ru parsers |
| 21 | Top Manhua | `TOPMANHUA` | Same parser as ManhuaTop — one key, not two |
| 22 | Weeb Central | `WEEBCENTRAL` | |
| 23 | Digital Comic Museum | — | **Unavailable**: no parser exists in the library |
| 24 | Comick | `COMICK_FUN` | Shown as "ComicK" |
| 25 | Comix | `COMIX` | |
| 26 | Comic Asura | — | **Unavailable**: the `ASURASCANSGG` parser was removed as broken; Asura Scans is covered by row 1 |
| 27 | Atsumaru | — | **Unavailable**: no parser exists in the library |
| 28 | Manhwa18.net | `MANHWA18` | Other Manhwa18 domains intentionally excluded |
| 29 | Lua Comic | `LUACOMIC_COM` | luacomic.org; added later on request. Some chapters are paywalled, so only free chapters are readable |
| 30 | AquaManga | `AQUAMANGA` | aquamanga.io; added later on request (the old aquareader.org domain returns 410) |
| 31 | Mist Scans | `MISTSCANS` | mistscans.org; added later on request. The site answers with a Cloudflare challenge, so it has to be cleared once through the app's captcha screen before the source can load. Some chapters are coin-locked and are not listed |
| 32 | Toonkotsu | `TOONKOTSU` | toonkotsu.com; added later on request. The site answers with a Cloudflare challenge, so it has to be cleared once through the app's captcha screen before the source can load |

Total: **30 parser keys** are enabled (33 names, minus 4 unavailable and 1 duplicate,
plus the extra Hive and Read Comics variants chosen explicitly).

## Where the filter is applied

- `AllowedSources.kt` — the list itself.
- `MangaSourcesRepository.allMangaSources` — only allowed, non-broken sources are known to the app;
  this drives catalog, search, suggestions, counts, and setup.
- `MangaSourcesRepository.toMangaSourceOrNull()` — stale DB rows for removed sources are ignored.
- `MangaSource(String)` in `core/model/MangaSource.kt` — names from links, favorites, and history that
  are not allowed resolve to `UnknownMangaSource`.
- `MangaRepository.Factory.createRepository()` — removed sources never get a parser instance, even if
  referenced by old data.

The parsers library dependency still contains all parsers; the app simply does not discover or
instantiate the disallowed ones. This keeps source filtering in the app even though the parser
repository was repaired once for Lua Comic.
