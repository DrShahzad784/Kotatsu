# Project history and handoff notes

This file is the long-term memory for the Kotatsu-Undo fork. Read it before making
release, signing, or source-list changes. Update it at the end of any session that
changes the build, signing, release process, or source policy.

**Last updated:** 2026-12-09

## Repository identity

| Item | Value |
|---|---|
| Project | Kotatsu-Undo (community fork of Kotatsu) |
| Repository | <https://github.com/DrShahzad784/Kotatsu> |
| Default working branch | `devel` |
| Release package | `org.koitharu.kotatsu.fork` |
| Debug package | `org.koitharu.kotatsu.debug` |
| Nightly package | `org.koitharu.kotatsu.nightly` |
| Current version | `9.4.7` (`versionCode 1038`) |
| Min / target SDK | 23 / 36 |
| Latest release | <https://github.com/DrShahzad784/Kotatsu/releases/tag/v9.4.7-fork> |

Kotatsu-Undo installs alongside official Kotatsu because of the `.fork` package suffix.
Release builds are sideloaded; the app is not published on Google Play.

## What this fork changes

1. **Curated source list.** Only the parser keys in
   [`AllowedSources.kt`](../app/src/main/kotlin/org/koitharu/kotatsu/core/model/AllowedSources.kt)
   are exposed. The canonical list and the procedure for adding a source are in
   [`docs/ALLOWED_SOURCES.md`](ALLOWED_SOURCES.md).
2. **Source filtering lives in the app.** All filtering is done in this repository. The parser
   repository is changed only to repair a requested source (the Lua Comic repair and the
   AquaManga domain update), never to enable or hide sources.
3. **README cleanup.** Original community/site/Discord/Telegram/Weblate links were removed.
   The F-Droid sideloading policy link was deliberately kept for possible future F-Droid use.
4. **Permanent release signing.** Release APKs are signed by a dedicated key held in GitHub
   Actions secrets, not by a throwaway debug key.
5. **Tag-driven releases.** Pushing a `v*` tag builds, signs, checksums, and publishes the
   APKs through GitHub Actions.

## Source policy snapshot

- The app exposes **29 parser keys** for the **32 requested source names** (the original 28 plus
  Lua Comic, AquaManga, Mist Scans, and Toonkotsu).
- Four requested sources are unavailable because the parser library has no working parser for
  them: **Manga Demon**, **Digital Comic Museum**, **Atsumaru**, and **Comic Asura**.
- The broken `ASURASCANSGG` (AsuraScansGg) and `MANGAKAKALOT` (Mangakakalot.gg) parsers were
  removed from the allowed list; their working counterparts `ASURASCANS` (AsuraComic) and
  `MANGAKAKALOTTV` (Mangakakalot.tv) remain.
- Lua Comic (`LUACOMIC_COM`) required a parser repair in the fork: upstream marked it broken at
  the dead `luacomic.com`; the fork's parser now uses `luacomic.org` and is included in
  `28d5a24f`.
- AquaManga (`AQUAMANGA`) was added on request. Its old `aquareader.org` domain returns HTTP 410;
  the fork's parser now uses `aquamanga.io` (`a6754ed5`).
- Mist Scans (`MISTSCANS`, mistscans.org) was added on request. Every plain request to the site gets
  Cloudflare's challenge page, so the parser enables `ConfigKey.InterceptCloudflare` and the source loads
  only after the challenge has been cleared once through the app's captcha screen. Coin-locked chapters
  return no pages and the parser leaves them out. Parser tests cannot cover this source from CI: the
  challenge page fails them before any parsing happens, which the parsers repo already documents as the
  expected red for Cloudflare-protected sites.
- Toonkotsu (`TOONKOTSU`, toonkotsu.com) was added on request. The site rebuilt its pages: the old
  `/title/` links and `/cdn/v1` API return 404, so the parser now reads `/manga/` pages, the Next.js
  flight data for the full chapter list, and `img.toonkotsu.com/api/page` for pages. The site is
  behind a Cloudflare challenge, cleared once through the app's captcha screen. Parser commit
  `ca36b52d` on branch `fix/toonkotsu`.
- Some source names map to more than one parser key (for example Hive and Read Comics). Those
  variants are intentional and documented in
  [`docs/ALLOWED_SOURCES.md`](ALLOWED_SOURCES.md).
- Adding or removing a source requires editing **both** `AllowedSources.kt` and the table
  in `docs/ALLOWED_SOURCES.md` in the same change.

Do not duplicate the full source table here. `docs/ALLOWED_SOURCES.md` is the source of
truth, and the code list must match it.

## Signing history and the 9.4.2 incident

The early `9.4.2` APKs were signed with Android's local **debug keystore**. That key
existed only on the build machine. When the operating system was reinstalled, the key was
lost.

Android refuses to install an update signed by a different certificate. The result was:

```text
App not installed as package conflicts with an existing package
```

The old and new APKs had the same package (`org.koitharu.kotatsu.fork`) and the same
version code (`1033`), but different signing certificates:

| Build | Certificate SHA-256 |
|---|---|
| Old debug-signed `9.4.2` | `a51eda7b8506a0b7dd00dfc4577f5cdd4feb29b77f6e446f85ddd75c3ee8e5cd` |
| New release-signed `9.4.3` | `47f1674a521565ebd09271192cbb7a26878e756f7860d4d33a13dc45e04abc75` |

A debug keystore must never be used for distributed releases again.

### Permanent fix

- A dedicated release keystore was generated and stored in **GitHub Actions secrets**.
- The keystore and passwords are also kept locally outside the repository for backup.
- Local and CI builds read signing material from `keystore.properties` or the `RELEASE_*`
  environment variables.
- Release builds fail if signing is not configured.
- The `Release` workflow builds and signs tagged releases, so a developer machine and its
  debug keystore are no longer part of the release path.

**Never commit the keystore or passwords.** A public signing key would let anyone publish
a malicious update that Android accepts as genuine.

## Current signing material

| Item | Value |
|---|---|
| Key alias | `kotatsu-undo` |
| Key algorithm | RSA 4096-bit |
| Validity | 10,000 days |
| Certificate SHA-1 | `7E:35:49:F2:A1:8D:F2:1D:8F:54:EF:B4:B5:BD:BE:28:CC:A1:4E:9C` |
| Certificate SHA-256 | `47:F1:67:4A:52:15:65:EB:D0:92:71:19:2C:BB:7A:26:87:8E:75:6F:78:60:D4:D3:3A:13:DC:45:E0:4A:BC:75` |

Local backup locations (outside the repository):

- `/home/shahzad/Desktop/Folder/Kotatsu/.signing/kotatsu-undo-release.jks`
- `/home/shahzad/Desktop/Folder/Kotatsu/.signing/keystore-password.txt`

Repository-side configuration:

- `keystore.properties` (gitignored)
- `keystore.properties.example` (committed template)

GitHub Actions repository secrets:

| Secret | Purpose |
|---|---|
| `RELEASE_KEYSTORE_BASE64` | Base64-encoded `.jks` file |
| `RELEASE_STORE_PASSWORD` | Keystore password |
| `RELEASE_KEY_ALIAS` | `kotatsu-undo` |
| `RELEASE_KEY_PASSWORD` | Key password |

GitHub secrets are write-only. Back up the local `.jks` and password file somewhere that
survives an OS reinstall, such as a password manager or encrypted cloud storage.

## Release history

| Release/tag | Date | Signing | Status | Notes |
|---|---|---|---|---|
| `9.4.2` | 2026-11-24 | Debug key | Pre-release, superseded | Original APKs |
| `v9.4.2-fork` | 2026-12-05 | Debug key | Superseded | Re-release with custom sources; old app must be uninstalled once |
| `v9.4.3-fork` | 2026-12-05 | Permanent release key | Superseded | First CI-built, permanently signed release; version code `1034` |
| `v9.4.4-fork` | 2026-12-06 | Permanent release key | Superseded | Adds Lua Comic, updates AsuraComic, removes broken AsuraScansGg/Mangakakalot.gg; version code `1035` |
| `v9.4.5-fork` | 2026-12-07 | Permanent release key | Superseded | Adds AquaManga on `aquamanga.io`; version code `1036` |
| `v9.4.6-fork` | 2026-12-07 | Permanent release key | Superseded | Adds Mist Scans on `mistscans.org`; parsers `351a59fe`; version code `1037` |
| `v9.4.7-fork` | 2026-12-09 | Permanent release key | **Latest** | Adds Toonkotsu on `toonkotsu.com` with a repaired parser; parsers `ca36b52d…`; version code `1038` |

`v9.4.3-fork` contains five APKs plus `SHA256SUMS.txt`:

- `Kotatsu-Undo-9.4.3-fork-universal.apk` — recommended for most devices
- `Kotatsu-Undo-9.4.3-fork-arm64-v8a.apk`
- `Kotatsu-Undo-9.4.3-fork-armeabi-v7a.apk`
- `Kotatsu-Undo-9.4.3-fork-x86_64.apk`
- `Kotatsu-Undo-9.4.3-fork-x86.apk`

Universal APK SHA-256:

```text
21c88664937f90d0c576757587018e075b62b6b72e5e7e07cf721d9f6946a257
```

The tag `v9.4.3-fork` points to commit `74cdaba51`, which is the code that produced the
published APKs. Documentation-only commits may exist later on `devel`; do not move the
tag or rebuild a published release just to include documentation.

### 9.4.4 release

`9.4.4` (`versionCode 1035`) was published on 2026-12-06 by the tag-driven Release
workflow from tag `v9.4.4-fork` (commit `dfb2fb8c5`). It carries the same five-APK
split layout and the permanent `47f1…` signature, so it updates `9.4.3` in place.

Release page:
<https://github.com/DrShahzad784/Kotatsu/releases/tag/v9.4.4-fork>

Published universal APK SHA-256:

```text
0937e9d6cfb919404bb71c50e86c099c2a28576254891c9ecfe725ed1ec3daaa
```

A local pre-release build was made first; its checksums differed because CI rebuilt
the APKs, so only the published checksums above are authoritative. The folder
`/home/shahzad/Desktop/Folder/Kotatsu/Kotatsu-Undo-9.4.4-fork/` was refreshed with
the exact published assets and their `SHA256SUMS.txt`.

### 9.4.5 release

`9.4.5` (`versionCode 1036`) was published on 2026-12-07 by the tag-driven Release
workflow from tag `v9.4.5-fork` (commit `a362a04cd`). It adds AquaManga
(`AQUAMANGA`) on `aquamanga.io`, ships parser artifact `a6754ed5`, and uses the same
five-APK split layout and permanent `47f1…` signature, so it updates `9.4.4` in place.

Release page:
<https://github.com/DrShahzad784/Kotatsu/releases/tag/v9.4.5-fork>

Published APK SHA-256 checksums (from the release `SHA256SUMS.txt`):

```text
161e9a4d6ad483b09dfe13c3ee5eb3ef5a343a6c566118c931dde64dd40c9226  Kotatsu-Undo-9.4.5-fork-arm64-v8a.apk
504dd9254aca62e892ee0914087602ee17361096edd4ac8043436fd104797f96  Kotatsu-Undo-9.4.5-fork-armeabi-v7a.apk
0017fb2db0c2a542335c1d924e56c2596cb90a895531fb932dea355421a29237  Kotatsu-Undo-9.4.5-fork-universal.apk
483479ead057b76f5243c816c03bd10343219313c4d6e3d694aaf1302f1df5ea  Kotatsu-Undo-9.4.5-fork-x86.apk
f471af32783e1ccebc60e243567b37f29fe4190841deec6c8ee6304f531bbd48  Kotatsu-Undo-9.4.5-fork-x86_64.apk
```

As with `9.4.4`, a local pre-release build was made first and its checksums differed
because CI rebuilt the APKs; only the published checksums above are authoritative. The
folder `/home/shahzad/Desktop/Folder/Kotatsu/Kotatsu-Undo-9.4.5-fork/` holds the exact
published assets and their `SHA256SUMS.txt`.

### 9.4.6 release

`9.4.6` (`versionCode 1037`) was published on 2026-12-07 by the tag-driven Release workflow
from tag `v9.4.6-fork` (commit `d9768f6cf`). It adds Mist Scans (`MISTSCANS`) on `mistscans.org`
and ships parser artifact `351a59fe` (the parsers repository's `mist-scans` branch commit), so the
`MISTSCANS` entry is live instead of inert. Source-specific behaviour: the site is behind a
Cloudflare challenge (cleared through the app's captcha screen), coin-locked chapters are
skipped, and the site's browse filter returns a fixed 40-series page that ignores paging,
so `getListPage` returns nothing for page > 1.

Release page:
<https://github.com/DrShahzad784/Kotatsu/releases/tag/v9.4.6-fork>

Published APK SHA-256 checksums (from the release `SHA256SUMS.txt`):

```text
f312e6b9ebee5b0afb76516f06e1bb141b8fc42938ab76b8e7323ec45f16ab45  Kotatsu-Undo-9.4.6-fork-arm64-v8a.apk
2d89640a2e04f3246e748253445b61c9a07c81eca9281f43d9c03f85d3d7a6e6  Kotatsu-Undo-9.4.6-fork-armeabi-v7a.apk
cfd26359c670597b7f7eed644a1778465214582be04cf37d595b921d9ff931cd  Kotatsu-Undo-9.4.6-fork-universal.apk
941f600d3e97635c145b8496d12ac4f26352346d1c7503045f36065cbeca5111  Kotatsu-Undo-9.4.6-fork-x86.apk
cbf96f0d866630b3b86d995d31a59af59d31c1fbc76060fcd732af7a24d8d048  Kotatsu-Undo-9.4.6-fork-x86_64.apk
```

All five downloaded assets passed `sha256sum -c SHA256SUMS.txt`; the universal APK reports
`versionCode 1037` / `versionName 9.4.6`, is signed by `47f1674a…abc75`, and its `classes.dex`
contains `MISTSCANS`. The folder
`/home/shahzad/Desktop/Folder/Kotatsu/Kotatsu-Undo-9.4.6-fork/` holds the exact published
assets and their `SHA256SUMS.txt`.

### 9.4.7 release

`9.4.7` (`versionCode 1038`) was published on 2026-12-09 by the tag-driven Release workflow
from tag `v9.4.7-fork` (commit `d69ebf15f`). It adds Toonkotsu (`TOONKOTSU`) on `toonkotsu.com`
with a repaired parser, ships parser artifact `ca36b52d…`, and keeps the five-APK split layout
and permanent `47f1…` signature, so it updates `9.4.6` in place.

The parser rewrite is on branch `fix/toonkotsu` of the parsers repository: the site moved from
`/title/` and the `/cdn/v1` API to `/manga/` pages with Next.js flight data, and page images now
come from `img.toonkotsu.com/api/page`. The old parser returned 404 for every request.

Release page:
<https://github.com/DrShahzad784/Kotatsu/releases/tag/v9.4.7-fork>

Published APK SHA-256 checksums (from the release `SHA256SUMS.txt`):

```text
cb8f8c32bfdcf7248a5bbe506a6d71abfb5a9567bcbb4de622a95dd572381094  Kotatsu-Undo-9.4.7-fork-arm64-v8a.apk
685e8617fbe6b6d58a9ebd6d55be301cb69d01bdd3e0cee59c8980c6f7f8d9f4  Kotatsu-Undo-9.4.7-fork-armeabi-v7a.apk
4eec51dd5e7bf0844ac37625ebe46b5e65ef5237535b3e5d827f01806637cfd0  Kotatsu-Undo-9.4.7-fork-universal.apk
95af5009f52a332676a67ecc9a5347ee7b78a33e9e98cb126d9a2d362906e3bf  Kotatsu-Undo-9.4.7-fork-x86.apk
92b8eb0e687d21634b5fa9bf57338939385ed3f41e50277b1ce403485669d8c0  Kotatsu-Undo-9.4.7-fork-x86_64.apk
```

The downloaded universal APK passed `sha256sum -c SHA256SUMS.txt`, reports `versionCode 1038` /
`versionName 9.4.7`, is signed by `47f1674a…abc75`, and its `classes.dex` contains the new
`img.toonkotsu.com/api/page` page URL.

## One-time reinstall for existing 9.4.2 users

Users who installed a debug-signed `9.4.2` build must do this once:

1. Open the old app.
2. Go to **Settings → Backup and restore → Create data backup**.
3. Save the backup outside the app.
4. Uninstall the old app.
5. Install `Kotatsu-Undo-9.4.5-fork-universal.apk`.
6. Go to **Settings → Backup and restore → Restore from backup**.

The backup includes favorites, history, categories, bookmarks, tags, statistics, and source
settings. It does **not** include downloaded/offline chapters; those must be downloaded again.

After installing a release-signed build, future releases signed by the same key update
normally with no uninstall.

### Why the conflict can appear twice

The first conflict was between the original `9.4.2` (certificate `a51e…`) and the
`v9.4.2-fork` re-release (certificate `f7f7…`, still debug-signed). After uninstalling the
original and installing `v9.4.2-fork`, the installed app was still debug-signed. Updating
that app to `9.4.3` (certificate `47f1…`) is another certificate change, so Android
rejected it again.

This is expected, not a regression. `9.4.3` is the final uninstall/install cycle. Once a
`47f1…`-signed build is installed, all future releases share that certificate and update
normally.

## Parser dependency

Release and CI builds use the public JitPack coordinate:

```text
com.github.DrShahzad784:kotatsu-parsers-redo:ca36b52d6b42156d9c8e85462fd67eacf29cf4af
```

The version is set by `parsers` in `gradle/libs.versions.toml`. The dependency excludes:

- `org.json:json` — Android provides `org.json`
- `com.squareup.okhttp3:okhttp-jvm` — the app resolves OkHttp for Android

The artifact is built from this fork's parser repository because it contains the Lua Comic
repair, the AquaManga domain update, the Mist Scans parser and the Toonkotsu repair.

**Toonkotsu (resolved in 9.4.7).** The parsed site rebuilt its pages. Links moved from
`/title/<id>` to `/manga/<id>`, the `/cdn/v1` JSON API is gone, chapters live in the Next.js
flight payload, and pages come from `img.toonkotsu.com/api/page`. The repair is commit
`ca36b52d` on branch `fix/toonkotsu`, built by JitPack and used by `parsers` in
`gradle/libs.versions.toml`.

**Mist Scans (resolved in 9.4.6).** The Mist Scans parser is the parsers repository's
`mist-scans` branch commit `351a59fe` (pull request #1), pushed to GitHub and built by JitPack; `parsers` in
`gradle/libs.versions.toml` points at it. While it was unpublished, a local test APK was built by
installing the parsers working-copy jar into a throwaway local Maven repository as
`com.github.DrShahzad784:kotatsu-parsers-redo:a6754ed5` and adding that repository to
`settings.gradle` for the build only; that repository entry was reverted, so a clean checkout resolves
only the published artifact. The library includes the repaired AsuraComic
parser and the parsers-bundle API: `MangaParserSource` is no longer an enum but a list of
`ParserMangaSource` values, and `MangaLoaderContext` exposes a `ParsersBundle`. This app uses
the parser set compiled into the artifact (`ParsersBundleImpl`); it does not download parser
bundles at runtime.

`mavenLocal()` is intentionally not part of the build anymore, so a clean checkout can
build without a local parser publish step.

When parser code changes, push the parser repository, wait for JitPack to build the new
commit, then update `parsers` in `gradle/libs.versions.toml` to that commit hash.

## Build environment and commands

Known-good local environment:

```text
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
ANDROID_HOME=/home/shahzad/Android/Sdk
Android platform 36, build-tools 36.0.0
```

Normal local release build:

```bash
./gradlew assembleRelease
```

Constrained build used on the low-memory machine:

```bash
systemd-run --user --scope -p MemoryHigh=4G -p MemoryMax=5G -p MemorySwapMax=0 \
  nice -n 10 env JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 \
  ANDROID_HOME=/home/shahzad/Android/Sdk \
  ANDROID_SDK_ROOT=/home/shahzad/Android/Sdk \
  ./gradlew assembleRelease --console=plain --stacktrace \
    --max-workers=1 --no-parallel --no-daemon --offline \
    -Dorg.gradle.jvmargs="-Xmx2816m -XX:MaxMetaspaceSize=512m -XX:ReservedCodeCacheSize=128m -XX:+UseSerialGC -XX:ActiveProcessorCount=2 -Dfile.encoding=UTF-8" \
    -Pkotlin.daemon.jvmargs="-Xmx1280m -XX:MaxMetaspaceSize=384m -XX:ActiveProcessorCount=2"
```

The release build fails if `keystore.properties` or the `RELEASE_*` variables are missing.
That is intentional. `--offline` only works after the normal dependency cache is populated;
drop it on a fresh machine or after changing dependencies.

## Release process

1. Update `versionCode` and `versionName` in `app/build.gradle`.
2. Add optional notes at `docs/release-notes/vX.Y.Z-fork.md`.
3. Update this history file and `docs/ALLOWED_SOURCES.md` if the source list changed.
4. Commit and push `devel`.
5. Create and push an annotated tag:

   ```bash
   git tag -a vX.Y.Z-fork -m "Kotatsu-Undo X.Y.Z"
   git push origin vX.Y.Z-fork
   ```

6. The `Release` workflow builds all ABI APKs, signs them with the permanent key,
   generates `SHA256SUMS.txt`, and creates or updates the GitHub release.
7. Verify the published universal APK:

   ```bash
   BT=$ANDROID_HOME/build-tools/36.0.0
   $BT/apksigner verify --print-certs Kotatsu-Undo-X.Y.Z-fork-universal.apk
   $BT/aapt2 dump badging Kotatsu-Undo-X.Y.Z-fork-universal.apk | head -3
   # Run from a directory containing all five APKs:
   sha256sum -c SHA256SUMS.txt
   ```

## CI workflow notes

`.github/workflows/release.yml` is triggered by tags matching `v*`.

Two CI issues were already fixed and should not be reintroduced:

- `android-actions/setup-android` defaults to installing the removed `tools` package.
  The workflow sets `packages: platform-tools` and installs the real SDK packages
  explicitly.
- The unused `org.gradle.toolchains.foojay-resolver-convention` plugin was removed from
  `settings.gradle`. It failed during clean CI settings evaluation. CI pins JDK 17.

The workflow caps Gradle and Kotlin daemon heaps to stay within GitHub-hosted runner
memory.

## F-Droid notes

- F-Droid re-signs applications with its own key, so the GitHub release certificate does
  not block an F-Droid submission.
- The parser dependency is now public through JitPack and `mavenLocal()` is gone, which
  improves clean-checkout buildability.
- F-Droid has not been set up or submitted yet. Do not claim F-Droid availability until it
  is actually listed.

## File map

| Path | Purpose |
|---|---|
| `app/src/main/kotlin/org/koitharu/kotatsu/core/model/AllowedSources.kt` | Enforced source whitelist |
| `docs/ALLOWED_SOURCES.md` | Canonical source list and add-source procedure |
| `docs/RELEASING.md` | Signing setup and release workflow |
| `docs/PROJECT_HISTORY.md` | This handoff/history record |
| `docs/release-notes/` | Release bodies used by the CI workflow |
| `.github/workflows/release.yml` | Tag-driven signed release pipeline |
| `keystore.properties.example` | Local signing configuration template |
| `app/build.gradle` | Version, signing config, ABI splits |
| `gradle/libs.versions.toml` | Parser version (use full 40-char JitPack commit hash) |

## Handoff checklist for future sessions

- [ ] Read this file, `docs/ALLOWED_SOURCES.md`, and `docs/RELEASING.md`.
- [ ] Do not modify the `kotatsu-parsers-redo` repository for app filtering changes.
- [ ] Never commit `keystore.properties`, `*.jks`, `*.keystore`, or `.signing/`.
- [ ] Bump `versionCode` for every published build; never reuse a version code.
- [ ] Keep the source list in code and in `docs/ALLOWED_SOURCES.md` in sync.
- [ ] Build with the permanent release key and verify the certificate.
- [ ] Push a new `vX.Y.Z-fork` tag to publish through GitHub Actions.
- [ ] Update the release-history table and this file after the release.


## Latest release

- Version: `9.4.9` (versionCode `1040`)
- Tag: `v9.4.9-fork`
- App commit: `7550307c3` (plus docs follow-up)
- Parser commit (`kotatsu-parsers-redo`): `0719120c5628fbdefcace4af5b51cad825470879`
- Published release: <https://github.com/DrShahzad784/Kotatsu/releases/tag/v9.4.9-fork>

## 2026-12-12 session notes (Mangatop + CI reliability)

- Added **Mangatop** (`MANGATOP`, mangatop.org) to `docs/ALLOWED_SOURCES.md` and `AllowedSources.kt`.
- Parser fix in `kotatsu-parsers-redo` (separate branch then merged to master): domain `mangatop.org`, removed `@Broken`, set `ContentType.MANGA`, fixed Madara paths (`listUrl="series/"`, `tagPrefix="comic-genre/"`, genre filter supports `comic-genre`/`manhua-genre`).
- Enabled in-app update checks for this fork by setting `github_updates_repo=DrShahzad784/Kotatsu` and allowing release builds in `AppValidator`.
- CI is the preferred build method (low local resources). Releases v9.4.3-v9.4.8 were published by GitHub Actions; v9.4.9 was fixed and published by GitHub Actions after a compile issue.
- CI failure root cause (v9.4.9 first runs): parser API added `ContentType.BOOK`; `MangaSource.kt` had exhaustive `when` without fallback. Fixed by mapping `BOOK` and adding a safe `else`.
- Future rule: when bumping parsers use full 40-char commit hash, run a quick compile (`:app:compileReleaseKotlin` locally or rely on CI) before tagging, and keep enum `when` mappings resilient.
## Change log of major commits

| Commit | Description |
|---|---|
| `dfb2fb8c5` | Release 9.4.4: remove broken sources, update AsuraComic, add Lua Comic with a repaired parser |
| `bf976fe07` | Record the published 9.4.4 release checksums |
| `a362a04cd` | Release 9.4.5: add AquaManga (`AQUAMANGA`, `aquamanga.io`); parser `a6754ed5` |
| `77e445854` | Restrict the app to the curated manga source list |
| `299de0991` | Remove external community links from the README |
| `0a6845100` | Keep the F-Droid sideloading policy link |
| `7547854f3` | Add permanent release signing and tag-driven CI releases |
| `c41bf671c` | Fix the Android SDK setup in the release workflow |
| `74cdaba51` | Remove the unused foojay toolchain plugin; cap CI Kotlin daemon memory |
| `b8aeae53b` | Use a clean version in generated release titles |
| `ca36b52d` | Toonkotsu: repair the parser for the rebuilt site (parsers repo, branch `fix/toonkotsu`) |
