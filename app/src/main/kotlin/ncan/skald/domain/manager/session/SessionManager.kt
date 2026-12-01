/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.manager.session

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ncan.skald.domain.model.DomainUser
import ncan.skald.domain.server.AuthMethod
import ncan.skald.domain.server.ChatServer
import ncan.skald.domain.server.InvalidCredentialsException
import ncan.skald.domain.server.MusicServer
import ncan.skald.domain.server.MusicServerFactory
import ncan.skald.domain.server.PlaylistCoverServer
import ncan.skald.domain.server.AudiobookServer
import ncan.skald.domain.server.ProgressServer
import ncan.skald.domain.server.RadioServer
import ncan.skald.domain.server.ServerCredentials
import ncan.skald.domain.server.ServerExtension
import ncan.skald.domain.server.ServerInfo
import ncan.skald.domain.server.ShareServer
import ncan.skald.domain.server.audiobookshelf.AudiobookshelfMusicServer
import ncan.skald.preferences.PreferenceManager
import ncan.skald.util.Logger
import ncan.skald.util.TTLLruCache
import ncan.skald.util.getEncryptedString
import ncan.skald.util.insertEncryptedString
import kotlin.time.Duration.Companion.minutes
import kotlin.time.DurationUnit

sealed interface SessionState {
	data object Unauthenticated : SessionState
	data object Restoring : SessionState
	data class Authenticated(
		val currentUser: DomainUser?,
		val serverInfo: ServerInfo?
	) : SessionState
}

class SessionManager(
	private val settings: Settings,
	private val preferenceManager: PreferenceManager,
	private val serverFactory: MusicServerFactory
) {
	val ttlLruCache = TTLLruCache<String, String>(
		maxSize = 500,
		defaultTtlMillis = 30.minutes.toLong(DurationUnit.MILLISECONDS)
	)

	private companion object {
		const val TAG = "SessionManager"
	}

	private val hasStoredCredentials: Boolean
		get() = instanceUrl.isNotBlank() && when (authMethod) {
			AuthMethod.Token -> username.isNotBlank() && password.isNotBlank()
			AuthMethod.ApiKey -> apiKey.isNotBlank()
			AuthMethod.Jellyfin -> jellyfinToken.isNotBlank() && jellyfinUserId.isNotBlank()
			AuthMethod.Audiobookshelf ->
				absAccessToken.isNotBlank() && absRefreshToken.isNotBlank()
		}

	private val _state = MutableStateFlow(
		if (hasStoredCredentials) SessionState.Restoring else SessionState.Unauthenticated
	)
	val sessionState: StateFlow<SessionState> = _state.asStateFlow()

	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

	var username: String
		get() = settings.getString("username", "")
		private set(value) {
			settings["username"] = value
		}

	var password: String
		get() = settings.getEncryptedString("password", "")
		private set(value) {
			settings.insertEncryptedString("password", value)
		}

	var instanceUrl: String
		get() = settings.getString("instanceUrl", "")
		private set(value) {
			settings["instanceUrl"] = value
		}

	var authMethod: AuthMethod
		get() = runCatching {
			AuthMethod.valueOf(settings.getString("authMethod", AuthMethod.Token.name))
		}.getOrDefault(AuthMethod.Token)
		private set(value) {
			settings["authMethod"] = value.name
		}

	var apiKey: String
		get() = settings.getEncryptedString("apiKey", "")
		private set(value) {
			settings.insertEncryptedString("apiKey", value)
		}

	var jellyfinToken: String
		get() = settings.getEncryptedString("jellyfinToken", "")
		private set(value) {
			settings.insertEncryptedString("jellyfinToken", value)
		}

	var jellyfinUserId: String
		get() = settings.getString("jellyfinUserId", "")
		private set(value) {
			settings["jellyfinUserId"] = value
		}

	var absAccessToken: String
		get() = settings.getEncryptedString("absAccessToken", "")
		private set(value) {
			settings.insertEncryptedString("absAccessToken", value)
		}

	var absRefreshToken: String
		get() = settings.getEncryptedString("absRefreshToken", "")
		private set(value) {
			settings.insertEncryptedString("absRefreshToken", value)
		}

	var absUserId: String
		get() = settings.getString("absUserId", "")
		private set(value) {
			settings["absUserId"] = value
		}

	private fun storedCredentials(): ServerCredentials = when (authMethod) {
		AuthMethod.Token -> ServerCredentials.Token(username = username, password = password)
		AuthMethod.ApiKey -> ServerCredentials.ApiKey(apiKey = apiKey)
		AuthMethod.Jellyfin -> ServerCredentials.Jellyfin(
			username = username,
			accessToken = jellyfinToken,
			userId = jellyfinUserId
		)
		AuthMethod.Audiobookshelf -> ServerCredentials.Audiobookshelf(
			username = username,
			accessToken = absAccessToken,
			refreshToken = absRefreshToken,
			userId = absUserId
		)
	}

	var api: MusicServer = serverFactory.create(
		baseUrl = instanceUrl,
		credentials = storedCredentials()
	).bindTokenRefreshPersistence()
		private set

	val chat: ChatServer?
		get() = api as? ChatServer

	val shares: ShareServer?
		get() = api as? ShareServer

	val radio: RadioServer?
		get() = api as? RadioServer

	val playlistCovers: PlaylistCoverServer?
		get() = api as? PlaylistCoverServer

	val progress: ProgressServer?
		get() = api as? ProgressServer

	val audiobooks: AudiobookServer?
		get() = api as? AudiobookServer

	init {
		if (hasStoredCredentials) {
			scope.launch {
				try {
					// reuse the already constructed server so a single ABS client owns the token pair
					login(instanceUrl, storedCredentials(), existingServer = api)
				} catch (e: InvalidCredentialsException) {
					Logger.e(TAG, "Credentials invalid, logging out", e)
					logout()
				} catch (e: Exception) {
					Logger.w(TAG, "Failed to reach server during restoration, treating as offline authenticated", e)
					_state.value = SessionState.Authenticated(
						currentUser = null,
						serverInfo = null
					)
				}
			}
		}
	}

	@Throws(InvalidCredentialsException::class)
	suspend fun login(
		instanceUrl: String,
		username: String,
		password: String
	) = login(
		instanceUrl = instanceUrl,
		credentials = ServerCredentials.Token(username = username, password = password)
	)

	@Throws(InvalidCredentialsException::class)
	suspend fun login(
		instanceUrl: String,
		apiKey: String
	) = login(
		instanceUrl = instanceUrl,
		credentials = ServerCredentials.ApiKey(apiKey = apiKey)
	)

	suspend fun loginJellyfin(
		instanceUrl: String,
		credentials: ServerCredentials.Jellyfin
	) = login(
		instanceUrl = instanceUrl,
		credentials = credentials
	)

	suspend fun loginAudiobookshelf(
		instanceUrl: String,
		credentials: ServerCredentials.Audiobookshelf
	) = login(
		instanceUrl = instanceUrl,
		credentials = credentials
	)

	private suspend fun login(
		instanceUrl: String,
		credentials: ServerCredentials,
		existingServer: MusicServer? = null
	) {
		val server = existingServer.reuseIfMatching(credentials)
			?: serverFactory.create(
				baseUrl = instanceUrl,
				credentials = credentials
			)

		val serverInfo = server.serverInfo()
		Logger.i(TAG, "Ping result: $serverInfo")

		val user = server.currentUser()

		this.instanceUrl = instanceUrl
		when (credentials) {
			is ServerCredentials.Token -> {
				authMethod = AuthMethod.Token
				username = credentials.username
				password = credentials.password
				settings.remove("apiKey")
				settings.remove("jellyfinToken")
				settings.remove("jellyfinUserId")
				settings.remove("absAccessToken")
				settings.remove("absRefreshToken")
				settings.remove("absUserId")
			}

			is ServerCredentials.ApiKey -> {
				authMethod = AuthMethod.ApiKey
				username = user.username
				settings.remove("password")
				apiKey = credentials.apiKey
				settings.remove("jellyfinToken")
				settings.remove("jellyfinUserId")
				settings.remove("absAccessToken")
				settings.remove("absRefreshToken")
				settings.remove("absUserId")
			}

			is ServerCredentials.Jellyfin -> {
				authMethod = AuthMethod.Jellyfin
				username = credentials.username
				jellyfinToken = credentials.accessToken
				jellyfinUserId = credentials.userId
				settings.remove("password")
				settings.remove("apiKey")
				settings.remove("absAccessToken")
				settings.remove("absRefreshToken")
				settings.remove("absUserId")
			}

			is ServerCredentials.Audiobookshelf -> {
				authMethod = AuthMethod.Audiobookshelf
				username = credentials.username
				// the client may have rotated the tokens while validating the session
				val (accessToken, refreshToken) =
					(server as? AudiobookshelfMusicServer)?.currentTokens
						?: (credentials.accessToken to credentials.refreshToken)
				absAccessToken = accessToken
				absRefreshToken = refreshToken
				absUserId = credentials.userId
				settings.remove("password")
				settings.remove("apiKey")
				settings.remove("jellyfinToken")
				settings.remove("jellyfinUserId")
			}
		}

		api = server.bindTokenRefreshPersistence()
		_state.value = SessionState.Authenticated(
			currentUser = user,
			serverInfo = serverInfo
		)
	}

	fun logout() {
		settings["username"] = null
		settings.remove("password")
		settings.remove("apiKey")
		settings.remove("jellyfinToken")
		settings.remove("jellyfinUserId")
		settings.remove("absAccessToken")
		settings.remove("absRefreshToken")
		settings.remove("absUserId")
		ttlLruCache.clear()
		_state.value = SessionState.Unauthenticated
	}

	fun refreshClient() {
		api = serverFactory.create(
			baseUrl = instanceUrl,
			credentials = storedCredentials()
		).bindTokenRefreshPersistence()
	}

	/**
	 * Restoring a session should not create a second Audiobookshelf client holding the same rotating
	 * refresh token, so reuse the instance built at construction time when it matches.
	 */
	private fun MusicServer?.reuseIfMatching(credentials: ServerCredentials): MusicServer? {
		val absServer = this as? AudiobookshelfMusicServer ?: return null
		val absCredentials = credentials as? ServerCredentials.Audiobookshelf ?: return null
		val (accessToken, refreshToken) = absServer.currentTokens

		return absServer.takeIf {
			accessToken == absCredentials.accessToken && refreshToken == absCredentials.refreshToken
		}
	}

	/**
	 * Audiobookshelf rotates its refresh token on every refresh, so refreshed tokens must be persisted.
	 */
	private fun MusicServer.bindTokenRefreshPersistence(): MusicServer {
		(this as? AudiobookshelfMusicServer)?.onTokensRefreshed = { accessToken, refreshToken ->
			absAccessToken = accessToken
			absRefreshToken = refreshToken
			Logger.i(TAG, "Persisted refreshed Audiobookshelf tokens")
		}
		return this
	}

	fun updateInstanceUrl(url: String) {
		val rawUrl = url.trim().removeSuffix("/")
		val formattedUrl = if (rawUrl.startsWith("https://") || rawUrl.startsWith("http://")) {
			rawUrl
		} else {
			"https://$rawUrl"
		}
		if (formattedUrl.isNotBlank() && formattedUrl != instanceUrl) {
			instanceUrl = formattedUrl
			refreshClient()
		}
	}

	fun getCoverArtUrl(coverArtId: String) = api.getCoverArtUrl(
		coverArtId,
		size = "${preferenceManager.coverArtQuality.value}"
	)

	suspend fun supportsApiKeyAuthentication(instanceUrl: String): Boolean =
		serverFactory.supportsApiKeyAuthentication(instanceUrl)
}

fun DomainUser.hasRole(role: String): Boolean {
	return this.roles.contains(role)
}

fun DomainUser.canShare(): Boolean {
	return this.hasRole("share")
}

fun SessionManager.canUserShare(): Boolean {
	return (sessionState.value as? SessionState.Authenticated)?.currentUser?.canShare() == true
}

fun SessionManager.getUser(): DomainUser? {
	return (sessionState.value as? SessionState.Authenticated)?.currentUser
}

fun SessionManager.getServerInfo(): ServerInfo? {
	return (sessionState.value as? SessionState.Authenticated)?.serverInfo
}

fun SessionManager.isNavidrome(): Boolean {
	return this.getServerInfo()?.type.equals("navidrome", ignoreCase = true)
}

fun SessionManager.isJellyfin(): Boolean {
	return this.getServerInfo()?.type.equals("jellyfin", ignoreCase = true)
}

fun SessionManager.supportsExtension(extension: ServerExtension): Boolean {
	return this.getServerInfo()?.extensions?.contains(extension) == true
}
