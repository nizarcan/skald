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
	namespace = "ncan.skald.core.widgets"
}

dependencies {
	implementation(libs.androidx.glance.appwidget)
	implementation(libs.androidx.glance.material3)
	implementation(libs.coil.compose)
}
