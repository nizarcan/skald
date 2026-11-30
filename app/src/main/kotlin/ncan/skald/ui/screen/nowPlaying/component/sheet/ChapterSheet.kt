/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.nowPlaying.component.sheet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ncan.skald.R
import ncan.skald.domain.model.DomainChapter
import ncan.skald.icons.Icons
import ncan.skald.icons.filled.Play
import ncan.skald.util.toHoursMinutesSeconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterSheet(
	chapters: List<DomainChapter>,
	currentChapterIndex: Int,
	onChapterSelected: (Int) -> Unit,
	onDismissRequest: () -> Unit
) {
	ModalBottomSheet(
		onDismissRequest = onDismissRequest
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(bottom = 16.dp)
		) {
			Text(
				text = stringResource(R.string.title_chapters),
				style = MaterialTheme.typography.titleLarge,
				modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
			)

			LazyColumn(
				modifier = Modifier.fillMaxWidth(),
				verticalArrangement = Arrangement.spacedBy(2.dp)
			) {
				itemsIndexed(chapters) { index, chapter ->
					val isCurrent = index == currentChapterIndex

					ListItem(
						modifier = Modifier
							.fillMaxWidth()
							.clickable { onChapterSelected(index) },
						colors = ListItemDefaults.colors(
							containerColor = if (isCurrent) {
								MaterialTheme.colorScheme.secondaryContainer
							} else {
								MaterialTheme.colorScheme.surface
							}
						),
						leadingContent = {
							Icon(
								imageVector = Icons.Filled.Play,
								contentDescription = null,
								tint = if (isCurrent) {
									MaterialTheme.colorScheme.primary
								} else {
									MaterialTheme.colorScheme.onSurfaceVariant
								}
							)
						},
						supportingContent = {
							Text(
								text = "${chapter.start.toHoursMinutesSeconds()} · " +
									chapter.duration.toHoursMinutesSeconds()
							)
						},
						trailingContent = {
							Text(stringResource(R.string.info_chapter_number, index + 1))
						}
					) {
						Text(
							text = chapter.title,
							style = MaterialTheme.typography.bodyLarge,
							color = if (isCurrent) {
								MaterialTheme.colorScheme.primary
							} else {
								MaterialTheme.colorScheme.onSurface
							}
						)
					}
				}
			}
		}
	}
}
