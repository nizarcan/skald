/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.database.mapper

import ncan.skald.database.entity.GenreEntity
import ncan.skald.database.relation.GenreWithCovers
import ncan.skald.domain.model.DomainGenre

fun GenreEntity.toDomainModel(coverArtIds: List<String> = emptyList()) = DomainGenre(
	name = genreName,
	albumCount = albumCount,
	songCount = songCount,
	coverArtIds = coverArtIds
)

fun GenreWithCovers.toDomainModel() = genre.toDomainModel(
	coverArtIds = listOfNotNull(firstCoverArtId, secondCoverArtId)
)

fun DomainGenre.toEntity() = GenreEntity(
    genreName = name,
    albumCount = albumCount,
    songCount = songCount
)
