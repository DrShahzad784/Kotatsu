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
		"ASURASCANS",
		"ASURASCANSGG",
		"COMICK_FUN",
		"COMIX",
		"DRAKESCANS",
		"FLAMECOMICS",
		"HIVECOMIC",
		"HMANGABAT",
		"LAGOONSCANS",
		"MANGADEX",
		"MANGAHERE",
		"MANGAKAKALOT",
		"MANGAKAKALOTTV",
		"MANGAKATANA",
		"MANGAKIO",
		"MANGANATO",
		"MANGATARO",
		"MANHWA18",
		"MANHWATOP",
		"QISCANS",
		"READCOMICONLINE",
		"READCOMICSONLINE",
		"TOPMANHUA",
		"VOIDSCANS",
		"VORTEXSCANS",
		"WEEBCENTRAL",
		"WEBTOONS_EN",
	)

	fun isAllowed(name: String): Boolean = name in names

	fun isAllowed(source: MangaSource): Boolean = isAllowed(source.name)
}
