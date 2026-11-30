/*
 * Skald, an Audiobookshelf client for Android (fork of Navic)
 * Copyright (c) 2026 paige
 * SPDX-License-Identifier: GPL-3.0-only
 */

plugins {
	alias(libs.plugins.skald.library)
}

android {
	namespace = "ncan.skald.core.common"
}

dependencies {
	implementation(libs.androidx.annotation)
}
