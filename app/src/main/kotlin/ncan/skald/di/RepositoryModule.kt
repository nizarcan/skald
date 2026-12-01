/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.di

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ncan.skald.domain.repository.AlbumRepository
import ncan.skald.domain.repository.ArtistRepository
import ncan.skald.domain.repository.AuthorRepository
import ncan.skald.domain.repository.BookRepository
import ncan.skald.domain.repository.HomeRepository
import ncan.skald.domain.repository.SeriesRepository
import ncan.skald.domain.repository.AudiobookChapterRepository
import ncan.skald.domain.repository.CollectionRepository
import ncan.skald.domain.repository.DbRepository
import ncan.skald.domain.repository.GenreRepository
import ncan.skald.domain.repository.LyricsRepository
import ncan.skald.domain.repository.PlayerStateRepository
import ncan.skald.domain.repository.PlaylistRepository
import ncan.skald.domain.repository.ProgressRepository
import ncan.skald.domain.repository.RadioRepository
import ncan.skald.domain.repository.SearchRepository
import ncan.skald.domain.repository.ShareRepository
import ncan.skald.domain.repository.SongRepository

val repositoryModule = module {
	singleOf(::AlbumRepository)
	singleOf(::ArtistRepository)
	singleOf(::AudiobookChapterRepository)
	singleOf(::BookRepository)
	singleOf(::SeriesRepository)
	singleOf(::AuthorRepository)
	singleOf(::HomeRepository)
	singleOf(::CollectionRepository)
	singleOf(::DbRepository)
	singleOf(::GenreRepository)
	singleOf(::LyricsRepository)
	singleOf(::PlayerStateRepository)
	singleOf(::PlaylistRepository)
	singleOf(::ProgressRepository)
	singleOf(::RadioRepository)
	singleOf(::SearchRepository)
	singleOf(::ShareRepository)
	singleOf(::SongRepository)
}
