package com.example.util

import android.util.Base64
import java.net.URLDecoder
import java.net.URLEncoder

object EncodingUtils {

    fun encodeBase64(input: String): String {
        return try {
            Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        } catch (e: Exception) {
            "Error encoding Base64: ${e.message}"
        }
    }

    fun decodeBase64(input: String): String {
        return try {
            val decodedBytes = Base64.decode(input.trim(), Base64.DEFAULT)
            String(decodedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            "⚠️ Invalid Base64 string: ${e.message}"
        }
    }

    fun encodeHex(input: String): String {
        return try {
            input.toByteArray(Charsets.UTF_8).joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            "Error encoding Hex: ${e.message}"
        }
    }

    fun decodeHex(input: String): String {
        return try {
            val cleanHex = input.replace(" ", "").replace("0x", "").trim()
            if (cleanHex.length % 2 != 0) return "⚠️ Hex string must have an even number of characters."
            val bytes = ByteArray(cleanHex.length / 2)
            for (i in cleanHex.indices step 2) {
                val byteVal = cleanHex.substring(i, i + 2).toInt(16)
                bytes[i / 2] = byteVal.toByte()
            }
            String(bytes, Charsets.UTF_8)
        } catch (e: Exception) {
            "⚠️ Invalid Hex string: ${e.message}"
        }
    }

    fun encodeUrl(input: String): String {
        return try {
            URLEncoder.encode(input, "UTF-8")
        } catch (e: Exception) {
            "Error URL encoding: ${e.message}"
        }
    }

    fun decodeUrl(input: String): String {
        return try {
            URLDecoder.decode(input, "UTF-8")
        } catch (e: Exception) {
            "⚠️ Error URL decoding: ${e.message}"
        }
    }

    fun encodeBinary(input: String): String {
        return try {
            input.toCharArray().joinToString(" ") { char ->
                Integer.toBinaryString(char.code).padStart(8, '0')
            }
        } catch (e: Exception) {
            "Error encoding Binary: ${e.message}"
        }
    }

    fun decodeBinary(input: String): String {
        return try {
            val clean = input.trim().split("\\s+".toRegex())
            val sb = StringBuilder()
            for (bin in clean) {
                if (bin.isEmpty()) continue
                val charVal = Integer.parseInt(bin, 2)
                sb.append(charVal.toChar())
            }
            sb.toString()
        } catch (e: Exception) {
            "⚠️ Invalid 8-bit binary format: ${e.message}"
        }
    }
}
