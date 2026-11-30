/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.navidrome

import ncan.skald.preferences.PreferenceManager
import ncan.skald.domain.server.MusicServer
import ncan.skald.domain.server.ServerCredentials
import ncan.skald.domain.server.ShareServer
import ncan.skald.domain.server.navidrome.api.NavidromeClient
import ncan.skald.domain.server.subsonic.SubsonicMusicServerFactory
import ncan.skald.util.network.SkaldDnsResolver
import ncan.skald.util.network.buildKtorEngine
import ncan.skald.util.network.createOkHttpClient
import ncan.skald.util.network.getProxyUrlOrNull

class NavidromeMusicServerFactory(
	private val preferenceManager: PreferenceManager,
	private val dnsResolver: SkaldDnsResolver
) : SubsonicMusicServerFactory(
	preferenceManager, dnsResolver
) {
	override fun create(baseUrl: String, credentials: ServerCredentials): MusicServer {
		val server = super.create(baseUrl, credentials)
		val token = credentials as? ServerCredentials.Token ?: return server
		val shares = server as? ShareServer ?: return server

		val engine = buildKtorEngine(
			createOkHttpClient(
				proxyUrl = preferenceManager.proxyUrl.getProxyUrlOrNull(),
				trustAllCerts = preferenceManager.dangerousSslNoopEnabled,
				dnsResolver
			)
		)

		return NavidromeMusicServer(
			delegate = server,
			subsonicShares = shares,
			navidrome = NavidromeClient(
				baseUrl = baseUrl,
				username = token.username,
				password = token.password,
				engine = engine
			),
			baseUrl = baseUrl,
			username = token.username
		)
	}
}
