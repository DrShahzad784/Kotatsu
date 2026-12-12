> [!IMPORTANT]
> Kotatsu-Undo is a community fork of Kotatsu. The original Kotatsu project has been shut down and is no
> longer supported by its upstream maintainers. This fork continues the app with a curated, restricted
> list of manga sources. For background on the Android sideloading changes affecting app distribution,
> see F-Droid’s [article on sideloading](https://f-droid.org/2025/10/28/sideloading.html).

---

<div align="center">

**Kotatsu-Undo is a free and open-source manga reader for Android with built-in online content sources.**

**Android 6.0+**

</div>

### Main Features

* A curated set of [allowed manga sources](docs/ALLOWED_SOURCES.md)
* Search manga by name, genres and more filters
* Favorites organized by user-defined categories
* Reading history, bookmarks and incognito mode support
* Download manga and read it offline. Third-party CBZ archives are also supported
* Clean and convenient Material You UI, optimized for phones, tablets and desktop
* Standard and Webtoon-optimized customizable reader, gesture support on reading interface
* Notifications about new chapters with updates feed, manga recommendations (with filters)
* Integration with manga tracking services: Shikimori, AniList, MyAnimeList, Kitsu
* Password / fingerprint-protected access to the app
* Automatically sync app data with other devices on the same account
* Support for older devices running Android 6.0+

### Sources

This build exposes only the sources listed in
[docs/ALLOWED_SOURCES.md](docs/ALLOWED_SOURCES.md). That document also explains how to add a new source.
Sources that are not on the list are intentionally hidden and cannot be used by the app.

### Updates

This fork checks for updates from GitHub Releases (`DrShahzad784/Kotatsu`). Release notes published on GitHub are also shown in the app's changelog/about update flow.

### In-App Screenshots

<div align="center">
    <img src="./metadata/en-US/images/phoneScreenshots/1.png" alt="Mobile view" width="250"/>
    <img src="./metadata/en-US/images/phoneScreenshots/2.png" alt="Mobile view" width="250"/>
    <img src="./metadata/en-US/images/phoneScreenshots/3.png" alt="Mobile view" width="250"/>
    <img src="./metadata/en-US/images/phoneScreenshots/4.png" alt="Mobile view" width="250"/>
    <img src="./metadata/en-US/images/phoneScreenshots/5.png" alt="Mobile view" width="250"/>
    <img src="./metadata/en-US/images/phoneScreenshots/6.png" alt="Mobile view" width="250"/>
</div>

<br>

<div align="center">
    <img src="./metadata/en-US/images/tenInchScreenshots/1.png" alt="Tablet view" width="400"/>
    <img src="./metadata/en-US/images/tenInchScreenshots/2.png" alt="Tablet view" width="400"/>
</div>

### Contributing

Pull requests are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) for the guidelines.

### Building and releasing

See [docs/RELEASING.md](docs/RELEASING.md) for the signing setup and the tag-driven
GitHub Actions release process.

### Project history

See [docs/PROJECT_HISTORY.md](docs/PROJECT_HISTORY.md) for the fork's history, signing
incident record, release log, and handoff notes for future sessions.

### Certificate fingerprints

```plaintext
7E:35:49:F2:A1:8D:F2:1D:8F:54:EF:B4:B5:BD:BE:28:CC:A1:4E:9C
```

```plaintext
47:F1:67:4A:52:15:65:EB:D0:92:71:19:2C:BB:7A:26:87:8E:75:6F:78:60:D4:D3:3A:13:DC:45:E0:4A:BC:75
```

### License

This project is licensed under the [GNU General Public License v3.0](LICENSE).

You may copy, distribute and modify the software as long as you track changes/dates in source files. Any modifications
to or software including (via compiler) GPL-licensed code must also be made available under the GPL along with build &
install instructions.

### DMCA disclaimer

The developers of this application do not have any affiliation with the content available in the app and do not store
or distribute any content. This application should be considered a web browser; all content that can be found using this
application is freely available on the Internet. All DMCA takedown requests should be sent to the owners of the website
where the content is hosted.
