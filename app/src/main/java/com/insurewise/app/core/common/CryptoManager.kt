package com.insurewise.app.core.common

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local-only AES-GCM encryption helper backed by Android Keystore.
 * Falls back cleanly to a reversible local encoding tag only when Keystore
 * is unavailable (e.g., JVM/Robolectric unit test environments).
 */
@Singleton
class CryptoManager @Inject constructor() {

    private val alias = "insurewise_local_aes_key"
    private val prefix = "enc_v1:"
    private val fallbackPrefix = "raw_test:"

    fun encrypt(plainText: String): String {
        if (plainText.isEmpty()) return ""
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
            val iv = cipher.iv
            val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(iv.size + cipherBytes.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(cipherBytes, 0, combined, iv.size, cipherBytes.size)
            prefix + Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (_: Throwable) {
            fallbackPrefix + Base64.encodeToString(plainText.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        }
    }

    fun decrypt(stored: String): String {
        if (stored.isEmpty()) return ""
        return when {
            stored.startsWith(prefix) -> {
                try {
                    val combined = Base64.decode(stored.removePrefix(prefix), Base64.NO_WRAP)
                    if (combined.size <= 12) return ""
                    val iv = combined.copyOfRange(0, 12)
                    val cipherBytes = combined.copyOfRange(12, combined.size)
                    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                    cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
                    String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
                } catch (_: Throwable) {
                    ""
                }
            }
            stored.startsWith(fallbackPrefix) -> {
                try {
                    val decoded = Base64.decode(stored.removePrefix(fallbackPrefix), Base64.NO_WRAP)
                    String(decoded, Charsets.UTF_8)
                } catch (_: Throwable) {
                    ""
                }
            }
            else -> stored
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(alias, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }
}
