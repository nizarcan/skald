/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.di

import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.extractor.metadata.icy.IcyHeaders
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import ncan.skald.discord.CoverArtUploadManager
import ncan.skald.domain.accounts.AccountManager
import ncan.skald.domain.accounts.AccountStore
import ncan.skald.domain.download.DownloadProcessor
import ncan.skald.domain.manager.playback.AudioGainManager
import ncan.skald.domain.manager.playback.EqualizerManager
import ncan.skald.domain.manager.playback.SleepTimerManager
import ncan.skald.playback.exoplayer.impl.cache.StreamCacheManager
import ncan.skald.domain.manager.runtime.NotificationManager
import ncan.skald.domain.manager.runtime.PermissionManager
import ncan.skald.preferences.PreferenceManager
import ncan.skald.domain.manager.runtime.StorageManager
import ncan.skald.domain.manager.session.connectivity.ConnectivityManager
import ncan.skald.domain.manager.session.connectivity.ReachabilityFlow
import ncan.skald.domain.manager.session.DownloadManager
import ncan.skald.domain.manager.session.LoginManager
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.manager.session.SyncManager
import ncan.skald.domain.manager.ui.AppIconManager
import ncan.skald.domain.manager.ui.LinkManager
import ncan.skald.domain.manager.ui.LogManager
import ncan.skald.domain.manager.ui.ShareManager
import ncan.skald.domain.manager.ui.SnackBarManager
import ncan.skald.domain.server.MultipleMusicServerFactory
import ncan.skald.domain.server.MusicServerFactory
import ncan.skald.domain.server.audiobookshelf.AudiobookshelfMusicServerFactory
import ncan.skald.domain.server.jellyfin.JellyfinMusicServerFactory
import ncan.skald.domain.server.navidrome.NavidromeMusicServerFactory
import ncan.skald.domain.server.subsonic.SubsonicMusicServerFactory
import ncan.skald.domain.sync.SyncActionProcessor
import ncan.skald.domain.sync.SyncCoordinator
import ncan.skald.playback.exoplayer.ExoStateHolder
import ncan.skald.playback.exoplayer.impl.library.AndroidAutoLibrary
import ncan.skald.playback.exoplayer.impl.cache.SkaldDataSource.SkaldDataSourceFactory
import ncan.skald.util.network.SkaldDnsResolver
import ncan.skald.util.network.createOkHttpClient
import ncan.skald.util.network.getProxyUrlOrNull

val managerModule = module {
	singleOf(::AccountManager)
	singleOf(::AppIconManager)
	singleOf(::AudioGainManager)
	singleOf(::ConnectivityManager)
	singleOf(::CoverArtUploadManager)
	singleOf(::DownloadManager)
	singleOf(::DownloadProcessor)
	singleOf(::EqualizerManager)
	singleOf(::LinkManager)
	singleOf(::LogManager)
	singleOf(::LoginManager)
	singleOf(::NotificationManager)
	singleOf(::PermissionManager)
	single {
		val accountStore = get<AccountStore>()
		PreferenceManager(
			settings = get(),
			accountKeyPrefix = accountStore.preferenceKeyPrefix(accountStore.activeAccountId)
		)
	}
	singleOf(::ReachabilityFlow)
	singleOf(::SessionManager)
	singleOf(::ShareManager)
	singleOf(::SleepTimerManager)
	singleOf(::SnackBarManager)
	singleOf(::StorageManager)
	singleOf(::StreamCacheManager)
	singleOf(::AudiobookshelfMusicServerFactory)
	singleOf(::JellyfinMusicServerFactory)
	singleOf(::NavidromeMusicServerFactory)
	singleOf(::SubsonicMusicServerFactory)
	single<MusicServerFactory> {
		MultipleMusicServerFactory(
			navidromeFactory = get(),
			subsonicFactory = get(),
			jellyfinFactory = get(),
			audiobookshelfFactory = get()
		)
	}
	singleOf(::SyncActionProcessor)
	singleOf(::SyncCoordinator)
	single(createdAtStart = true) {
		SyncManager(
			context = get(),
			syncDao = get(),
			albumDao = get(),
			sessionManager = get(),
			preferenceManager = get(),
			progressRepository = get()
		)
	}
	single<() -> DataSource.Factory> {
		val preferenceManager: PreferenceManager = get()
		val dnsResolver = get<SkaldDnsResolver>()

		@OptIn(UnstableApi::class)
		val provider: () -> DataSource.Factory = {
			// TODO: figure out why KtorDataSource causes #650
			OkHttpDataSource.Factory(
				createOkHttpClient(
					proxyUrl = preferenceManager.proxyUrl.getProxyUrlOrNull(),
					trustAllCerts = preferenceManager.dangerousSslNoopEnabled,
					dnsResolver,
					customHeaders = preferenceManager.customHeadersMap()
				)
			).setDefaultRequestProperties(
				mapOf(
					IcyHeaders.REQUEST_HEADER_ENABLE_METADATA_NAME to
						IcyHeaders.REQUEST_HEADER_ENABLE_METADATA_VALUE
				)
			)
		}
		provider
	}
	single {
		SkaldDataSourceFactory(
			downloadManager = get(),
			sessionManager = get(),
			streamCacheManager = get(),
			preferenceManager = get(),
			connectivityManager = get(),
			upstreamFactoryProvider = get()
		)
	}
	singleOf(::AndroidAutoLibrary)
	singleOf(::ExoStateHolder)
}
