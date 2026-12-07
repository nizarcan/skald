/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import ncan.skald.domain.update.AppUpdater
import ncan.skald.util.Logger

/** Periodically downloads and installs the latest stable release when auto updates are on. */
class AppUpdateWorker(
	context: Context,
	params: WorkerParameters,
	private val appUpdater: AppUpdater
) : CoroutineWorker(context, params) {
	override suspend fun doWork(): Result {
		return try {
			appUpdater.runBackgroundUpdate()
			Result.success()
		} catch (e: CancellationException) {
			throw e
		} catch (e: Exception) {
			Logger.e("AppUpdateWorker", "background update failed", e)
			// periodic work runs again on its own schedule, so only retry transient failures briefly
			if (runAttemptCount < 2) Result.retry() else Result.success()
		}
	}
}
