/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.queue.viewmodel

import androidx.lifecycle.ViewModel
import ncan.skald.domain.manager.session.connectivity.ReachabilityFlow
import ncan.skald.domain.manager.session.DownloadManager

class QueueViewModel(
	reachability: ReachabilityFlow,
	downloadManager: DownloadManager
) : ViewModel() {
	val isReachable = reachability.isReachable
	val downloadedSongs = downloadManager.downloadedSongs
}
