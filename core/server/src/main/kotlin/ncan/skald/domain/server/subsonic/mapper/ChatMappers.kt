/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.subsonic.mapper

import dev.zt64.subsonic.api.model.ChatMessage as ApiChatMessage
import ncan.skald.domain.model.DomainChatMessage

fun ApiChatMessage.toDomainModel() = DomainChatMessage(
	username = username,
	time = time,
	message = message
)
