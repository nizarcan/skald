/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import ncan.skald.database.dao.ArtistDao
import ncan.skald.database.dao.LetterCount
import ncan.skald.database.entity.SyncActionType
import ncan.skald.database.mapper.toDomainModel
import ncan.skald.database.paging.createPagedFlow
import ncan.skald.database.query.getArtistLetterCountsQuery
import ncan.skald.database.query.toSqlQuery
import ncan.skald.domain.manager.session.SyncManager
import ncan.skald.domain.model.DomainArtist
import ncan.skald.domain.model.DomainArtistListType
import ncan.skald.domain.model.DomainFilter
import kotlin.time.Clock

class ArtistRepository(
	private val artistDao: ArtistDao,
	private val syncManager: SyncManager,
	private val dbRepository: DbRepository
) {
	private fun getLocalData(
		listType: DomainArtistListType,
		filters: Set<DomainFilter> = emptySet(),
		reversed: Boolean = false,
	): Flow<PagingData<DomainArtist>> = createPagedFlow(
		isRandom = (listType == DomainArtistListType.Random),
		getRandomIds = {
			artistDao.getArtistIdsByQuery(
				listType.toSqlQuery(
					filters = filters,
					idsOnly = true
				)
			)
		},
		getEntityId = { it.artistId },
		fetchByIds = artistDao::getArtistsByIds,
		getStandardQuery = { artistDao.getArtistsByQuery(listType.toSqlQuery(reversed, filters)) },
		toDomain = { it.toDomainModel() }
	)

	private suspend fun refreshLocalData(
		listType: DomainArtistListType,
		filters: Set<DomainFilter> = emptySet()
	): Flow<PagingData<DomainArtist>> {
		dbRepository.syncArtists().getOrThrow()
		return getLocalData(listType, filters)
	}

	suspend fun getArtists(
		fullRefresh: Boolean,
		listType: DomainArtistListType,
		filters: Set<DomainFilter> = emptySet()
	): Flow<PagingData<DomainArtist>> {
		val localData = getLocalData(listType, filters)
		return if (fullRefresh) {
			refreshLocalData(listType, filters)
		} else {
			localData
		}
	}

	suspend fun isArtistStarred(artistId: String) = artistDao.isArtistStarred(artistId)

	suspend fun starArtist(artistId: String) {
		artistDao.updateArtistStarredAt(artistId, Clock.System.now())
		syncManager.enqueueAction(SyncActionType.STAR, artistId)
	}

	suspend fun unstarArtist(artistId: String) {
		artistDao.updateArtistStarredAt(artistId, null)
		syncManager.enqueueAction(SyncActionType.UNSTAR, artistId)
	}

	fun getArtistLetterCounts(
		filters: Set<DomainFilter> = emptySet()
	): Flow<List<LetterCount>> {
		return artistDao.getArtistLetterCounts(getArtistLetterCountsQuery(filters))
	}
}
