/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.accounts

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import ncan.skald.domain.manager.runtime.StorageManager
import ncan.skald.domain.manager.session.DownloadManager
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.manager.session.SyncManager
import ncan.skald.domain.repository.PlayerStateRepository
import ncan.skald.playback.PlayerRepository
import ncan.skald.playback.exoplayer.ExoStateHolder
import ncan.skald.util.Logger

/**
 * Orchestrates the two operations that span most of the app: switching the active account (which
 * restarts the process) and removing an account (credentials, database, files, player state).
 */
class AccountManager(
	private val context: Context,
	private val accountStore: AccountStore,
	private val sessionManager: SessionManager,
	private val syncManager: SyncManager,
	private val downloadManager: DownloadManager,
	private val playerRepository: PlayerRepository,
	private val stateHolder: ExoStateHolder,
	private val storageManager: StorageManager,
	private val playerStateRepository: PlayerStateRepository,
	private val appRestarter: AppRestarter
) {
	private companion object {
		const val TAG = "AccountManager"
	}

	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

	/**
	 * 1. pause and save the current position, flushing an open Audiobookshelf listening session
	 * 2. stop sync and downloads
	 * 3. write the new active account
	 * 4. relaunch the activity with a clear task and end the process
	 */
	fun switchTo(accountId: String) {
		if (accountId == accountStore.activeAccountId) return

		scope.launch {
			runCatching {
				playerRepository.prepareForAccountSwitch()
				stateHolder.flushAudiobookProgress()
			}.onFailure { Logger.e(TAG, "Could not save playback before switching", it) }

			syncManager.stopPeriodicSyncAndWait()
			runCatching { downloadManager.cancelAllActiveDownloadsAndWait() }
				.onFailure { Logger.e(TAG, "Could not cancel downloads before switching", it) }

			accountStore.setActiveAccountId(accountId)
			appRestarter.restart()
		}
	}

	fun removeAccount(account: Account) {
		scope.launch {
			val wasActive = account.id == accountStore.activeAccountId

			if (wasActive) {
				runCatching {
					playerRepository.prepareForAccountSwitch()
					stateHolder.flushAudiobookProgress()
				}.onFailure { Logger.e(TAG, "Could not save playback before removing", it) }

				syncManager.stopPeriodicSyncAndWait()
				runCatching { downloadManager.cancelAllActiveDownloadsAndWait() }
					.onFailure { Logger.e(TAG, "Could not cancel downloads before removing", it) }
			}

			val nextActive = accountStore.remove(account.id)
			accountStore.removeAccountKeys(account.id)
			playerStateRepository.clear(account.id)
			storageManager.deleteAccountStorage(account.id)
			val databaseName = AccountFiles.databaseName(account.id)
			context.deleteDatabase(databaseName)
			java.io.File(context.getDatabasePath(databaseName).path + ".lck").delete()

			Logger.i(TAG, "Removed account ${account.id}")

			if (wasActive) {
				if (nextActive != null) {
					appRestarter.restart()
				} else {
					// nothing left to show: drop the session in place and let the app open Login
					sessionManager.clearCredentials(account.id)
					sessionManager.markUnauthenticated()
				}
			}
		}
	}

	fun rename(accountId: String, label: String) {
		if (label.isBlank()) return
		accountStore.rename(accountId, label)
	}
}
