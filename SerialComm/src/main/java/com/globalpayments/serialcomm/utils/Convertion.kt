package com.globalpayments.serialcomm.utils

import kotlin.experimental.xor

fun ByteArray.calcLrc():Byte {
    var i = 0
    val aux = this
    var lrc: Byte

    lrc = this[1]

    for(i in 2 until this.size){
        lrc = lrc xor aux[i]
    }
    return lrc
}

fun ByteArray.toAscii(): String {
    return this.joinToString(""){
        String.format("%02x", it)
    }
}