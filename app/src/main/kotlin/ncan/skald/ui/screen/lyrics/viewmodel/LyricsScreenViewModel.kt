/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.lyrics.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ncan.skald.domain.model.lyrics.LyricsResult
import ncan.skald.domain.repository.LyricsRepository
import ncan.skald.ui.core.UiState

class LyricsScreenViewModel(
	private val songId: String?,
	private val repository: LyricsRepository
) : ViewModel() {
	val lyricsState: StateFlow<UiState<LyricsResult?>>
		field = MutableStateFlow<UiState<LyricsResult?>>(UiState.Loading())

	init {
		refreshResults()
	}

	fun refreshResults() {
		viewModelScope.launch {
			if (songId == null) {
				lyricsState.value = UiState.Success(null)
				return@launch
			}
			lyricsState.value = UiState.Loading()
			try {
				lyricsState.value = UiState.Success(
					repository.fetchLyrics(songId)
				)
			} catch (e: Exception) {
				lyricsState.value = UiState.Error(e)
			}
		}
	}
}
