/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 Nizar Can
 * SPDX-License-Identifier: GPL-3.0-only
 */

package ncan.skald.domain.audiobook

/**
 * Converts the book descriptions coming from Audiobookshelf (raw HTML) into plain text so they can
 * be rendered by Compose safely, without a WebView.
 */
fun htmlToPlainText(html: String?): String? {
	if (html.isNullOrBlank()) return null

	var text = html
		.replace(Regex("(?is)<(script|style)[^>]*>.*?</\\1>"), "")
		.replace(Regex("(?i)<br\\s*/?>|</p\\s*>|</div\\s*>|</li\\s*>|</h[1-6]\\s*>"), "\n")
		.replace(Regex("<[^>]+>"), "")

	text = text
		.replace("&nbsp;", " ")
		.replace("&amp;", "&")
		.replace("&lt;", "<")
		.replace("&gt;", ">")
		.replace("&quot;", "\"")
		.replace("&#39;", "'")
		.replace("&apos;", "'")
		.replace("&mdash;", "—")
		.replace("&ndash;", "–")
		.replace("&hellip;", "…")
		.replace(Regex("&#(\\d+);")) { match ->
			match.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: ""
		}

	return text
		.lines()
		.joinToString("\n") { it.trim() }
		.replace(Regex("\n{3,}"), "\n\n")
		.trim()
		.ifBlank { null }
}
