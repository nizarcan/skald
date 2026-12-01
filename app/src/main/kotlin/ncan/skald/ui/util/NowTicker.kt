/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * The current wall clock time, updated once a second while [enabled]. Used for live countdowns of
 * sleep timers and chapter ends.
 */
@Composable
fun rememberNow(enabled: Boolean = true): Instant {
	var now by remember { mutableStateOf(Clock.System.now()) }

	LaunchedEffect(enabled) {
		while (enabled) {
			now = Clock.System.now()
			delay(1.seconds)
		}
	}

	return now
}
