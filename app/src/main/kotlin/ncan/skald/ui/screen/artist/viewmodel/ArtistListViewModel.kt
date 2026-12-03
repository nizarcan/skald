/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.artist.viewmodel

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import ncan.skald.database.dao.AlbumDao
import ncan.skald.database.dao.LetterCount
import ncan.skald.database.mapper.toDomainModel
import ncan.skald.preferences.PreferenceManager
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.manager.session.signedInTransitions
import ncan.skald.domain.manager.session.SessionState
import ncan.skald.domain.model.DomainArtist
import ncan.skald.domain.model.DomainArtistListType
import ncan.skald.domain.model.DomainFilter
import ncan.skald.domain.model.toBitmask
import ncan.skald.domain.model.toDomainFilters
import ncan.skald.domain.repository.ArtistRepository
import ncan.skald.playback.PlayerRepository
import ncan.skald.ui.viewmodel.SelectableViewModel


class ArtistListViewModel(
	initialListType: DomainArtistListType? = null,
	initialFilters: Set<DomainFilter>? = null,
	private val repository: ArtistRepository,
	private val albumDao: AlbumDao,
	private val sessionManager: SessionManager,
	private val preferenceManager: PreferenceManager
) : SelectableViewModel<DomainArtist>() {

	val listType: StateFlow<DomainArtistListType>
		field = MutableStateFlow(initialListType ?: preferenceManager.artistSortType)

	val selectedFilters: StateFlow<Set<DomainFilter>>
		field = MutableStateFlow(
			initialFilters ?: preferenceManager.artistFilters.toDomainFilters()
		)

	val letterCounts: StateFlow<List<LetterCount>>
		field = MutableStateFlow(emptyList())

	val gridState = LazyGridState()

	private var letterCountsJob: Job? = null

	init {
		launch {
			sessionManager.sessionState.signedInTransitions().collect { refreshArtists(false) }
		}
	}

	fun refreshArtists(fullRefresh: Boolean) = launch {
		items = repository.getArtists(
			fullRefresh,
			listType.value,
			selectedFilters.value
		).cachedIn(viewModelScope)
		letterCountsJob?.cancel()
		letterCountsJob = viewModelScope.launch {
			repository.getArtistLetterCounts(selectedFilters.value).collect {
				letterCounts.value = it
			}
		}
	}

	fun selectArtist(artist: DomainArtist?) {
		selected = artist
	}

	fun clearSelection() = selectArtist(null)

	fun starArtist(isStarred: Boolean) {
		launch {
			val artist = selected ?: return@launch
			if (isStarred) repository.starArtist(artist.id) else repository.unstarArtist(artist.id)
			refreshArtists(false)
		}
	}

	fun addArtistAlbumsToQueue(player: PlayerRepository) {
		val artist = selected ?: return
		viewModelScope.launch {
			val artistAlbums =
				albumDao.getAlbumsByArtist(artist.id).firstOrNull() ?: emptyList()
			artistAlbums.map { it.toDomainModel() }.forEach { album ->
				player.appendQueue(album)
			}
		}
	}

	fun playArtistAlbumsNext(player: PlayerRepository) {
		val artist = selected ?: return
		launch {
			val artistAlbums =
				albumDao.getAlbumsByArtist(artist.id).firstOrNull() ?: emptyList()
			artistAlbums.map { it.toDomainModel() }.forEach { album ->
				player.playNext(album)
			}
		}
	}

	fun setListType(newListType: DomainArtistListType) {
		listType.value = newListType
		preferenceManager.artistSortType = newListType
		refreshArtists(false)
	}

	fun toggleFilter(filter: DomainFilter) {
		val current = selectedFilters.value
		val newFilters = if (current.contains(filter)) {
			current - filter
		} else {
			current + filter
		}
		selectedFilters.value = newFilters
		preferenceManager.artistFilters = newFilters.toBitmask()
		refreshArtists(false)
	}

}
