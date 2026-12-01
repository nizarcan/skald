/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.audiobookshelf.mapper

import ncan.skald.domain.model.DomainAlbum
import ncan.skald.domain.model.audiobook.DomainBook
import ncan.skald.domain.model.audiobook.DomainBookAuthor

internal fun DomainAlbum.toDomainBook(): DomainBook? {
	val id = id.takeIf { it.isNotBlank() } ?: return null

	return DomainBook(
		id = id,
		title = name ?: "Unknown Title",
		subtitle = bookMetadata?.subtitle,
		authors = listOfNotNull(
			artistName?.takeIf { it.isNotBlank() }?.let {
				DomainBookAuthor(id = artistId, name = it)
			}
		),
		narrators = bookMetadata?.narrators.orEmpty(),
		series = bookMetadata?.series.orEmpty(),
		duration = duration ?: kotlin.time.Duration.ZERO,
		chapterCount = chapters.size,
		coverArtId = coverArtId,
		description = bookMetadata?.description,
		genres = genres,
		publisher = bookMetadata?.publisher,
		year = year,
		language = bookMetadata?.language,
		isbn = bookMetadata?.isbn,
		addedAt = bookMetadata?.addedAt ?: createdAt,
		chapters = chapters
	)
}
