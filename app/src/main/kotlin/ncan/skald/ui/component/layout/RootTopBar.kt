/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.ui.component.layout

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import org.koin.compose.koinInject
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import org.koin.compose.viewmodel.koinViewModel
import ncan.skald.R
import ncan.skald.di.LocalNavStack
import ncan.skald.domain.manager.session.SessionManager
import ncan.skald.domain.model.settings.NavbarConfig
import ncan.skald.domain.model.settings.NavbarTab
import ncan.skald.icons.Icons
import ncan.skald.icons.outlined.AccountCircle
import ncan.skald.icons.outlined.LibraryBooks
import ncan.skald.icons.outlined.LibraryMusic
import ncan.skald.icons.outlined.Search
import ncan.skald.ui.component.common.TooltipBox
import ncan.skald.ui.component.sheet.AccountSheet
import ncan.skald.ui.core.UiState
import ncan.skald.ui.navigation.Screen
import ncan.skald.ui.screen.settings.viewmodel.NavtabsViewModel

@Composable
fun RootTopBar(
	title: @Composable () -> Unit,
	scrollBehavior: TopAppBarScrollBehavior,
	actions: @Composable RowScope.() -> Unit = {},
) {
	val navViewModel = koinViewModel<NavtabsViewModel>()
	val navState by navViewModel.state.collectAsStateWithLifecycle()
	val navConfig = (navState as? UiState.Success)?.data

	MediumFlexibleTopAppBar(
		title = {
			CompositionLocalProvider(
				LocalTextStyle provides when (LocalTextStyle.current) {
					MaterialTheme.typography.headlineMedium -> MaterialTheme.typography.headlineSmall
					else -> MaterialTheme.typography.titleLarge
				}
			) {
				title()
			}
		},
		actions = {
			actions()
			Actions(navConfig = navConfig)
		},
		scrollBehavior = scrollBehavior,
		colors = TopAppBarDefaults.topAppBarColors(
			scrolledContainerColor = MaterialTheme.colorScheme.surface
		),
	)
}

@Composable
private fun Actions(
	navConfig: NavbarConfig?,
) {
	val backStack = LocalNavStack.current
	val sessionManager = koinInject<SessionManager>()
	val isAudiobookServer = sessionManager.audiobooks != null

	val isSearchEnabled = !isAudiobookServer && navConfig?.tabs?.any {
		it.id == NavbarTab.Id.SEARCH && it.visible
	} == true

	var accountSheetOpen by rememberSaveable { mutableStateOf(false) }

	if (!isSearchEnabled) {
		TooltipBox(stringResource(R.string.title_search)) {
			IconButton(
				onClick = dropUnlessResumed {
					if (isAudiobookServer) {
						backStack.add(Screen.AudiobookSearch(nested = true))
					} else {
						backStack.add(Screen.Search(nested = true))
					}
				}
			) {
				Icon(
					imageVector = Icons.Outlined.Search,
					contentDescription = stringResource(R.string.title_search)
				)
			}
		}
	}

	TooltipBox(stringResource(R.string.title_account)) {
		IconButton(onClick = {
			accountSheetOpen = true
		}) {
			BadgedBox(
				badge = {
					Badge(
						containerColor = MaterialTheme.colorScheme.primary,
						contentColor = MaterialTheme.colorScheme.onPrimary
					) {
						Icon(
							imageVector = if (isAudiobookServer) {
								Icons.Outlined.LibraryBooks
							} else {
								Icons.Outlined.LibraryMusic
							},
							contentDescription = null,
							modifier = Modifier.size(10.dp)
						)
					}
				}
			) {
				Icon(
					imageVector = Icons.Outlined.AccountCircle,
					contentDescription = stringResource(R.string.title_account)
				)
			}
		}
	}

	if (accountSheetOpen) {
		AccountSheet(onDismissRequest = { accountSheetOpen = false })
	}
}
