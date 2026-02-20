package com.globalpayments.VtolMessage

import android.util.Log
import java.nio.ByteBuffer
import java.nio.ByteOrder

enum class Header {
    LENGTH,
    REQ_RESPONSE
}

class FieldsHeader(
){
    companion object{
        const val REQUEST_RESPONSE = 1
        const val NO_REQUEST_RESPONSE = 0
    }

    val TAG = Header::class.java.name

    var length: Int = 0
    var reqAnswer:Int = 1

    fun getHeader():ByteArray{
        val bufferLen = ByteBuffer.allocate(6)

        Log.d(TAG, "getHeader length[$length] reqAnswer[$reqAnswer]")

        bufferLen.order(ByteOrder.LITTLE_ENDIAN)
        bufferLen.putInt(length)

        bufferLen.order(ByteOrder.BIG_ENDIAN)
        bufferLen.putShort(reqAnswer.toShort())

        return bufferLen.array()
    }

    /*
    fun getHeader():ByteArray {
        require (reqAnswer in  0..0xFFFF)
        return byteArrayOf(
            (length and 0xFF).toByte(),
            ((length shr 8) and 0xFF).toByte(),
            ((length shr 16) and 0xFF).toByte(),
            ((length shr 24) and 0xFF).toByte(),
            ((reqAnswer shr 8) and 0xFF).toByte(),  //Big Endian
            (reqAnswer and 0xFF).toByte()
        )
    }
    */
}