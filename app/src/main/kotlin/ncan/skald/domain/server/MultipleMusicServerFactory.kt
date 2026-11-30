/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server

import ncan.skald.domain.server.audiobookshelf.AudiobookshelfMusicServerFactory
import ncan.skald.domain.server.jellyfin.JellyfinMusicServerFactory
import ncan.skald.domain.server.navidrome.NavidromeMusicServerFactory
import ncan.skald.domain.server.subsonic.SubsonicMusicServerFactory

class MultipleMusicServerFactory(
	private val navidromeFactory: NavidromeMusicServerFactory,
	private val subsonicFactory: SubsonicMusicServerFactory,
	val jellyfinFactory: JellyfinMusicServerFactory,
	val audiobookshelfFactory: AudiobookshelfMusicServerFactory
) : MusicServerFactory {

	override fun create(baseUrl: String, credentials: ServerCredentials): MusicServer {
		return when (credentials) {
			is ServerCredentials.Jellyfin -> jellyfinFactory.create(baseUrl, credentials)
			is ServerCredentials.Audiobookshelf -> audiobookshelfFactory.create(baseUrl, credentials)
			else -> navidromeFactory.create(baseUrl, credentials)
		}
	}

	override suspend fun supportsApiKeyAuthentication(baseUrl: String): Boolean {
		return subsonicFactory.supportsApiKeyAuthentication(baseUrl)
	}
}
