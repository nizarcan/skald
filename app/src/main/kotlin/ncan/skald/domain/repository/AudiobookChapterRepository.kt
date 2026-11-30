/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.repository

import ncan.skald.database.dao.AlbumDao
import ncan.skald.domain.model.DomainChapter
import ncan.skald.domain.playback.AudiobookTrack
import kotlin.time.Duration

data class AudiobookBook(
	val albumId: String,
	val tracks: List<AudiobookTrack>,
	val chapters: List<DomainChapter>
) {
	val duration: Duration
		get() = tracks.fold(Duration.ZERO) { acc, track -> acc + track.duration }
}

/**
 * Loads the track list and chapters of audiobooks from the local database (so they work offline and
 * for downloaded books) and keeps a small cache for the albums played recently.
 */
class AudiobookChapterRepository(
	private val albumDao: AlbumDao
) {
	private val cache = object : LinkedHashMap<String, AudiobookBook>(CACHE_SIZE, 0.75f, true) {
		override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, AudiobookBook>) =
			size > CACHE_SIZE
	}

	fun cached(albumId: String): AudiobookBook? = synchronized(cache) { cache[albumId] }

	suspend fun book(albumId: String): AudiobookBook? {
		cached(albumId)?.let { return it }

		val album = albumDao.getAlbumById(albumId) ?: return null
		val book = AudiobookBook(
			albumId = albumId,
			tracks = album.songs
				.sortedWith(compareBy({ it.discNumber }, { it.trackNumber }))
				.map { AudiobookTrack(songId = it.songId, duration = it.duration) },
			chapters = album.album.chapters.orEmpty()
		)

		synchronized(cache) { cache[albumId] = book }
		return book
	}

	private companion object {
		const val CACHE_SIZE = 4
	}
}
