/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.genre

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ncan.skald.di.LocalBottomBarScrollManager
import ncan.skald.di.LocalSizeClass
import ncan.skald.preferences.PreferenceManager
import ncan.skald.domain.manager.session.DownloadManager
import ncan.skald.domain.model.DomainAlbumListType
import ncan.skald.domain.model.DomainSong
import ncan.skald.domain.model.DomainSongCollection
import ncan.skald.domain.model.DomainSongListType
import ncan.skald.domain.model.settings.BottomBarVisibilityMode
import ncan.skald.playback.PlayerRepository
import ncan.skald.ui.component.dialog.DeleteDownloadTarget
import ncan.skald.ui.component.dialog.rememberDownloadDeletionHandler
import ncan.skald.ui.component.dialog.QueueDuplicateDialog
import ncan.skald.ui.component.dialog.ShareSheet
import ncan.skald.ui.component.layout.NestedTopBar
import ncan.skald.ui.component.layout.PullToRefreshBox
import ncan.skald.ui.component.layout.RootBottomBar
import ncan.skald.ui.component.snackbar.ErrorSnackBar
import ncan.skald.ui.core.UiState
import ncan.skald.ui.screen.album.viewmodel.AlbumListViewModel
import ncan.skald.ui.screen.genre.component.GenreDetailScreenContent
import ncan.skald.ui.screen.song.viewmodel.SongListViewModel

@Composable
fun GenreDetailScreen(
	genreName: String
) {
	val preferenceManager = koinInject<PreferenceManager>()
	val player = koinInject<PlayerRepository>()
	val downloadManager = koinInject<DownloadManager>()

	val songsViewModel = koinViewModel<SongListViewModel>(
		key = "genre_detail_songs_$genreName",
		parameters = { parametersOf(DomainSongListType.ByGenre(genreName)) }
	)
	val songsState by songsViewModel.uiState.collectAsStateWithLifecycle()
	val songsLazyItems = songsState.data?.items?.collectAsLazyPagingItems() ?: return

	val albumsViewModel = koinViewModel<AlbumListViewModel>(
		key = "genre_detail_albums_$genreName",
		parameters = { parametersOf(DomainAlbumListType.ByGenre(genreName)) }
	)
	val albumsState by albumsViewModel.uiState.collectAsStateWithLifecycle()
	val albumsLazyItems = albumsState.data?.items?.collectAsLazyPagingItems() ?: return

	val allDownloads by downloadManager.allDownloads.collectAsStateWithLifecycle(
		initialValue = emptyList()
	)
	val isReachable by songsViewModel.isReachable.collectAsStateWithLifecycle()

	var shareId by rememberSaveable { mutableStateOf<String?>(null) }
	var songToQueue by remember { mutableStateOf<DomainSong?>(null) }
	val downloadDeletionHandler = rememberDownloadDeletionHandler()

	Scaffold(
		topBar = { NestedTopBar({ Text(genreName) }) },
		bottomBar = {
			val sizeClass = LocalSizeClass.current
			val scrollManager = LocalBottomBarScrollManager.current
			val preferVisible =
				preferenceManager.bottomBarVisibilityMode == BottomBarVisibilityMode.AllScreens
			if (sizeClass.widthSizeClass < WindowWidthSizeClass.Medium && preferVisible) {
				RootBottomBar(scrolled = scrollManager.isTriggered)
			}
		}
	) { innerPadding ->
		PullToRefreshBox(
			modifier = Modifier
				.padding(top = innerPadding.calculateTopPadding())
				.background(MaterialTheme.colorScheme.surface),
			finished = albumsState !is UiState.Loading &&
				songsState !is UiState.Loading,
			onRefresh = {
				albumsViewModel.refreshAlbums(true)
				songsViewModel.refreshSongs(true)
			},
			key = listOf(albumsState, songsState)
		) {
			GenreDetailScreenContent(
				genreName = genreName,
				innerPadding = innerPadding,
				onSetShareId = { shareId = it },
				isOnline = isReachable,

				songs = songsLazyItems,
				selectedSong = songsState.data?.selected,
				selectedSongRating = songsState.data?.selected?.userRating ?: 0,
				allDownloads = allDownloads,
				onSelectSong = {
					songsViewModel.selected = it
				},
				onClearSongSelection = { songsViewModel.clear() },
				onAddSongStar = { songsViewModel.starSong(true) },
				onRemoveSongStar = { songsViewModel.starSong(false) },
				onPlaySongNext = { song ->
					if (player.checkDuplicate(song.id, preferenceManager)) {
						songToQueue = song
					} else {
						player.playNextSingle(song)
					}
				},
				onAddSongToQueue = { song ->
					if (player.checkDuplicate(song.id, preferenceManager)) {
						songToQueue = song
					} else {
						player.addToQueueSingle(song)
					}
				},
				onPlaySong = { index ->
					player.playNow(songsLazyItems.itemSnapshotList.items, index)
				},
				onSetSongRating = { songsViewModel.rateSelectedSong(it) },
				onDownloadSong = { downloadManager.downloadSong(it.id) },
				onCancelDownloadSong = { song ->
					downloadManager.cancelDownload(song.id)
				},
				onDeleteDownloadSong = { song ->
					downloadDeletionHandler.requestDelete(DeleteDownloadTarget.Single(song.id, song.title))
				},

				albumsState = albumsLazyItems,
				selectedAlbum = albumsState.data?.selected,
				selectedAlbumIsStarred = albumsState.data?.selected?.starredAt != null,
				selectedAlbumRating = albumsState.data?.selected?.userRating ?: 0,
				onSelectAlbum = {
					albumsViewModel.selected = it
				},
				onClearAlbumSelection = {
					albumsViewModel.selected = null
				},
				onStarSelectedAlbum = { albumsViewModel.starAlbum(it) },
				onPlayAlbumNext = { albumsState.data?.selected.let { player.playNext(it as DomainSongCollection) } },
				onAddAlbumToQueue = { albumsState.data?.selected.let { player.appendQueue(it as DomainSongCollection) } },
				onRateSelectedAlbum = { albumsViewModel.setRating(it) },
			)
		}
	}

	val flattenedErrors = listOf(
		(albumsState as? UiState.Error)?.error,
		(songsState as? UiState.Error)?.error
	).mapNotNull { it?.stackTraceToString() }.takeIf { it.isNotEmpty() }?.joinToString("\n\n")

	ErrorSnackBar(
		error = flattenedErrors?.let { Error(it) },
		onClearError = {
			albumsViewModel.clearError()
			songsViewModel.clearError()
		}
	)

	ShareSheet(
		id = shareId,
		onDismissRequest = { shareId = null }
	)

	QueueDuplicateDialog(
		song = songToQueue,
		onDismissRequest = { songToQueue = null }
	)
}
