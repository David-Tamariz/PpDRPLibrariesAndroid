package com.globalpayments.ppcommands.utils

import android.content.Context

fun readJsonFile(ctx: Context, fileName: String): String {
    val stream = ctx.assets.open(fileName)
    val size = stream.available()
    val buffer = ByteArray(size)
    stream.read(buffer)
    stream.close()
    val contents = String(buffer)
    return contents
}

fun ByteArray.toAscii(): String {
    return this.joinToString (""){
        String.format("%02X", it)
    }
}

fun String.toHex(): ByteArray {
    check(length % 2 == 0 ) { "Must have an even length" }
    return chunked(2)
        .map { it.toInt(16).toByte() }
        .toByteArray()
}