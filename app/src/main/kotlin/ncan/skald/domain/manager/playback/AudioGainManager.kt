/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.manager.playback

import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import ncan.skald.domain.model.DomainReplayGain
import ncan.skald.domain.model.settings.ReplayGainMode
import ncan.skald.playback.exoplayer.ExoStateHolder
import ncan.skald.playback.exoplayer.impl.playback.ExoAudioGainProcessor

@OptIn(UnstableApi::class)
class AudioGainManager : KoinComponent {
	private val stateHolder: ExoStateHolder by inject()

	fun applyGainMode(
		mode: ReplayGainMode
	) {
		onGainProcessors { it.applyGainMode(mode) }
	}

	fun resetGain() {
		onGainProcessors { it.resetGain() }
	}

	fun setAmplifierValues(withReplayGain: Float, withoutReplayGain: Float) {
		onGainProcessors {
			it.rgAmpValue = withReplayGain
			it.ampValue = withoutReplayGain
		}
	}

	fun setPreventClipping(value: Boolean) {
		onGainProcessors { it.preventClipping = value }
	}

	fun setReplayGainMetadata(metadata: DomainReplayGain?) {
		onGainProcessors { it.setReplayGainMetadata(metadata) }
	}

	private inline fun onGainProcessors(block: (ExoAudioGainProcessor) -> Unit) {
		block(stateHolder.gainProcessor)
		block(stateHolder.secondaryGainProcessor)
	}
}
