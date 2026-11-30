/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.database.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import ncan.skald.database.entity.PlaylistEntity
import ncan.skald.database.entity.PlaylistSongCrossRef
import ncan.skald.database.entity.SongEntity

data class PlaylistWithSongs(
    @Embedded val playlist: PlaylistEntity,
    @Relation(
		entity = PlaylistSongCrossRef::class,
		parentColumns = ["playlistId"],
		entityColumns = ["playlistId"]
	)
	val songs: List<PlaylistSong>
)

data class PlaylistSong(
    @Embedded val crossRef: PlaylistSongCrossRef,
    @Relation(
		parentColumns = ["songId"],
		entityColumns = ["songId"]
	)
	val song: SongEntity
)
