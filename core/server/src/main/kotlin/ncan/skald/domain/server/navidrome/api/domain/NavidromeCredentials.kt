/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.navidrome.api.domain

import kotlinx.serialization.Serializable

@Serializable
data class NavidromeCredentials(
	val username: String,
	val password: String
)
