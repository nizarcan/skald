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
import kotlinx.coroutines.withTimeoutOrNull
import ncan.skald.domain.manager.runtime.StorageManager
import ncan.skald.domain.manager.session.DownloadManager
import ncan.skald.domain.manager.session.SyncManager
import ncan.skald.domain.repository.PlayerStateRepository
import ncan.skald.playback.PlayerRepository
import ncan.skald.playback.exoplayer.ExoStateHolder
import ncan.skald.util.Logger

/**
 * Orchestrates the two operations that span most of the app: switching the active account and
 * removing an account (credentials, database, files, player state).
 *
 * Everything account specific is resolved from the current [AccountSession]'s scope; this class
 * itself is global.
 */
class AccountManager(
	private val context: Context,
	private val accountStore: AccountStore,
	private val accountSessions: AccountSessions,
	private val appRestarter: AppRestarter
) {
	private companion object {
		const val TAG = "AccountManager"
	}

	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

	fun switchTo(accountId: String) {
		scope.launch {
			// kept on the old path until the in-process switch lands
			val session = accountSessions.current.value
			runCatching { session.createdOrNull(PlayerRepository::class)?.prepareForAccountSwitch() }
			runCatching { session.createdOrNull(ExoStateHolder::class)?.flushAudiobookProgress() }
			withTimeoutOrNull(1_500) {
				session.createdOrNull(SyncManager::class)?.stopPeriodicSyncAndWait()
			}
			withTimeoutOrNull(1_500) {
				session.createdOrNull(DownloadManager::class)?.cancelAllActiveDownloadsAndWait()
			}

			accountStore.setActiveAccountId(accountId)
			appRestarter.restart()
		}
	}

	fun removeAccount(account: Account) {
		scope.launch {
			val old = accountSessions.current.value
			val wasActive = account.id == old.accountId

			if (wasActive) {
				accountSessions.switchTo(accountStore.nextActiveAccount(account.id)?.id)
				accountSessions.awaitReleased(old)
			}

			accountStore.remove(account.id)
			accountStore.removeAccountKeys(account.id)

			val session = accountSessions.current.value
			runCatching { session.scope.get<PlayerStateRepository>().clear(account.id) }
				.onFailure { Logger.e(TAG, "Could not clear player state", it) }
			runCatching { session.scope.get<StorageManager>().deleteAccountStorage(account.id) }
				.onFailure { Logger.e(TAG, "Could not delete account storage", it) }

			val databaseName = AccountFiles.databaseName(account.id)
			context.deleteDatabase(databaseName)
			java.io.File(context.getDatabasePath(databaseName).path + ".lck").delete()

			Logger.i(TAG, "Removed account ${account.id}")
		}
	}

	fun rename(accountId: String, label: String) {
		if (label.isBlank()) return
		accountStore.rename(accountId, label)
	}
}
