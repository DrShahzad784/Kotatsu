package org.koitharu.kotatsu.core.model

import org.koitharu.kotatsu.parsers.model.MangaSource

/**
 * Sources exposed by this build of the app.
 *
 * The parsers library still contains every parser, but the app only discovers the sources
 * listed here. Names are the `MangaSourceParser` keys from the parsers library, not the
 * displayed titles.
 *
 * See docs/ALLOWED_SOURCES.md before changing this list.
 */
object AllowedSources {

	private val names: Set<String> = setOf(
		"AQUAMANGA",
		"ASURASCANS",
		"COMICK_FUN",
		"COMIX",
		"DRAKESCANS",
		"FLAMECOMICS",
		"HIVECOMIC",
		"HMANGABAT",
		"LAGOONSCANS",
		"LUACOMIC_COM",
		"MANGADEX",
		"MANGAHERE",
		"MANGAKAKALOTTV",
		"MANGAKATANA",
		"MANGAKIO",
		"MANGANATO",
		"MANGATARO",
		"MANGATOP",
		"MANHWA18",
		"MANHWATOP",
		"MISTSCANS",
		"QISCANS",
		"READCOMICONLINE",
		"READCOMICSONLINE",
		"TOONKOTSU",
		"TOPMANHUA",
		"VOIDSCANS",
		"VORTEXSCANS",
		"WEEBCENTRAL",
		"WEBTOONS_EN",
	)

	fun isAllowed(name: String): Boolean = name in names

	fun isAllowed(source: MangaSource): Boolean = isAllowed(source.name)
}
