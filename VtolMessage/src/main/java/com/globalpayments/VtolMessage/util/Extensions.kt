package com.globalpayments.VtolMessage.util

import android.util.Log

fun ByteArray.logHexDump(title:String) { //Daee 27/09/2022
    val Step = 16
    Log.w("",title)
    Log.w("","===========================================================================================")
    for (n in this.indices step Step){
        var blockAsc = ""
        val block = this.copyOfRange(n, if(n + Step > this.size) this.size else n + Step).apply {
            toString(Charsets.UTF_8).forEach { if(it.isLetterOrDigit()) {
                blockAsc += it
            } else {
                blockAsc += "."
            }
            }
        }

        Log.w("","${(n+Step).toString().padStart(3,'0')} | ${
            block.joinToString(separator = " ",limit = Step	) {
                String.format("%02X", it)
            }.padEnd(47,' ')} | $blockAsc"
        )
    }
    Log.w("","===========================================================================================")
}

fun String.removeLastSemicolon():String {
    val index = lastIndexOf(";")
    return if (index != -1) {
        removeRange(index, index +1)
    } else {
        this
    }
}