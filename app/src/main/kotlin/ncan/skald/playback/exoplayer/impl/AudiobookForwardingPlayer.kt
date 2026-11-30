/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.playback.exoplayer.impl

import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player

/**
 * Player exposed to the media session.
 *
 * Next/previous (both the plain and the media item variants) are routed through the audiobook
 * chapter logic for chaptered books and fall through to the wrapped player for everything else,
 * so music keeps Media3's default behaviour (including its 3 second seek-to-previous threshold).
 * Available commands are delegated unchanged, so next/previous stay enabled.
 */
class AudiobookForwardingPlayer(
	private val delegate: Player,
	private val controls: AudiobookChapterControls
) : ForwardingPlayer(delegate) {
	override fun seekToNext() {
		if (!controls.handleNext()) super.seekToNext()
	}

	override fun seekToPrevious() {
		if (!controls.handlePrevious()) super.seekToPrevious()
	}

	override fun seekToNextMediaItem() {
		if (!controls.handleNext()) super.seekToNextMediaItem()
	}

	override fun seekToPreviousMediaItem() {
		if (!controls.handlePrevious()) super.seekToPreviousMediaItem()
	}
}
