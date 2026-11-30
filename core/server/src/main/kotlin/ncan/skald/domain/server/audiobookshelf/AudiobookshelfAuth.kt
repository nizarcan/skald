/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.audiobookshelf

import io.ktor.client.engine.HttpClientEngine
import ncan.skald.domain.server.ServerCredentials
import ncan.skald.domain.server.audiobookshelf.api.AudiobookshelfClient

/**
 * Logs into an Audiobookshelf server and returns the credentials needed to build an
 * [AudiobookshelfMusicServer].
 *
 * @throws ncan.skald.domain.server.InvalidCredentialsException when the username/password is wrong.
 * @throws ncan.skald.domain.server.ServerException for any other failure.
 */
suspend fun authenticateAudiobookshelf(
	baseUrl: String,
	engine: HttpClientEngine,
	username: String,
	password: String
): ServerCredentials.Audiobookshelf = AudiobookshelfClient(baseUrl = baseUrl, engine = engine)
	.login(username = username, password = password)
