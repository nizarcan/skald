/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.audiobookshelf

import ncan.skald.domain.server.MusicServer
import ncan.skald.domain.server.MusicServerFactory
import ncan.skald.domain.server.ServerCredentials
import ncan.skald.domain.server.ServerException
import ncan.skald.preferences.PreferenceManager
import ncan.skald.util.network.SkaldDnsResolver
import ncan.skald.util.network.buildKtorEngine
import ncan.skald.util.network.createOkHttpClient
import ncan.skald.util.network.getProxyUrlOrNull

class AudiobookshelfMusicServerFactory(
	private val preferenceManager: PreferenceManager,
	private val dnsResolver: SkaldDnsResolver
) : MusicServerFactory {

	override fun create(baseUrl: String, credentials: ServerCredentials): MusicServer {
		val absCredentials = credentials as? ServerCredentials.Audiobookshelf
			?: throw ServerException("Audiobookshelf requires Audiobookshelf credentials")

		return AudiobookshelfMusicServer(
			baseUrl = baseUrl,
			engine = buildEngine(),
			credentials = absCredentials
		)
	}

	suspend fun authenticate(
		baseUrl: String,
		username: String,
		password: String
	): ServerCredentials.Audiobookshelf = authenticateAudiobookshelf(
		baseUrl = baseUrl,
		engine = buildEngine(),
		username = username,
		password = password
	)

	private fun buildEngine() = buildKtorEngine(
		createOkHttpClient(
			proxyUrl = preferenceManager.proxyUrl.getProxyUrlOrNull(),
			trustAllCerts = preferenceManager.dangerousSslNoopEnabled,
			dnsResolver
		)
	)
}
