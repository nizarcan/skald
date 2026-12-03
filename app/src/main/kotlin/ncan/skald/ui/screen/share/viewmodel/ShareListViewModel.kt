/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.share.viewmodel

import androidx.compose.foundation.lazy.grid.LazyGridState
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.manager.session.signedInTransitions
import ncan.skald.domain.model.DomainShare
import ncan.skald.domain.repository.ShareRepository
import ncan.skald.ui.viewmodel.SelectableListViewModel

class ShareListViewModel(
	private val repository: ShareRepository,
	private val sessionManager: SessionManager
) : SelectableListViewModel<DomainShare>() {
	val gridState = LazyGridState()

	init {
		launch {
			sessionManager.sessionState.signedInTransitions().collect {
				refreshShares()
			}
		}
	}

	fun refreshShares() {
		launch {
			items = repository.getShares()
		}
	}
}
