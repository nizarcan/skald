/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.model.settings

// Which equalizer processes Skald's audio session. Builtin/External need to be mutually exclusive,
// otherwise they will fight for effect control and cause audio issues
enum class EqualizerMode {
	Disabled,
	BuiltIn,
	External
}
