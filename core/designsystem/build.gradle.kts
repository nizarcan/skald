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
	namespace = "ncan.skald.core.designsystem"
}

dependencies {
	implementation(project(":core:preferences"))
	implementation(project(":core:common"))

	implementation(libs.compose.runtime)
	implementation(libs.compose.foundation)
	implementation(libs.compose.ui)
	implementation(libs.compose.material3)
	implementation(libs.koin.core)
	implementation(libs.koin.android)
	implementation(libs.koin.compose)
	implementation(libs.materialKolor)
}
