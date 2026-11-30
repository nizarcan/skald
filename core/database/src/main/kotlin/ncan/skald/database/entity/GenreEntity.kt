/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity
data class GenreEntity(
	@PrimaryKey val genreName: String,
	val albumCount: Int,
	val songCount: Int
)
