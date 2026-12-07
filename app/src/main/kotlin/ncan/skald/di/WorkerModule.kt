/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.di

import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.dsl.module
import ncan.skald.domain.work.AppUpdateWorker
import ncan.skald.domain.work.DownloadMigrationWorker
import ncan.skald.domain.work.DownloadWorker
import ncan.skald.domain.work.LibrarySyncWorker
import ncan.skald.domain.work.SyncActionWorker

val workerModule = module {
	workerOf(::DownloadWorker)
	workerOf(::DownloadMigrationWorker)
	workerOf(::LibrarySyncWorker)
	workerOf(::SyncActionWorker)
	workerOf(::AppUpdateWorker)
}
