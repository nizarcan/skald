/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.widgets.miniplayer

import ncan.skald.widgets.nowplaying.NowPlayingReceiver

class MiniPlayerReceiver : NowPlayingReceiver() {
	override val widgetClass = MiniPlayerWidget::class.java
}
