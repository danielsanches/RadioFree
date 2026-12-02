package com.radiofree.wave.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamUrlValidatorTest {
    @Test
    fun `isValidHttpUrl accepts http and https with whitespace`() {
        assertTrue(StreamUrlValidator.isValidHttpUrl("http://stream.example.com:8000/live"))
        assertTrue(StreamUrlValidator.isValidHttpUrl("  HTTPS://radio.example.org/stream.mp3  "))
    }

    @Test
    fun `isValidHttpUrl rejects blank invalid scheme or missing host`() {
        assertFalse(StreamUrlValidator.isValidHttpUrl(null))
        assertFalse(StreamUrlValidator.isValidHttpUrl("   "))
        assertFalse(StreamUrlValidator.isValidHttpUrl("ftp://stream.example.com/live"))
        assertFalse(StreamUrlValidator.isValidHttpUrl("not a url"))
        assertFalse(StreamUrlValidator.isValidHttpUrl("https:///only-path"))
    }

    @Test
    fun `validateManualStation rejects blank name`() {
        val result = StreamUrlValidator.validateManualStation("   ", "https://example.com/stream")
        assertEquals(
            ValidationResult.Invalid("Informe um nome para a estação manual."),
            result,
        )
    }

    @Test
    fun `validateManualStation rejects blank url`() {
        val result = StreamUrlValidator.validateManualStation("Rádio Caipira", " ")
        assertEquals(
            ValidationResult.Invalid("Informe a URL do stream."),
            result,
        )
    }

    @Test
    fun `validateManualStation rejects invalid url scheme`() {
        val result = StreamUrlValidator.validateManualStation("Rádio Caipira", "ftp://example.com/a.mp3")
        assertEquals(
            ValidationResult.Invalid("A URL precisa começar com http:// ou https://."),
            result,
        )
    }

    @Test
    fun `validateManualStation accepts valid name and http url`() {
        val result = StreamUrlValidator.validateManualStation("Rádio Caipira", "https://example.com/a.mp3")
        assertEquals(ValidationResult.Valid, result)
    }
}
