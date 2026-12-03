/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.di

import android.content.Context
import androidx.core.net.toUri
import coil3.ImageLoader
import coil3.annotation.ExperimentalCoilApi
import coil3.intercept.Interceptor
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.ImageResult
import coil3.request.crossfade
import coil3.serviceLoaderEnabled
import coil3.size.Dimension
import ncan.skald.domain.accounts.AccountSession
import ncan.skald.domain.accounts.AccountStore
import ncan.skald.preferences.AccountPreferences
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.manager.runtime.StorageManager
import ncan.skald.util.network.SkaldDnsResolver
import ncan.skald.util.network.createHttpClientWithPreferences
import kotlin.math.abs

class CoilSingleton(
	private val context: Context,
	accountPreferences: AccountPreferences,
	dnsResolver: SkaldDnsResolver,
	private val storageManager: StorageManager,
	private val sessionManager: SessionManager,
	private val accountStore: AccountStore,
	private val caches: CoilCaches,
	accountSession: AccountSession
) {
	private val accountId = accountSession.accountId

	@OptIn(ExperimentalCoilApi::class)
	private val networkFetcher = KtorNetworkFetcherFactory(
		// cap the per-host concurrency so a cover grid cannot flood a server that resizes images
		// on the fly; this only affects image loads, API calls and streaming keep their own clients
		createHttpClientWithPreferences(
			accountPreferences = accountPreferences,
			dnsResolver = dnsResolver,
			maxRequestsPerHost = IMAGE_REQUESTS_PER_HOST
		)
	)

	// https://slack-chats.kotlinlang.org/t/8294624/hi-i-m-using-coil-to-load-images-in-compose-and-i-need-to-se
	private inner class SizeInterceptor : Interceptor {
		private val sizes = listOf(50, 100, 200, 512, 1024, 4096)

		override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
			val request = chain.request
			val width = chain.size.width
			val newRequest = if (width is Dimension.Pixels && request.data is String) {
				val url = (request.data as String).replace(
					Regex("[?&]size=[0-9]+"), ""
				)

				val targetSize = sizes.minBy { abs(it - width.px) }.toString()

				val uri = url.toUri()
				val idParam = uri.getQueryParameter("id")
				// account ids can be identical between servers, so cache keys are namespaced
				val accountPrefix = accountStore.coverCachePrefix(accountId)
				val baseKey = idParam?.let { accountPrefix + it } ?: request.diskCacheKey

				// servers with server side image sizing (ABS) get a fixed width bucket in the URL,
				// everyone else keeps the historical `size` query parameter
				val serverSizedUrl = sessionManager.api.resizeCoverArtUrl(url, width.px)
				val sized = sizedCoverArtUrl(
					baseUrl = url,
					subsonicTargetSize = targetSize,
					serverSizedUrl = serverSizedUrl,
					coverArtId = idParam
				)
				val sizedCacheKey = accountPrefix + sized.cacheKey

				val diskCache = caches.diskCache
				val (finalData, finalCacheKey) = when {
					diskCache.openSnapshot(sizedCacheKey)?.use { true } == true -> {
						sized.url.toUri() to sizedCacheKey
					}

					baseKey != null && diskCache.openSnapshot(baseKey)?.use { true } == true -> {
						request.data to baseKey
					}

					else -> {
						sized.url.toUri() to sizedCacheKey
					}
				}

				val builder = request.newBuilder().data(finalData)
				request.memoryCacheKey?.let {
					builder.memoryCacheKey(finalCacheKey)
				}
				request.diskCacheKey?.let {
					builder.diskCacheKey(finalCacheKey)
				}
				builder.build()
			} else {
				request
			}
			return chain.withRequest(newRequest).proceed()
		}
	}

	private inner class LocalCoverInterceptor : Interceptor {
		override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
			val request = chain.request
			val coverId = (request.data as? String)
				?.toUri()
				?.getQueryParameter("id")
				?: request.diskCacheKey
					?.substringAfter("|", missingDelimiterValue = request.diskCacheKey ?: "")
					?.substringBefore("#size=")

			val file = coverId?.let(storageManager::getCoverArtFile)
				?: return chain.proceed()

			return chain.withRequest(
				request.newBuilder()
					.data(file)
					.diskCachePolicy(CachePolicy.DISABLED)
					.build()
			).proceed()
		}
	}

	private val sizeInterceptor = SizeInterceptor()
	private val localCoverInterceptor = LocalCoverInterceptor()

	private companion object {
		const val IMAGE_REQUESTS_PER_HOST = 4
	}

	val coilImageLoader: ImageLoader by lazy { getImageLoader() }
	val staticCoilImageLoader: ImageLoader by lazy { getStaticImageLoader() }

	private fun getImageLoader(): ImageLoader {
		return ImageLoader.Builder(context)
			.components {
				add(networkFetcher)
				add(localCoverInterceptor)
				add(sizeInterceptor)
			}
			.diskCache { caches.diskCache }
			.memoryCache { caches.memoryCache }
			.crossfade(true)
			.build()
	}

	/**
	 * image loader which doesn't animate GIFs
	 *
	 * only used in `BlendBackground.kt` right now
	 */
	private fun getStaticImageLoader(): ImageLoader {
		return ImageLoader.Builder(context)
			.serviceLoaderEnabled(false)
			.components {
				add(networkFetcher)
				add(localCoverInterceptor)
				add(sizeInterceptor)
			}
			.diskCache { caches.diskCache }
			.memoryCache { caches.memoryCache }
			.crossfade(true)
			.build()
	}
}
