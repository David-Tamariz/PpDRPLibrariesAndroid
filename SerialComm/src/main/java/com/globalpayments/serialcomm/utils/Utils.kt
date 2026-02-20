package com.globalpayments.serialcomm.utils

import android.content.Context

fun sleep(timeMs: Long){
    val currentTimeMillis = System.currentTimeMillis()
    while (true){
        if(System.currentTimeMillis()-currentTimeMillis>= timeMs){
            break
        }
    }
}

fun readJsonFile(ctx: Context, fileName: String): String {
    val stream = ctx.assets.open(fileName)
    val size = stream.available()
    val buffer = ByteArray(size)
    stream.read(buffer)
    stream.close()
    val contents = String(buffer)
    return contents
}