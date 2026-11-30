/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.server.subsonic.mapper

import dev.zt64.subsonic.api.model.Genre as ApiGenre
import ncan.skald.database.entity.GenreEntity
import ncan.skald.database.mapper.toDomainModel

fun ApiGenre.toEntity() = GenreEntity(
	genreName = name,
	albumCount = albumCount,
	songCount = songCount
)

fun ApiGenre.toDomainModel() = toEntity().toDomainModel()
