package com.radiofree.wave.domain.model

/**
 * Estação persistida na biblioteca local (favorita remota ou rádio manual).
 */
data class LibraryStation(
    val uuid: String,
    val isLocal: Boolean,
    val isOrphaned: Boolean,
    val metadata: Station,
    val updatedAtEpochMs: Long,
)
