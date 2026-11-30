/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.model.snackbars

import android.content.Context
import androidx.annotation.StringRes

data class PlayerEvent(
	@StringRes val resource: Int,
	val args: List<Any> = emptyList(),
	@StringRes val actionLabelRes: Int? = null,
	val onAction: ((Context) -> Unit)? = null
)
