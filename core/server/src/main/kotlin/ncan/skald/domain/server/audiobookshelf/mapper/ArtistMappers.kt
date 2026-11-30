/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.audiobookshelf.mapper

import ncan.skald.domain.model.DomainArtist
import ncan.skald.domain.server.audiobookshelf.api.dto.AbsAuthor
import ncan.skald.domain.server.audiobookshelf.AudiobookshelfCoverArt
import ncan.skald.domain.server.audiobookshelf.authorCoverId

internal fun AbsAuthor.toDomainArtist(baseUrl: String): DomainArtist {
	val authorId = id.orEmpty()
	val hasImage = !imagePath.isNullOrBlank()

	return DomainArtist(
		id = authorId,
		name = name?.takeIf { it.isNotBlank() } ?: "Unknown Author",
		albumCount = numBooks ?: 0,
		coverArtId = if (hasImage) authorCoverId(authorId) else null,
		artistImageUrl = if (hasImage) {
			authorImageUrl(baseUrl, authorId, AudiobookshelfCoverArt.widthFor(512))
		} else {
			null
		},
		biography = description?.takeIf { it.isNotBlank() }
	)
}

internal fun authorImageUrl(baseUrl: String, authorId: String, width: Int?): String =
	buildString {
		append(baseUrl.trimEnd('/'))
		append("/api/authors/")
		append(authorId)
		append("/image")
		if (width != null) {
			append("?width=")
			append(width)
		}
	}
