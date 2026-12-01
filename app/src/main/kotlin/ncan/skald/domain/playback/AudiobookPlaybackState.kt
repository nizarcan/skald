/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.playback

import ncan.skald.domain.model.DomainChapter
import kotlin.time.Duration

/**
 * Chapter aware playback state of the album currently playing. Empty for regular music.
 */
data class AudiobookPlaybackState(
	val albumId: String? = null,
	/** The current item belongs to an album of a server with book progress support (ABS). */
	val isBook: Boolean = false,
	val chapters: List<DomainChapter> = emptyList(),
	val chapterIndex: Int = -1,
	val bookPosition: Duration = Duration.ZERO,
	val bookDuration: Duration = Duration.ZERO
) {
	/** Chapter specific features (chapter row/sheet, chapter navigation, end of chapter). */
	val hasChapters: Boolean
		get() = chapters.isNotEmpty()

	val currentChapter: DomainChapter?
		get() = chapters.getOrNull(chapterIndex)

	/** Progress through the whole book, used when the book has no chapters. */
	val bookProgress: Float
		get() = bookProgressFraction(bookDuration, bookPosition)

	/** Progress through the current chapter, if any. */
	val chapterProgress: Float
		get() = currentChapter?.let { chapterProgressFraction(it, bookPosition) } ?: bookProgress

	/**
	 * Single progress value for compact indicators (mini player, side bar). Chapters are a book's
	 * navigation unit, so the line follows the chapter; books without chapters use the book.
	 */
	val progressFraction: Float
		get() = if (hasChapters) chapterProgress else bookProgress

	/** Time left in the current chapter, or the whole book when there are no chapters. */
	val remaining: Duration
		get() = currentChapter?.let { timeLeftInChapter(it, bookPosition) }
			?: timeLeftInBook(bookDuration, bookPosition)

	val bookRemaining: Duration
		get() = timeLeftInBook(bookDuration, bookPosition)
}
