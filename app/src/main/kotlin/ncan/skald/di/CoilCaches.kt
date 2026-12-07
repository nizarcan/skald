/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.di

import android.content.Context
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache

/**
 * Disk and memory caches are process wide: every account's image loaders share them, while the
 * account id in their cache keys keeps the entries apart.
 */
class CoilCaches(context: Context) {
	val diskCache: DiskCache by lazy {
		DiskCache.Builder()
			.directory(context.cacheDir.resolve("image_cache"))
			.maxSizeBytes(2L shl 30)
			.build()
	}

	val memoryCache: MemoryCache by lazy {
		MemoryCache.Builder()
			.maxSizePercent(context, 0.15)
			.build()
	}

	internal val coverResolutions = CoverResolutionTracker()
}
