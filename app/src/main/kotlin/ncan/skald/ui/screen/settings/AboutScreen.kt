/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.screen.settings

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import coil3.ImageLoader
import coil3.compose.AsyncImage
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.koin.compose.koinInject
import ncan.skald.BuildConfig
import ncan.skald.R
import ncan.skald.designsystem.theme.defaultFont
import ncan.skald.di.LocalSizeClass
import ncan.skald.icons.Icons
import ncan.skald.icons.outlined.Code
import ncan.skald.preferences.PreferenceManager
import ncan.skald.ui.component.common.MarqueeText
import ncan.skald.ui.component.common.SegmentedListItemDefaults
import ncan.skald.ui.component.dialog.LinkConfirmationDialog
import ncan.skald.ui.component.layout.NestedTopBar
import ncan.skald.ui.component.layout.NestedTopBarDefaults
import ncan.skald.ui.screen.settings.component.SettingsGroup
import ncan.skald.ui.screen.settings.component.SettingsGroupDefaults
import ncan.skald.ui.screen.settings.component.SettingsLinkItem
import ncan.skald.ui.screen.settings.component.SettingsToggleItem
import kotlin.random.Random

private const val GITHUB_BASE_URL = "https://github.com/nizarcan/skald"
private const val UPSTREAM_BASE_URL = "https://codeberg.org/paige/Navic"

@Composable
fun SettingsAboutScreen() {
	val preferenceManager = koinInject<PreferenceManager>()

	val sizeClass = LocalSizeClass.current
	val hideBack = sizeClass.widthSizeClass >= WindowWidthSizeClass.Medium

	var linkToOpen by rememberSaveable { mutableStateOf<String?>(null) }

	Scaffold(
		topBar = {
			NestedTopBar(
				title = { Text(stringResource(R.string.title_about)) },
				navigationAction = {
					if (!hideBack) {
						NestedTopBarDefaults.NavigationAction()
					}
				}
			)
		}
	) { innerPadding ->
		Column(
			modifier = Modifier
				.padding(innerPadding)
				.verticalScroll(rememberScrollState())
				.padding(horizontal = 16.dp),
			verticalArrangement = Arrangement.spacedBy(SettingsGroupDefaults.GapBetweenGroups)
		) {
			AboutHeader()

			if (!BuildConfig.FDROID) {
				SettingsGroup {
					SettingsToggleItem(
						content = { Text(stringResource(R.string.option_check_for_updates)) },
						supportingContent = { Text(stringResource(R.string.subtitle_check_for_updates)) },
						checked = preferenceManager.checkForUpdates,
						onCheckedChange = { preferenceManager.checkForUpdates = it }
					)
				}
			}

			DeveloperList()


			// TODO: make this less ass
			if (BuildConfig.GIT_COMMIT_HASH != "unknown") {
				val commitLink = "$GITHUB_BASE_URL/commit/${BuildConfig.GIT_COMMIT_HASH}"
				val branchName = BuildConfig.GIT_BRANCH_NAME
				val commitAuthor = BuildConfig.GIT_COMMIT_AUTHOR

				SettingsGroup(title = { Text(stringResource(R.string.title_build_info)) }) {
					SettingsLinkItem(
						link = commitLink,
						shapes = SegmentedListItemDefaults.segmentedShapes(index = 0, count = 4),
						content = { Text(stringResource(R.string.title_commit_hash)) },
						supportingContent = { Text(BuildConfig.GIT_COMMIT_HASH.slice(0..6)) }
					)
					SettingsLinkItem(
						link = commitLink,
						shapes = SegmentedListItemDefaults.segmentedShapes(index = 1, count = 4),
						content = { Text(stringResource(R.string.title_commit_message)) },
						supportingContent = {
							Text(
								text = BuildConfig.GIT_COMMIT_MESSAGE.split("\n").firstOrNull()
									?: "unknown",
								maxLines = 1,
								overflow = TextOverflow.Ellipsis
							)
						}
					)
					SettingsLinkItem(
						link = "$GITHUB_BASE_URL/tree/$branchName",
						shapes = SegmentedListItemDefaults.segmentedShapes(index = 2, count = 4),
						content = { Text(stringResource(R.string.title_branch_name)) },
						supportingContent = { Text(BuildConfig.GIT_BRANCH_NAME) }
					)
					SettingsLinkItem(
						link = "$GITHUB_BASE_URL/commits/$branchName/?author=$commitAuthor",
						shapes = SegmentedListItemDefaults.segmentedShapes(index = 3, count = 4),
						content = { Text(stringResource(R.string.title_commit_author)) },
						supportingContent = { Text(commitAuthor) }
					)
				}
			}

			Blurb()
		}
	}

	LinkConfirmationDialog(
		linkToOpen = linkToOpen,
		onDismissRequest = { linkToOpen = null }
	)
}

@Composable
private fun AboutHeader() {
	val context = LocalContext.current
	val packageInfo = remember {
		context.packageManager.getPackageInfo(context.packageName, 0)
	}

	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(top = 12.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(12.dp)
	) {
		AppIcon(
			modifier = Modifier
				.size(80.dp)
				.clip(CircleShape)
		)

		Column(
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.spacedBy(8.dp)
		) {
			Text(
				text = stringResource(R.string.app_name),
				style = MaterialTheme.typography.titleLarge,
				fontWeight = FontWeight.Medium
			)
			Text(
				text = packageInfo.versionName.toString(),
				style = MaterialTheme.typography.labelLarge,
				color = MaterialTheme.colorScheme.primary,
				fontFamily = defaultFont(round = 100f),
				fontWeight = FontWeight.Medium
			)
		}

		Row(
			horizontalArrangement = Arrangement.SpaceEvenly,
			modifier = Modifier
				.fillMaxWidth()
				.padding(16.dp)
		) {
			IconLinkButton(
				icon = Icons.Outlined.Code,
				contentDescription = stringResource(R.string.title_github),
				link = GITHUB_BASE_URL
			)
		}
	}
}

@Composable
private fun AppIcon(
	modifier: Modifier = Modifier
) {
	val context = LocalContext.current
	val bitmap = remember {
		context.applicationInfo.loadIcon(context.packageManager)
			.toBitmap(500, 500, Bitmap.Config.ARGB_8888)
			.asImageBitmap()
	}

	Image(
		bitmap = bitmap,
		contentDescription = null,
		modifier = modifier
	)
}

@Composable
private fun IconLinkButton(
	link: String,
	icon: ImageVector,
	contentDescription: String
) {
	var linkToOpen by rememberSaveable { mutableStateOf<String?>(null) }

	FilledTonalIconButton(
		modifier = Modifier
			.size(IconButtonDefaults.mediumContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide)),
		shapes = IconButtonDefaults.shapes(),
		onClick = { linkToOpen = link }
	) {
		Icon(
			imageVector = icon,
			contentDescription = contentDescription
		)
	}

	LinkConfirmationDialog(
		linkToOpen = linkToOpen,
		onDismissRequest = { linkToOpen = null }
	)
}

@Composable
private fun DeveloperList() {
	SettingsGroup(title = { Text(stringResource(R.string.title_developer_list)) }) {
		DeveloperListItem(
			name = "Nizar Can",
			link = "https://github.com/nizarcan",
			roles = persistentListOf("Skald maintainer"),
			avatarUrl = "https://github.com/nizarcan.png",
			shapes = SegmentedListItemDefaults.segmentedShapes(index = 0, count = 7)
		)
		DeveloperListItem(
			name = "paige",
			link = "https://paige.moe/",
			roles = persistentListOf("Navic creator", "Designer", "Infra"),
			avatarUrl = "https://codeberg.org/paige.png",
			shapes = SegmentedListItemDefaults.segmentedShapes(index = 1, count = 7)
		)
		DeveloperListItem(
			name = "Nightdavisao",
			link = "https://codeberg.org/Nightdavisao",
			roles = persistentListOf("Navic", "Developer", "Backend", "Playback"),
			avatarUrl = "https://codeberg.org/Nightdavisao.png",
			shapes = SegmentedListItemDefaults.segmentedShapes(index = 2, count = 7)
		)
		DeveloperListItem(
			name = "Heropowwa",
			link = "https://codeberg.org/Heropowwa",
			roles = persistentListOf("Navic", "Developer", "Backend", "Jellyfin"),
			avatarUrl = "https://codeberg.org/Heropowwa.png",
			shapes = SegmentedListItemDefaults.segmentedShapes(index = 3, count = 7)
		)
		DeveloperListItem(
			name = "Nick",
			link = "https://zt64.dev/",
			roles = persistentListOf("Navic", "Subsonic library"),
			avatarUrl = "https://github.com/zt64.png",
			shapes = SegmentedListItemDefaults.segmentedShapes(index = 4, count = 7)
		)
		DeveloperListItem(
			name = "lívia",
			link = "https://codeberg.org/livia",
			roles = persistentListOf("Navic", "Build server"),
			avatarUrl = "https://codeberg.org/livia.png",
			shapes = SegmentedListItemDefaults.segmentedShapes(index = 5, count = 7)
		)
		SettingsLinkItem(
			content = { Text(stringResource(R.string.action_view_all_contributors)) },
			link = "$UPSTREAM_BASE_URL/activity/contributors",
			shapes = SegmentedListItemDefaults.segmentedShapes(index = 6, count = 7)
		)
	}
}

@Composable
private fun DeveloperListItem(
	name: String,
	link: String,
	roles: ImmutableList<String>,
	avatarUrl: String,
	shapes: ListItemShapes
) {
	SettingsLinkItem(
		link = link,
		content = { Text(name) },
		supportingContent = { MarqueeText(roles.joinToString(" • ")) },
		leadingContent = {
			AsyncImage(
				model = avatarUrl,
				imageLoader = koinInject<ImageLoader>(),
				modifier = Modifier
					.size(48.dp)
					.clip(CircleShape),
				contentDescription = null
			)
		},
		shapes = shapes
	)
}

@Composable
private fun Blurb() {
	var seed by rememberSaveable { mutableIntStateOf(0) }
	val text = rememberSaveable(seed) {
		persistentListOf(
			"Built on Navic, with love",
			"Every story deserves a teller",
			"Just one more chapter…",
			"Hwæt!",
			"Sing, O skald, of the long commute",
			"Bookmarks are just save points",
			"The sagas were audiobooks first"
		).shuffled().random(Random(seed = seed))
	}
	Text(
		text = text,
		style = MaterialTheme.typography.labelSmall,
		fontStyle = FontStyle.Italic,
		color = MaterialTheme.colorScheme.onSurfaceVariant,
		textAlign = TextAlign.Center,
		modifier = Modifier
			.padding(bottom = 10.dp)
			.fillMaxWidth()
			.clickable(interactionSource = null, indication = null) {
				seed++
			}
	)
}
