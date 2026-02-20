package com.globalpayments.tokens.utils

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