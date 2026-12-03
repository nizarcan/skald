package ncan.skald.playback.exoplayer.impl.listeners

import android.content.Context
import androidx.media3.common.Player
import ncan.skald.discord.CoverArtUploadManager
import ncan.skald.preferences.PreferenceManager
import ncan.skald.domain.repository.AlbumRepository
import ncan.skald.domain.repository.SongRepository

@Suppress("UNUSED_PARAMETER")
class ExoDiscordIntegrationImpl(
	val player: Player,
	context: Context,
	preferenceManager: PreferenceManager,
	songRepository: SongRepository,
	albumRepository: AlbumRepository,
	coverArtUploadManager: CoverArtUploadManager
) : ExoDiscordIntegration
