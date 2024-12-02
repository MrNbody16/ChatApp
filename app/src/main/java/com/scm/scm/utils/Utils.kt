package com.scm.scm.utils


fun generateRandomString(length: Int): String {
    val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    return (1..length)
        .map { chars.random() }
        .joinToString("")
}

fun generateRandomScm(length: Int) : String {
    val chars = "0123456789"
    return (1 .. length)
        .map { chars.random() }
        .joinToString("")
}