package com.globalpayments.serialcomm

import android.content.Context

interface ICommManager {
    fun initialize(context: Context, model: String)
    fun sendData(dataout: ByteArray): Int
    fun sendDataWaitAck(dataOut: ByteArray, retry: Int, inSeconds: Int): Boolean
    fun receive(): ByteArray
    fun receive(timeOutMs: Int): ByteArray
    fun close()
    fun setMaxLenReceive(maxLen:Int)
}