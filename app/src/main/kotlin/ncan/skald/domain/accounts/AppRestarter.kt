/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.accounts

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import ncan.skald.RestartActivity
import ncan.skald.util.Logger
import kotlin.system.exitProcess

/**
 * Account switches and the first sign in restart the process on purpose: the database, the Koin
 * singletons, the media session and every captured server client belong to one account. A fresh
 * process rebuilds all of them from the newly active account.
 *
 * [RestartActivity] runs in a separate process and relaunches the app while it is visible, which
 * keeps the launch out of the background activity launch restrictions. This process then exits.
 */
class AppRestarter(
	private val context: Context
) {
	fun restart() {
		Logger.i("AppRestarter", "Restarting for an account change")

		val intent = Intent(context, RestartActivity::class.java).apply {
			flags = Intent.FLAG_ACTIVITY_NEW_TASK
		}

		runCatching { context.startActivity(intent) }
			.onFailure { Logger.e("AppRestarter", "Could not start the restart activity", it) }

		Handler(Looper.getMainLooper()).postDelayed(
			{ exitProcess(0) },
			KILL_DELAY_MS
		)
	}

	private companion object {
		const val KILL_DELAY_MS = 350L
	}
}
