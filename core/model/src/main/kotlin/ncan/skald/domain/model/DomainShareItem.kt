/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class DomainShareItem(
	val id: String,
	val coverArtId: String?
)
