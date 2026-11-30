/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.database.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import ncan.skald.database.entity.AlbumEntity
import ncan.skald.database.entity.SongEntity

data class AlbumWithSongs(
    @Embedded val album: AlbumEntity,
    @Relation(
		parentColumns = ["albumId"],
		entityColumns = ["belongsToAlbumId"]
	)
	val songs: List<SongEntity>
)
