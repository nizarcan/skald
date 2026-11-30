/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.subsonic.mapper

import dev.zt64.subsonic.api.model.Playlist as ApiPlaylist
import ncan.skald.database.entity.PlaylistEntity
import ncan.skald.database.mapper.toDomainModel
import ncan.skald.domain.model.DomainPlaylist

fun ApiPlaylist.toEntity() = PlaylistEntity(
	playlistId = id,
	name = name,
	owner = owner,
	comment = comment,
	coverArtId = coverArtId,
	songCount = songCount,
	duration = duration,
	createdAt = createdAt,
	modifiedAt = modifiedAt,
	public = public,
	readOnly = readOnly,
	allowedUsers = allowedUsers,
	validUntil = validUntil
)

fun ApiPlaylist.toDomainModel(includeSongs: Boolean = false): DomainPlaylist =
	toEntity().toDomainModel(
		songs = if (includeSongs) {
			songs.map { it.toEntity().toDomainModel() }
		} else {
			emptyList()
		}
	)
