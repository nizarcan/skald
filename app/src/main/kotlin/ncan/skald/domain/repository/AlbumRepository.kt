/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ncan.skald.database.dao.AlbumDao
import ncan.skald.database.dao.LetterCount
import ncan.skald.database.entity.SyncActionType
import ncan.skald.database.mapper.toDomainModel
import ncan.skald.database.paging.createPagedFlow
import ncan.skald.database.query.getAlbumLetterCountsQuery
import ncan.skald.database.query.toSqlQuery
import ncan.skald.domain.manager.session.SyncManager
import ncan.skald.domain.model.DomainAlbum
import ncan.skald.domain.model.DomainAlbumListType
import ncan.skald.domain.model.DomainFilter
import kotlin.time.Clock

class AlbumRepository(
	private val albumDao: AlbumDao,
	private val syncManager: SyncManager,
	private val dbRepository: DbRepository
) {
	suspend fun getAlbumById(id: String) = albumDao.getAlbumById(id)?.toDomainModel()

	private fun getLocalData(
		listType: DomainAlbumListType,
		reversed: Boolean,
		filters: Set<DomainFilter> = emptySet()
	): Flow<PagingData<DomainAlbum>> = createPagedFlow(
		isRandom = (listType == DomainAlbumListType.Random),
		getRandomIds = {
			albumDao.getAlbumIdsByQuery(
				listType.toSqlQuery(
					filters = filters,
					idsOnly = true
				)
			)
		},
		getEntityId = { it.album.albumId },
		fetchByIds = albumDao::getAlbumsByIds,
		getStandardQuery = { albumDao.getAlbumsByQuery(listType.toSqlQuery(reversed, filters)) },
		toDomain = { it.toDomainModel() }
	)

	private suspend fun refreshLocalData(
		listType: DomainAlbumListType,
		reversed: Boolean,
		filters: Set<DomainFilter> = emptySet()
	): Flow<PagingData<DomainAlbum>> {
		dbRepository.syncLibrarySongs().getOrThrow()
		return getLocalData(listType, reversed, filters)
	}

	suspend fun getAlbums(
		fullRefresh: Boolean,
		listType: DomainAlbumListType,
		reversed: Boolean,
		filters: Set<DomainFilter> = emptySet()
	): Flow<PagingData<DomainAlbum>> {
		val localData = getLocalData(listType, reversed, filters)
		return if (fullRefresh) {
			refreshLocalData(listType, reversed, filters)
		} else {
			localData
		}
	}

	suspend fun isAlbumStarred(albumId: String) = albumDao.isAlbumStarred(albumId)
	suspend fun getAlbumRating(albumId: String) = albumDao.getAlbumRating(albumId) ?: 0

	suspend fun starAlbum(albumId: String) {
		albumDao.updateAlbumStarredAt(albumId, Clock.System.now())
		syncManager.enqueueAction(SyncActionType.STAR, albumId)
	}

	suspend fun unstarAlbum(albumId: String) {
		albumDao.updateAlbumStarredAt(albumId, null)
		syncManager.enqueueAction(SyncActionType.UNSTAR, albumId)
	}

	suspend fun rateAlbum(albumId: String, rating: Int) {
		albumDao.updateAlbumRating(albumId, rating.takeIf { it > 0 })
		when (rating) {
			0 -> syncManager.enqueueAction(SyncActionType.STAR_0, albumId)
			1 -> syncManager.enqueueAction(SyncActionType.STAR_1, albumId)
			2 -> syncManager.enqueueAction(SyncActionType.STAR_2, albumId)
			3 -> syncManager.enqueueAction(SyncActionType.STAR_3, albumId)
			4 -> syncManager.enqueueAction(SyncActionType.STAR_4, albumId)
			5 -> syncManager.enqueueAction(SyncActionType.STAR_5, albumId)
		}
	}

	fun getAlbumLetterCounts(
		reversed: Boolean = false,
		filters: Set<DomainFilter> = emptySet()
	): Flow<List<LetterCount>> {
		return albumDao.getAlbumLetterCounts(getAlbumLetterCountsQuery(reversed, filters))
	}
}
