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
}
