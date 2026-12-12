package com.sendspindroid.sendspin.crypto

import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/**
 * Kotlin's own Base64 rather than `java.util.Base64`, which is API 26+ while
 * the Android minSdk is 24 (and core library desugaring does not supply it).
 * Same contract as `Base64.getUrlEncoder().withoutPadding()` and
 * `Base64.getUrlDecoder()`: no padding written, padding optional on read,
 * IllegalArgumentException on anything outside the URL-safe alphabet.
 */
@OptIn(ExperimentalEncodingApi::class) // stable since Kotlin 2.2; harmless there
actual object Base64Url {
    private val codec = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)

    actual fun encode(bytes: ByteArray): String = codec.encode(bytes)

    actual fun decodeOrNull(value: String): ByteArray? = try {
        codec.decode(value)
    } catch (_: IllegalArgumentException) {
        null
    }
}
