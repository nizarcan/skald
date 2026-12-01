/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import ncan.skald.database.dao.AlbumDao
import ncan.skald.database.dao.AudiobookDao
import ncan.skald.database.mapper.toProgressEntity
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.model.DomainBookProgress
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Book level listening progress coming from the server's [ncan.skald.domain.server.ProgressServer]
 * capability.
 *
 * Keeps a small in-memory cache so playback can resume from the last known position while offline,
 * and mirrors unfinished progress into `AlbumEntity.lastPlayedAt` so the local "Recently played"
 * query behaves as a continue-listening shelf.
 */
class ProgressRepository(
	private val albumDao: AlbumDao,
	private val audiobookDao: AudiobookDao,
	private val sessionManager: SessionManager
) {
	private val cache = MutableStateFlow<Map<String, DomainBookProgress>>(emptyMap())
	private val refreshMutex = Mutex()

	fun cached(albumId: String): DomainBookProgress? = cache.value[albumId]

	fun remember(progress: DomainBookProgress) {
		cache.update { it + (progress.albumId to progress) }
	}

	/**
	 * Fast single progress lookup used before starting a book. Falls back to the last locally known
	 * position when the server does not answer within [timeout].
	 */
	suspend fun getProgress(
		albumId: String,
		timeout: Duration = 2.seconds
	): DomainBookProgress? {
		val server = sessionManager.progress ?: return cached(albumId)

		val result = withTimeoutOrNull(timeout) {
			runCatching { server.getProgress(albumId) }
		}

		return when {
			result == null -> cached(albumId)
			result.isSuccess -> result.getOrNull()?.also(::remember)
			else -> cached(albumId)
		}
	}

	/**
	 * Fetches all progress entries and updates the cache and the local album `lastPlayedAt` values.
	 * Only books with unfinished progress are exposed as recently played.
	 */
	suspend fun refreshFromServer(): Boolean {
		val server = sessionManager.progress ?: return false

		val all = runCatching { server.getAllProgress() }.getOrNull() ?: return false

		refreshMutex.withLock {
			cache.value = all.associateBy { it.albumId }
			applyLastPlayedAt(all)
			applyProgress(all)
		}
		return true
	}

	/**
	 * Mirrors server progress into the audiobook progress table used by the book screens.
	 */
	suspend fun applyProgress(progressList: List<DomainBookProgress>) {
		if (progressList.isEmpty()) {
			audiobookDao.clearProgress()
			return
		}

		audiobookDao.upsertProgress(progressList.map { it.toProgressEntity() })
		audiobookDao.deleteProgressNotIn(progressList.map { it.albumId })
	}

	/**
	 * Mirrors server progress into the local album rows. Finished books are removed from the
	 * continue-listening shelf (their `lastPlayedAt` is cleared).
	 */
	suspend fun applyLastPlayedAt(progressList: List<DomainBookProgress>) {
		albumDao.clearLastPlayedAt()

		progressList
			.filterNot { it.isFinished }
			.forEach { progress ->
				albumDao.setAlbumLastPlayedAt(progress.albumId, progress.lastUpdate)
			}
	}
}
