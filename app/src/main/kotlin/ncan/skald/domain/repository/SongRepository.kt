/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ncan.skald.database.dao.SongDao
import ncan.skald.database.entity.SyncActionType
import ncan.skald.database.mapper.toDomainModel
import ncan.skald.database.paging.createPagedFlow
import ncan.skald.database.query.toSqlQuery
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.manager.session.SyncManager
import ncan.skald.domain.model.DomainFilter
import ncan.skald.domain.model.DomainSong
import ncan.skald.domain.model.DomainSongListType
import kotlin.time.Clock

class SongRepository(
	private val songDao: SongDao,
	private val dbRepository: DbRepository,
	private val syncManager: SyncManager,
	private val sessionManager: SessionManager
) {
	suspend fun getSongById(id: String) = songDao.getSongById(id)?.toDomainModel()

	suspend fun getAppearsOnSongsForArtist(
		artistId: String,
		artistName: String,
		excludedAlbumIds: List<String>
	): List<DomainSong> {
		return songDao.getAppearsOnSongsForArtist(artistId, artistName, excludedAlbumIds)
			.map { it.toDomainModel() }
	}

	suspend fun getSimilarSongs(songId: String, count: Int = 50): Result<List<DomainSong>> =
		runCatching {
			sessionManager.api.getSimilarSongs(songId, count)
		}

	suspend fun getSongsByIds(ids: List<String>) = ids.chunked(500)
		.flatMap { songDao.getSongsByIds(it) }
		.map { it.toDomainModel() }

	suspend fun getRandomSongsList(count: Int): List<DomainSong> {
		return songDao.getRandomSongsList(count).map { it.toDomainModel() }
	}

	private fun getLocalData(
		listType: DomainSongListType,
		reversed: Boolean = false,
		filters: Set<DomainFilter> = emptySet()
	): Flow<PagingData<DomainSong>> = createPagedFlow(
		isRandom = (listType == DomainSongListType.Random),
		getRandomIds = {
			songDao.getSongIdsByQuery(
				listType.toSqlQuery(
					filters = filters,
					idsOnly = true
				)
			)
		},
		getEntityId = { it.songId },
		fetchByIds = songDao::getSongsByIds,
		getStandardQuery = { songDao.getPagedSongsByQuery(listType.toSqlQuery(reversed, filters)) },
		toDomain = { it.toDomainModel() }
	)

	private suspend fun refreshLocalData(
		listType: DomainSongListType,
		reversed: Boolean = false,
		filters: Set<DomainFilter> = emptySet()
	): Flow<PagingData<DomainSong>> {
		dbRepository.syncLibrarySongs().getOrThrow()
		return getLocalData(listType, reversed, filters)
	}

	suspend fun getSongs(
		fullRefresh: Boolean,
		listType: DomainSongListType,
		reversed: Boolean,
		filters: Set<DomainFilter>
	): Flow<PagingData<DomainSong>> {
		val localData = getLocalData(listType, reversed, filters)
		return if (fullRefresh) {
			refreshLocalData(listType, reversed, filters)
		} else {
			localData
		}
	}

	suspend fun isSongStarred(songId: String) = songDao.isSongStarred(songId)
	suspend fun getSongRating(songId: String) = songDao.getSongRating(songId) ?: 0
	suspend fun starSong(songId: String) {
		songDao.updateSongStarredAt(songId, Clock.System.now())
		syncManager.enqueueAction(SyncActionType.STAR, songId)
	}

	suspend fun unstarSong(songId: String) {
		songDao.updateSongStarredAt(songId, null)
		syncManager.enqueueAction(SyncActionType.UNSTAR, songId)
	}

	suspend fun rateSong(songId: String, rating: Int) {
		songDao.updateSongRating(songId, rating.takeIf { it > 0 })
		when (rating) {
			0 -> syncManager.enqueueAction(SyncActionType.STAR_0, songId)
			1 -> syncManager.enqueueAction(SyncActionType.STAR_1, songId)
			2 -> syncManager.enqueueAction(SyncActionType.STAR_2, songId)
			3 -> syncManager.enqueueAction(SyncActionType.STAR_3, songId)
			4 -> syncManager.enqueueAction(SyncActionType.STAR_4, songId)
			5 -> syncManager.enqueueAction(SyncActionType.STAR_5, songId)
		}
	}
}
