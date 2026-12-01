/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.audiobook

import ncan.skald.domain.model.audiobook.DomainBook
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.ZERO

/** "3h 25m", "25m", "45s" — the audiobook screens always talk in time left. */
fun formatTimeLeft(duration: Duration): String {
	if (duration <= ZERO) return "0m"

	val minutes = duration.inWholeMinutes
	return when {
		minutes >= 60 -> "${minutes / 60}h ${minutes % 60}m"
		minutes >= 1 -> "${minutes}m"
		else -> "${duration.inWholeSeconds.coerceAtLeast(1)}s"
	}
}

/** "4:16" for elapsed times inside a chapter. */
fun formatElapsed(duration: Duration): String {
	val totalSeconds = duration.inWholeSeconds.coerceAtLeast(0)
	val hours = totalSeconds / 3600
	val minutes = (totalSeconds % 3600) / 60
	val seconds = totalSeconds % 60

	return if (hours > 0) {
		"%d:%02d:%02d".format(hours, minutes, seconds)
	} else {
		"%d:%02d".format(minutes, seconds)
	}
}

fun remainingDuration(book: DomainBook): Duration {
	val progress = book.progress
	return when {
		progress == null -> book.duration
		progress.isFinished -> ZERO
		else -> (book.duration - progress.currentTime).coerceAtLeast(ZERO)
	}
}

fun progressPercent(book: DomainBook): Int =
	((book.progress?.progress ?: 0f) * 100f).roundToInt().coerceIn(0, 100)

/** "42% · 3h 25m left", or null when the book was never started. */
fun progressLine(book: DomainBook): String? {
	val progress = book.progress ?: return null
	if (progress.isFinished) return null
	return "${progressPercent(book)}% · ${formatTimeLeft(remainingDuration(book))} left"
}

/** "3h 25m left" for the primary button. */
fun timeLeftLabel(book: DomainBook): String = "${formatTimeLeft(remainingDuration(book))} left"
