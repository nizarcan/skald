/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.nowPlaying.component.rows

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.koinInject
import ncan.skald.R
import ncan.skald.icons.Icons
import ncan.skald.icons.outlined.List
import ncan.skald.playback.PlayerRepository
import ncan.skald.ui.screen.nowPlaying.component.sheet.ChapterSheet

/**
 * Current audiobook chapter, tappable to open the chapter list.
 */
@Composable
fun NowPlayingChapterRow() {
	val player = koinInject<PlayerRepository>()
	val audiobookState by player.audiobookState.collectAsStateWithLifecycle()
	val chapter = audiobookState.currentChapter ?: return
	var showChapters by rememberSaveable { mutableStateOf(false) }

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp)
			.clickable { showChapters = true },
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp)
	) {
		Icon(
			imageVector = Icons.Outlined.List,
			contentDescription = stringResource(R.string.action_chapters),
			modifier = Modifier.size(18.dp),
			tint = MaterialTheme.colorScheme.onSurfaceVariant
		)
		Text(
			text = chapter.title,
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f)
		)
		Text(
			text = stringResource(
				R.string.info_chapter_of,
				audiobookState.chapterIndex + 1,
				audiobookState.chapters.size
			),
			style = MaterialTheme.typography.labelMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
	}

	if (showChapters) {
		ChapterSheet(
			chapters = audiobookState.chapters,
			currentChapterIndex = audiobookState.chapterIndex,
			onChapterSelected = { index ->
				player.seekToChapter(index)
				showChapters = false
			},
			onDismissRequest = { showChapters = false }
		)
	}
}
