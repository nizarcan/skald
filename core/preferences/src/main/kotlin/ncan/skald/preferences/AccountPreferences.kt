/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.preferences

import ncan.skald.preferences.base.BasePreferenceManager
import com.russhwolf.settings.Settings as KmpSettings

/**
 * Preferences that belong to one server connection. The prefix is the account's key prefix
 * (`account.<id>.`), so the storage keys stay identical to the ones the app used before accounts
 * were scoped.
 */
public class AccountPreferences(
	settings: KmpSettings,
	accountKeyPrefix: String
) : BasePreferenceManager(settings) {
	private val prefix = accountKeyPrefix

	private fun accountKey(name: String): String = "$prefix$name"

	var customHeaders by preference(key = accountKey("customHeaders"), "")
	var lastFullSyncTime by preference(key = accountKey("lastFullSyncTime"), 0L)
	var proxyUrl by preference(key = accountKey("proxyUrl"), "")
	var dangerousSslNoopEnabled by preference(key = accountKey("dangerousSslNoopEnabled"), false)
	var alternateServerAddresses by jsonPreference<List<String>>(
		key = accountKey("alternateServerAddresses"),
		defaultValue = emptyList()
	)

	fun customHeadersMap(): Map<String, String> = buildMap {
		for (line in customHeaders.lines()) {
			val parts = line.split(":", limit = 2)
			if (parts.size < 2) continue

			val key = parts[0].trim()
			val value = parts[1].trim()
			if (key.isNotEmpty() && value.isNotEmpty()) put(key, value)
		}
	}
}
