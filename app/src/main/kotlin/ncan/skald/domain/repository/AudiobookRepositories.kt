/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import ncan.skald.database.dao.AlbumDao
import ncan.skald.database.dao.AudiobookDao
import ncan.skald.database.dao.SongDao
import ncan.skald.database.mapper.toDomainAuthor
import ncan.skald.database.mapper.toDomainBook
import ncan.skald.database.mapper.toDomainSeries
import ncan.skald.database.mapper.toDomainSeriesRef
import ncan.skald.database.mapper.toDomainModel
import ncan.skald.domain.audiobook.orderSeriesBooks
import ncan.skald.domain.manager.session.DownloadManager
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.model.DomainAlbum
import ncan.skald.domain.model.audiobook.DomainAuthor
import ncan.skald.domain.model.audiobook.DomainBook
import ncan.skald.domain.model.audiobook.DomainSeries

class BookRepository(
	private val audiobookDao: AudiobookDao,
	private val albumDao: AlbumDao,
	private val songDao: SongDao,
	private val sessionManager: SessionManager,
	private val progressRepository: ProgressRepository,
	private val downloadManager: DownloadManager
) {
	/**
	 * One entry per album. Series links are combined in a second flow so a book that belongs to
	 * several series is not duplicated in grids.
	 */
	val books: Flow<List<DomainBook>> = combine(
		audiobookDao.getBooks(),
		audiobookDao.getAllBookSeries()
	) { rows, seriesLinks ->
		val seriesByAlbum = seriesLinks.groupBy { it.albumId }

		rows.map { row ->
			row.toDomainBook(
				series = seriesByAlbum[row.albumId].orEmpty().map { it.toDomainSeriesRef() }
			)
		}
	}

	fun book(albumId: String): Flow<DomainBook?> = books.map { list ->
		list.firstOrNull { it.id == albumId }
	}

	suspend fun album(albumId: String): DomainAlbum? =
		albumDao.getAlbumById(albumId)?.toDomainModel()

	suspend fun refreshProgress() {
		progressRepository.refreshFromServer()
	}

	suspend fun setFinished(book: DomainBook, finished: Boolean) {
		val server = sessionManager.audiobooks ?: return
		if (finished) {
			server.markFinished(book.id, book.duration)
		} else {
			server.markUnfinished(book.id, book.duration)
		}
		progressRepository.refreshFromServer()
	}

	suspend fun songIds(albumId: String): List<String> =
		songDao.getSongsByAlbumId(albumId).map { it.songId }

	suspend fun download(book: DomainBook) {
		downloadManager.downloadCollection(songIds(book.id))
	}

	suspend fun removeDownload(book: DomainBook) {
		downloadManager.deleteDownloadedCollection(songIds(book.id))
	}
}

class SeriesRepository(
	private val audiobookDao: AudiobookDao,
	private val bookRepository: BookRepository
) {
	val series: Flow<List<DomainSeries>> = combine(
		audiobookDao.getSeries(),
		bookRepository.books
	) { entities, books ->
		val booksBySeries = books
			.flatMap { book -> book.series.map { series -> series.id to book } }
			.groupBy({ it.first }, { it.second })

		entities.mapNotNull { entity ->
			val inSeries = booksBySeries[entity.seriesId].orEmpty().distinctBy { it.id }
			if (inSeries.isEmpty()) return@mapNotNull null

			entity.toDomainSeries(books = orderSeriesBooks(inSeries, entity.seriesId))
		}
	}

	fun series(seriesId: String): Flow<DomainSeries?> = series.map { list ->
		list.firstOrNull { it.id == seriesId }
	}
}

class AuthorRepository(
	private val audiobookDao: AudiobookDao,
	private val bookRepository: BookRepository
) {
	val authors: Flow<List<DomainAuthor>> = combine(
		audiobookDao.getAuthors(),
		bookRepository.books
	) { entities, books ->
		entities.mapNotNull { entity ->
			val authored = books.filter { book ->
				book.authors.any { it.id == entity.artistId }
			}
			if (authored.isEmpty()) return@mapNotNull null

			entity.toDomainAuthor(books = authored)
		}
	}

	fun author(artistId: String): Flow<DomainAuthor?> = authors.map { list ->
		list.firstOrNull { it.id == artistId }
	}
}

data class HomeShelf(
	val id: String,
	val label: String,
	val books: List<DomainBook>
)

class HomeRepository(
	private val audiobookDao: AudiobookDao,
	private val bookRepository: BookRepository,
	private val sessionManager: SessionManager
) {
	private var cachedShelves: List<HomeShelf>? = null

	fun cached(): List<HomeShelf>? = cachedShelves

	suspend fun shelves(force: Boolean = false): List<HomeShelf> {
		if (!force) cachedShelves?.let { return it }

		val server = sessionManager.audiobooks ?: return emptyList()
		val shelves = runCatching { server.getPersonalizedShelves() }.getOrDefault(emptyList())
		val booksById = audiobookDao.getBooksOnce().associate { it.albumId to it.toDomainBook() }

		val mapped = shelves
			.filterNot { it.id == "continue-listening" }
			.mapNotNull { shelf ->
				val books = shelf.albumIds.mapNotNull(booksById::get)
				if (books.isEmpty()) return@mapNotNull null
				HomeShelf(id = shelf.id, label = shelf.label, books = books)
			}

		cachedShelves = mapped
		return mapped
	}

	suspend fun search(query: String) = sessionManager.audiobooks?.searchAudiobooks(query)
}
