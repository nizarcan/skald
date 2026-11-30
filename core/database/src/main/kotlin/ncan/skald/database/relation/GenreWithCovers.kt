/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.database.relation

import androidx.room3.Embedded
import ncan.skald.database.entity.GenreEntity

data class GenreWithCovers(
	@Embedded val genre: GenreEntity,
	val firstCoverArtId: String?,
	val secondCoverArtId: String?
)
