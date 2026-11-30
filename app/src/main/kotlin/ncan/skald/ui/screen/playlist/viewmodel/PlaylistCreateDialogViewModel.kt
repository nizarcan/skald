/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.playlist.viewmodel

import androidx.compose.foundation.text.input.TextFieldState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.serialization.json.Json
import ncan.skald.R
import ncan.skald.database.dao.PlaylistDao
import ncan.skald.database.dao.SongDao
import ncan.skald.database.entity.CreatePlaylistContent
import ncan.skald.database.entity.PlaylistEntity
import ncan.skald.database.entity.PlaylistSongCrossRef
import ncan.skald.database.entity.SyncActionType
import ncan.skald.database.mapper.toDomainModel
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.manager.session.SyncManager
import ncan.skald.domain.manager.ui.SnackBarManager
import ncan.skald.domain.model.DomainPlaylist
import ncan.skald.ui.core.UiState
import ncan.skald.ui.viewmodel.AsyncViewModel
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Duration

class PlaylistCreateDialogViewModel(
	private val songIds: List<String>,
	private val playlistDao: PlaylistDao,
	private val songDao: SongDao,
	private val syncManager: SyncManager,
	private val sessionManager: SessionManager,
	private val snackBarManager: SnackBarManager
) : AsyncViewModel<Nothing?>(UiState.Success(null)) {
	private val _events = Channel<Event>()
	val events = _events.receiveAsFlow()

	val name = TextFieldState()

	fun create() {
		launch {
			setLoading()
			val playlistName = name.text.toString().trim()
			val localId = "local_${UUID.randomUUID()}"
			val now = Clock.System.now()

			val songs = songDao.getSongsByIds(songIds)
			val totalDuration = songs.map { it.duration }.fold(Duration.ZERO) { acc, dur -> acc + dur }

			val entity = PlaylistEntity(
				playlistId = localId,
				name = playlistName,
				comment = null,
				owner = sessionManager.username,
				coverArtId = songs.firstOrNull()?.coverArtId,
				songCount = songIds.size,
				duration = totalDuration,
				public = false,
				readOnly = false,
				createdAt = now,
				modifiedAt = now,
				validUntil = null,
				allowedUsers = emptyList()
			)

			playlistDao.insertPlaylist(entity)
			val crossRefs = songIds.mapIndexed { index, songId ->
				PlaylistSongCrossRef(playlistId = localId, songId = songId, position = index)
			}
			playlistDao.insertPlaylistSongCrossRefs(crossRefs)

			val content = Json.encodeToString(CreatePlaylistContent(name = playlistName, songIds = songIds))
			syncManager.enqueueAction(
				actionType = SyncActionType.CREATE_PLAYLIST,
				itemId = localId,
				content = content
			)

			snackBarManager.notify(R.string.notice_created_playlist, playlistName)
			setSuccess(null)

			val createdPlaylist = playlistDao.getPlaylistById(localId)?.toDomainModel()
				?: entity.toDomainModel()
			_events.send(Event.Dismiss(createdPlaylist))
		}
	}

	sealed class Event {
		data class Dismiss(val playlist: DomainPlaylist) : Event()
	}
}
