/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.nowPlaying.component.rows

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import org.koin.compose.koinInject
import ncan.skald.R
import ncan.skald.di.LocalNavStack
import ncan.skald.domain.model.DomainExplicitStatus
import ncan.skald.playback.PlayerRepository
import ncan.skald.ui.component.common.MarqueeText
import ncan.skald.ui.component.common.SmallRatingRow
import ncan.skald.ui.navigation.Screen
import ncan.skald.ui.screen.nowPlaying.component.controls.NowPlayingMoreButton
import ncan.skald.ui.screen.nowPlaying.component.controls.NowPlayingStarButton
import ncan.skald.ui.util.InlineExplicitIconLarge
import ncan.skald.ui.util.appendArtists

@Composable
fun NowPlayingInfoRow(
	songIsStarred: Boolean,
	onSetSongIsStarred: (Boolean) -> Unit,
	songRating: Int,
	onSetSongRating: (Int) -> Unit
) {
	val backStack = LocalNavStack.current
	val player = koinInject<PlayerRepository>()
	val playerState by player.uiState.collectAsStateWithLifecycle()
	val song = playerState.currentSong
	Row(
		modifier = Modifier
			.padding(horizontal = 16.dp)
			.padding(bottom = 6.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp)
	) {
		AnimatedContent(
			targetState = song,
			transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
			modifier = Modifier.weight(1f)
		) { currentSong ->
			Column {
				currentSong?.let { song ->
					MarqueeText(
						text = buildAnnotatedString {
							append(song.title)
							if (song.explicitStatus == DomainExplicitStatus.Explicit) {
								append(" ")
								appendInlineContent("InlineExplicitIcon")
							}
						},
						inlineContent = InlineExplicitIconLarge,
						modifier = Modifier.clickable(onClick = dropUnlessResumed {
							song.albumId?.let {
								backStack.removeLastOrNull()

								val lastScreen = backStack.lastOrNull()
								val isSameAlbum =
									lastScreen is Screen.CollectionDetail && lastScreen.collectionId == song.albumId

								if (!isSameAlbum) {
									backStack.add(
										Screen.CollectionDetail(
											playerState.currentCollection?.id
												?: return@dropUnlessResumed
										)
									)
								}
							}
						}),
						style = MaterialTheme.typography.bodyLarge
							.copy(
								fontSize = MaterialTheme.typography.bodyLarge.fontSize * 1.1
							),
					)
				}
				val notPlayingString = stringResource(R.string.info_not_playing)
				MarqueeText(
					modifier = Modifier.clickable(
						currentSong != null,
						onClick = dropUnlessResumed {
							currentSong?.artistId?.let { id ->
								backStack.remove(Screen.NowPlaying)
								backStack.add(Screen.ArtistDetail(id))
							}
						}
					),
					style = MaterialTheme.typography.bodyMedium
						.copy(
							color = MaterialTheme.colorScheme.onSurfaceVariant,
							fontSize = MaterialTheme.typography.bodyMedium.fontSize * 1.1
						),
					text = buildAnnotatedString {
						if (currentSong != null) {
							appendArtists(
								artists = currentSong.artists,
								onClick = {
									backStack.remove(Screen.NowPlaying)
									backStack.add(Screen.ArtistDetail(it))
								}
							)
						} else {
							append(notPlayingString)
						}
					}
				)
				if (songRating != 0) {
					SmallRatingRow(
						rating = songRating,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
			}
		}
		Row(
			horizontalArrangement = Arrangement.spacedBy(10.dp)
		) {
			NowPlayingStarButton(
				songIsStarred = songIsStarred,
				onSetSongIsStarred = onSetSongIsStarred
			)
			NowPlayingMoreButton(
				songRating = songRating,
				onSetSongRating = onSetSongRating
			)
		}
	}
}
