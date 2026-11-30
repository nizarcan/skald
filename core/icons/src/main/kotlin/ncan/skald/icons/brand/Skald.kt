/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.icons.brand

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import ncan.skald.icons.Icons

/** The Skald mark: an "S" of two stacked arcs ending in round note heads. */
val Icons.Brand.Skald: ImageVector
	get() {
		if (_Skald != null) {
			return _Skald!!
		}
		_Skald = ImageVector.Builder(
			name = "Brand.Skald",
			defaultWidth = 108.dp,
			defaultHeight = 108.dp,
			viewportWidth = 108f,
			viewportHeight = 108f
		).apply {
			path(
				stroke = SolidColor(Color.White),
				strokeLineWidth = 7.6f,
				strokeLineCap = StrokeCap.Round
			) {
				moveTo(68.01f, 27.09f)
				arcTo(17.1f, 17.1f, 0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 54f, y1 = 54f)
				arcTo(17.1f, 17.1f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 39.99f, y1 = 80.91f)
			}
			path(fill = SolidColor(Color.White)) { circle(68.01f, 27.09f, 11.02f) }
			path(fill = SolidColor(Color.White)) { circle(39.99f, 80.91f, 11.02f) }
		}.build()

		return _Skald!!
	}

private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
	moveTo(cx - r, cy)
	arcToRelative(r, r, 0f, isMoreThanHalf = true, isPositiveArc = false, dx1 = 2 * r, dy1 = 0f)
	arcToRelative(r, r, 0f, isMoreThanHalf = true, isPositiveArc = false, dx1 = -2 * r, dy1 = 0f)
	close()
}

@Suppress("ObjectPropertyName")
private var _Skald: ImageVector? = null
