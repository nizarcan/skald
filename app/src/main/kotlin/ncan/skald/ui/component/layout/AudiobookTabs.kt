/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.component.layout

import androidx.compose.ui.graphics.vector.ImageVector
import ncan.skald.R
import ncan.skald.icons.Icons
import ncan.skald.icons.filled.Download
import ncan.skald.icons.filled.Home
import ncan.skald.icons.filled.LibraryBooks
import ncan.skald.icons.outlined.Download
import ncan.skald.icons.outlined.Home
import ncan.skald.icons.outlined.LibraryBooks
import ncan.skald.ui.navigation.Screen

internal data class ShellTab(
	val destination: Screen,
	val iconFilled: ImageVector,
	val iconOutlined: ImageVector,
	val label: Int
)

internal val audiobookTabs: List<ShellTab> = listOf(
	ShellTab(
		destination = Screen.AudiobookHome(),
		iconFilled = Icons.Filled.Home,
		iconOutlined = Icons.Outlined.Home,
		label = R.string.title_home
	),
	ShellTab(
		destination = Screen.AudiobookLibrary(),
		iconFilled = Icons.Filled.LibraryBooks,
		iconOutlined = Icons.Outlined.LibraryBooks,
		label = R.string.title_library
	),
	ShellTab(
		destination = Screen.AudiobookDownloads(),
		iconFilled = Icons.Filled.Download,
		iconOutlined = Icons.Outlined.Download,
		label = R.string.title_downloads
	)
)
