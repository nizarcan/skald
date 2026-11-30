/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.subsonic.mapper

import dev.zt64.subsonic.api.model.StructuredLyrics as ApiStructuredLyrics
import ncan.skald.domain.model.ServerLyricLine
import ncan.skald.domain.model.ServerLyrics

fun ApiStructuredLyrics.toDomainModel() = ServerLyrics(
	lang = lang,
	synced = synced,
	offsetMillis = offset,
	lines = lines.map { ServerLyricLine(startMillis = it.start?.toLong(), text = it.value) }
)
