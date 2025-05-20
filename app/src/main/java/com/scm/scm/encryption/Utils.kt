package com.scm.scm.encryption

import android.content.Context
import android.util.Base64
import com.scm.scm.presentation.activities.MainActivity
import java.security.MessageDigest


fun stringToBase64(input : String) : String {
    val data = input.toByteArray(Charsets.UTF_8)
    return Base64.encodeToString(data , Base64.NO_WRAP)
}

fun stringToBase64UrlSafe(input : String) : String {
    val data = input.toByteArray(Charsets.UTF_8)
    return Base64.encodeToString(data , Base64.URL_SAFE or Base64.NO_WRAP)
}

fun sha256(input: String): String {
    val bytes = input.toByteArray(Charsets.UTF_8)
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    return digest.joinToString("") { "%02x".format(it) }
}

fun sha256(input: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val hashBytes = digest.digest(input)
    return hashBytes.joinToString("") { "%02x".format(it) }
}

