/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.radio.viewmodel

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import kotlinx.coroutines.launch
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.manager.session.signedInTransitions
import ncan.skald.domain.manager.session.SessionState
import ncan.skald.domain.model.DomainRadio
import ncan.skald.domain.repository.RadioRepository
import ncan.skald.ui.viewmodel.SelectableViewModel

class RadioListViewModel(
	private val repository: RadioRepository,
	private val sessionManager: SessionManager
) : SelectableViewModel<DomainRadio>() {
	val gridState = LazyGridState()

	init {
		viewModelScope.launch {
			sessionManager.sessionState.signedInTransitions().collect { refreshRadios(false) }
		}
	}

	fun refreshRadios(fullRefresh: Boolean) = launch {
		items = repository.getRadios(fullRefresh).cachedIn(viewModelScope)
	}
}
