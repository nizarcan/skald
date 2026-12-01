/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import kotlin.system.exitProcess

/**
 * Tiny activity in its own process. It stays visible while the main process shuts down, so the
 * relaunch of [MainActivity] is a foreground activity start and is not blocked by the background
 * activity launch restrictions on newer Android versions.
 */
class RestartActivity : Activity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		Handler(Looper.getMainLooper()).postDelayed(
			{
				val intent = Intent(this, MainActivity::class.java).apply {
					flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
				}
				startActivity(intent)
				finish()

				Handler(Looper.getMainLooper()).postDelayed({ exitProcess(0) }, 500)
			},
			RELAUNCH_DELAY_MS
		)
	}

	private companion object {
		const val RELAUNCH_DELAY_MS = 700L
	}
}
