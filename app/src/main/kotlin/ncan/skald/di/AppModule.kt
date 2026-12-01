/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.di

import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module
import ncan.skald.domain.accounts.AccountStore
import ncan.skald.domain.accounts.AppRestarter
import ncan.skald.domain.accounts.SettingsAccountKeyValueStore
import ncan.skald.ui.navigation.PersistentViewModelStoreOwner

val appModule = module {
	single { Settings() }
	single { AccountStore(SettingsAccountKeyValueStore(get())) }
	singleOf(::AppRestarter)
	singleOf(::CoilSingleton)
	single { get<CoilSingleton>().coilImageLoader }
	single(named("static")) { get<CoilSingleton>().staticCoilImageLoader }
	singleOf(::PersistentViewModelStoreOwner)
}
