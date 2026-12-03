/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.playback.exoplayer

import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import ncan.skald.R
import ncan.skald.domain.accounts.AccountSessions
import ncan.skald.domain.manager.runtime.NotificationIds
import ncan.skald.domain.manager.runtime.NotificationStringIds
import ncan.skald.util.Logger

@OptIn(UnstableApi::class)
class ExoPlaybackService : MediaLibraryService(), KoinComponent {
	private companion object {
		const val TAG = "ExoPlaybackService"
	}

	// the service outlives accounts; the holder belongs to the current AccountSession
	private val accountSessions: AccountSessions by inject()

	private var activeHolder: ExoStateHolder? = null

	override fun onCreate() {
		super.onCreate()

		val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
			.apply {
				setChannelId(NotificationStringIds.CHANNEL_MEDIA_SESSION_ID)
				setNotificationId(NotificationIds.MEDIA_SESSION)
				setChannelName(R.string.media_session_channel_name)
			}.build()
			.apply {
				setSmallIcon(R.drawable.ic_skald)
			}

		setMediaNotificationProvider(notificationProvider)
	}

	override fun onGetSession(
		controllerInfo: MediaSession.ControllerInfo
	): MediaLibrarySession? {
		val session = accountSessions.current.value
		return runCatching {
			session.scope.get<ExoStateHolder>().also { holder ->
				holder.onSessionReleased = { mediaSession ->
					if (mediaSession in sessions) removeSession(mediaSession)
				}
				holder.ensureInitialized()
				activeHolder = holder
			}.mediaSession
		}.onFailure {
			Logger.e(TAG, "Could not create the media session for ${session.accountId}", it)
		}.getOrNull()
	}

	override fun onTaskRemoved(rootIntent: Intent?) {
		pauseAllPlayersAndStopSelf()
	}

	override fun onDestroy() {
		stopForeground(STOP_FOREGROUND_REMOVE)
		// never create a holder here; only tear down one that was actually initialized
		runCatching { activeHolder?.destroySession() }
		activeHolder = null
		super.onDestroy()
		stopSelf()
	}
}
