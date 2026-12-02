package com.radiofree.wave.playback

import androidx.media3.common.PlaybackException

/**
 * Traduz códigos de erro do Media3/ExoPlayer para mensagens amigáveis em pt-BR.
 */
fun mapPlaybackErrorMessage(errorCode: Int): String = when (errorCode) {
    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
    PlaybackException.ERROR_CODE_IO_UNSPECIFIED ->
        "Falha de conexão com o stream. Verifique sua internet."

    PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
    PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
        "Stream indisponível no servidor no momento."

    PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
    PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED,
    PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ->
        "Formato de áudio não suportado neste dispositivo."

    else -> "Não foi possível reproduzir esta estação."
}
