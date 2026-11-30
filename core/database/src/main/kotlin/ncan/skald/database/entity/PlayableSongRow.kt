/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.database.entity

import ncan.skald.domain.model.DomainSongArtist
import kotlin.time.Duration

data class PlayableSongRow(
	val songId: String,
	val title: String,
	val artistName: String?,
	val albumTitle: String?,
	val albumId: String?,
	val coverArtId: String?,
	val duration: Duration,
	val filePath: String?,
	val artists: List<DomainSongArtist>,
	val albumArtists: List<DomainSongArtist>
)
