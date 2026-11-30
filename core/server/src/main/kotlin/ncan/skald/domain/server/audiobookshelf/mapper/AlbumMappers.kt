/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.audiobookshelf.mapper

import ncan.skald.domain.model.DomainAlbum
import ncan.skald.domain.server.audiobookshelf.api.dto.AbsLibraryItem
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

internal fun AbsLibraryItem.toDomainAlbum(songs: List<ncan.skald.domain.model.DomainSong> = emptyList()): DomainAlbum {
	val metadata = media?.metadata
	val authors = metadata?.authors.orEmpty()
	val authorName = metadata?.authorName?.takeIf { it.isNotBlank() }
		?: authors.mapNotNull { author -> author.name?.takeIf { it.isNotBlank() } }
			.joinToString(", ")
			.takeIf { it.isNotBlank() }

	val trackCount = media?.numTracks ?: media?.tracks?.size ?: 0

	return DomainAlbum(
		id = id.orEmpty(),
		name = metadata?.title?.takeIf { it.isNotBlank() } ?: "Unknown Title",
		artistName = authorName,
		artistId = authors.firstOrNull()?.id.orEmpty(),
		displayArtist = authorName,
		year = metadata?.publishedYear?.toIntOrNull(),
		coverArtId = id,
		genre = metadata?.genres?.firstOrNull(),
		genres = metadata?.genres.orEmpty(),
		songCount = if (trackCount > 0) trackCount else songs.size,
		duration = media?.duration?.let { (it * 1000).toLong().milliseconds },
		createdAt = Instant.fromEpochMilliseconds(addedAt ?: 0L),
		starredAt = null,
		lastPlayedAt = null,
		playCount = 0,
		userRating = null,
		version = null,
		musicBrainzId = null,
		songs = songs
	)
}
