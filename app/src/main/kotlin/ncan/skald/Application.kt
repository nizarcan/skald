/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald

import android.app.ActivityManager
import android.content.Intent
import android.os.Build
import android.util.Log
import com.russhwolf.settings.Settings
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.GlobalContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ncan.skald.di.ActivityProvider
import ncan.skald.di.initKoin
import ncan.skald.domain.accounts.AndroidAccountMigration
import ncan.skald.domain.accounts.AccountStore
import ncan.skald.domain.accounts.LegacyAccountMigration
import ncan.skald.domain.accounts.SettingsAccountKeyValueStore
import ncan.skald.domain.update.AppUpdater
import kotlin.system.exitProcess

class Application : android.app.Application() {
	override fun onCreate() {
		super.onCreate()

		if (isAuxiliaryProcess()) {
			return
		}

		Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
			try {
				val intent = Intent(this, CrashActivity::class.java).apply {
					putExtra("stacktrace", throwable.stackTraceToString())
					flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
				}
				startActivity(intent)
			} catch (e: Exception) {
				Log.e("Application", "failed to start CrashActivity", e)
			} finally {
				exitProcess(1)
			}
		}

		runAccountMigration()

		initKoin {
			modules(module(createdAtStart = true) {
				singleOf(::ActivityProvider)
			})
			androidContext(this@Application)
			workManagerFactory()
			androidLogger()
		}

		// keeps the periodic job in line with the setting, e.g. after a restore or an update
		runCatching { GlobalContext.get().get<AppUpdater>().scheduleBackgroundUpdates() }
			.onFailure { Log.e("Application", "couldn't schedule app updates", it) }
	}

	private fun runAccountMigration() {
		try {
			val store = SettingsAccountKeyValueStore(Settings())
			val outcome = LegacyAccountMigration(store).run()
			val firstAccount = outcome?.account ?: AccountStore(store).accounts.firstOrNull()

			// the file moves are idempotent, so a previous run that stopped after rewriting the
			// settings still finishes here instead of losing the database or the downloads
			if (firstAccount != null) {
				AndroidAccountMigration.migrate(
					context = this,
					accountId = firstAccount.id,
					accountIds = AccountStore(store).accounts.map { it.id }.toSet()
				)
			}

			if (outcome != null) {
				Log.i("Application", "Migrated the single account to account ${outcome.account.id}")
			}
		} catch (e: Exception) {
			Log.e("Application", "Account migration failed", e)
		}
	}

	private fun isAuxiliaryProcess(): Boolean {
		val processName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
			getProcessName()
		} else {
			val pid = android.os.Process.myPid()
			val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
			am.runningAppProcesses?.find { it.pid == pid }?.processName
		}
		return processName?.endsWith(":crash") == true
	}
}
