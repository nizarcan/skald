/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

plugins {
	alias(libs.plugins.skald.library)
	alias(libs.plugins.skald.library.compose)
}

android {
	namespace = "ncan.skald.core.icons"
}

dependencies {
	implementation(libs.compose.ui)
	implementation(libs.compose.runtime)
	implementation(libs.compose.foundation)
}
