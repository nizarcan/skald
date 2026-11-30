/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class DomainSearchResult(
	val albums: List<DomainAlbum> = emptyList(),
	val artists: List<DomainArtist> = emptyList(),
	val songs: List<DomainSong> = emptyList()
)
