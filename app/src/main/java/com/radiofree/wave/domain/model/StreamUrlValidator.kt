package com.radiofree.wave.domain.model

import java.net.URI

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val message: String) : ValidationResult
}

/**
 * Valida entradas de estações manuais sem acoplamento com APIs de framework Android.
 */
object StreamUrlValidator {
    fun isValidHttpUrl(url: String?): Boolean {
        val trimmed = url?.trim().orEmpty()
        if (trimmed.isEmpty()) return false

        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase()
            (scheme == "http" || scheme == "https") && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    fun validateManualStation(name: String?, url: String?): ValidationResult {
        if (name.isNullOrBlank()) {
            return ValidationResult.Invalid("Informe um nome para a estação manual.")
        }
        if (url.isNullOrBlank()) {
            return ValidationResult.Invalid("Informe a URL do stream.")
        }
        if (!isValidHttpUrl(url)) {
            return ValidationResult.Invalid("A URL precisa começar com http:// ou https://.")
        }
        return ValidationResult.Valid
    }
}
