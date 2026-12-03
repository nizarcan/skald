/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.di

import coil3.ImageLoader
import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.scopedOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose
import ncan.skald.domain.accounts.AccountSession
import ncan.skald.domain.accounts.AccountStore
import ncan.skald.domain.accounts.AppRestarter
import ncan.skald.domain.accounts.SettingsAccountKeyValueStore

val appModule = module {
	single { Settings() }
	single { AccountStore(SettingsAccountKeyValueStore(get())) }
	singleOf(::AppRestarter)

	scope<AccountSession> {
		scopedOf(::CoilSingleton).onClose { it?.close() }
		scoped<ImageLoader> {
			get<CoilSingleton>().coilImageLoader
		}.onClose { it?.shutdown() }
		scoped(named("static")) {
			get<CoilSingleton>().staticCoilImageLoader
		}.onClose { it?.shutdown() }
	}
}
