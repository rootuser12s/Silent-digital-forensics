package com.example.util

import java.security.MessageDigest

object HashUtils {
    fun computeHash(input: String, algorithm: String): String {
        return try {
            val bytes = input.toByteArray(Charsets.UTF_8)
            val md = MessageDigest.getInstance(algorithm)
            val digest = md.digest(bytes)
            digest.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    fun computeAllHashes(input: String): Map<String, String> {
        return mapOf(
            "MD5" to computeHash(input, "MD5"),
            "SHA-1" to computeHash(input, "SHA-1"),
            "SHA-256" to computeHash(input, "SHA-256"),
            "SHA-512" to computeHash(input, "SHA-512")
        )
    }

    fun verifyHash(inputString: String, targetHash: String): HashVerificationResult {
        val targetClean = targetHash.trim().lowercase()
        if (targetClean.isEmpty()) return HashVerificationResult(false, "", "No target hash provided.")

        val md5 = computeHash(inputString, "MD5")
        val sha1 = computeHash(inputString, "SHA-1")
        val sha256 = computeHash(inputString, "SHA-256")
        val sha512 = computeHash(inputString, "SHA-512")

        return when {
            md5 == targetClean -> HashVerificationResult(true, "MD5", "Match verified against MD5 hash.")
            sha1 == targetClean -> HashVerificationResult(true, "SHA-1", "Match verified against SHA-1 hash.")
            sha256 == targetClean -> HashVerificationResult(true, "SHA-256", "Match verified against SHA-256 hash.")
            sha512 == targetClean -> HashVerificationResult(true, "SHA-512", "Match verified against SHA-512 hash.")
            else -> HashVerificationResult(false, "None", "❌ Hash does NOT match any standard digest (MD5, SHA-1, SHA-256, SHA-512) for the provided input.")
        }
    }
}

data class HashVerificationResult(
    val isMatch: Boolean,
    val matchedAlgorithm: String,
    val message: String
)
