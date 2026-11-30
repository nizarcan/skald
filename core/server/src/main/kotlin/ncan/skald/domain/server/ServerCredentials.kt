/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server

enum class AuthMethod {
	Token,
	ApiKey,
	Jellyfin
}

sealed interface ServerCredentials {
	data class Token(val username: String, val password: String) : ServerCredentials

	data class ApiKey(val apiKey: String) : ServerCredentials

	data class Jellyfin(
		val username: String,
		val accessToken: String,
		val userId: String
	) : ServerCredentials
}
