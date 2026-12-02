package com.radiofree.wave.playback

import androidx.media3.common.PlaybackException
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackErrorMapperTest {
    @Test
    fun `maps network http format and fallback codes into pt-BR messages`() {
        assertTrue(
            mapPlaybackErrorMessage(PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED)
                .contains("conexão"),
        )
        assertTrue(
            mapPlaybackErrorMessage(PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS)
                .contains("indisponível"),
        )
        assertTrue(
            mapPlaybackErrorMessage(PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED)
                .contains("não suportado"),
        )
        assertTrue(
            mapPlaybackErrorMessage(PlaybackException.ERROR_CODE_UNSPECIFIED)
                .contains("Não foi possível reproduzir"),
        )
    }
}
