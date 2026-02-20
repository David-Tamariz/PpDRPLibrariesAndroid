package com.globalpayments.serialcomm

import android.content.Context
import android.os.Build
import android.util.Log
import com.globalpayments.serialcomm.bluetooth.CommBluetooth
import com.globalpayments.serialcomm.enum.CommTypes
import com.globalpayments.serialcomm.enum.NetworkInfo
import com.globalpayments.serialcomm.ip.CommIP
import com.globalpayments.serialcomm.usb.serial.CommSerial

interface CommListener{
    fun initCommManager(ctx: Context)
    fun initCommManager(ctx: Context, commType: CommTypes, model:String)
    fun sendData(dataOut: ByteArray)
    fun sendDataWaitAck(dataOut: ByteArray, retry: Int, inSeconds: Int): Boolean
    fun receive(remCtrlChars: Boolean): ByteArray
    //fun receive(removeControlChars: Boolean): ByteArray
    fun receive(timeOutMs:Int, remCtrlChars: Boolean): ByteArray
    fun close()
    fun getIpAddress(): NetworkInfo
    fun getTypeConnect(): String
    fun setMaxLenReceive(maxLen:Int)
}

object CommManager : CommListener {
    private val TAG = "CommManager"
    lateinit var commType : CommTypes
    lateinit var ipAddress : String



    override  fun initCommManager(
        ctx: Context
    ){
        this.commType = CommTypes.IP
        Log.i(TAG, "initCommManager - connection type = + ${this.commType}")
        val comm = "SERIAL"

        this.commType = when(comm){
            CommTypes.SERIAL.name -> CommTypes.SERIAL
            CommTypes.IP.name -> CommTypes.IP
            CommTypes.BLUETOOTH.name -> CommTypes.BLUETOOTH
            else -> CommTypes.SERIAL        }

        when (this.commType){
            CommTypes.SERIAL -> CommSerial.initialize(ctx, "")
            CommTypes.IP -> CommIP.initialize(ctx,"")
            CommTypes.BLUETOOTH -> CommBluetooth.initialize(ctx, "")
        }
    }

    override fun initCommManager(ctx: Context, commType: CommTypes, model: String) {
        this.commType = commType
        Log.i(TAG, "initCommManager comm type = ${this.commType}")

        when(this.commType){
            CommTypes.SERIAL -> CommSerial.initialize(ctx, model)
            CommTypes.IP -> CommIP.initialize(ctx, model)
            CommTypes.BLUETOOTH -> CommBluetooth.initialize(ctx, model)
        }
    }

    override fun sendData(dataOut: ByteArray) {
        when(this.commType){
            CommTypes.SERIAL -> CommSerial.sendData(dataOut)
            CommTypes.IP -> CommIP.sendData(dataOut)
            CommTypes.BLUETOOTH -> CommBluetooth.sendData(dataOut)
        }
    }

    override fun sendDataWaitAck(dataOut: ByteArray, retry: Int, inSeconds: Int): Boolean {
        return when(this.commType){
            CommTypes.SERIAL -> CommSerial.sendDataWaitAck(dataOut, retry, inSeconds)
            CommTypes.IP -> CommIP.sendDataWaitAck(dataOut, retry, inSeconds)
            CommTypes.BLUETOOTH -> CommBluetooth.sendDataWaitAck(dataOut, retry, inSeconds)
        }
    }

    override fun receive(remCtrlChars: Boolean ): ByteArray {
        val recvData = when(this.commType){
            CommTypes.SERIAL -> CommSerial.receive()
            CommTypes.IP -> CommIP.receive()
            CommTypes.BLUETOOTH -> CommBluetooth.receive()
        }

        if(remCtrlChars && recvData.size>3){    // STX - ETX - LRC
            val posSTX = 0
            //Log.d(TAG, "posSTX[${posSTX}]")
            val posETX = recvData.size - 2
            //Log.d(TAG, "posETX[${posETX}]")
            if(posSTX>=0 && posETX >(posSTX+1)){
                val newSizeArray = posETX - (posSTX + 1)
                //Log.d(TAG, "newSizeArray[${newSizeArray}]")

                val newData = ByteArray(newSizeArray)
                recvData.copyInto(newData, startIndex = posSTX+1, endIndex = posETX)
                Log.d(TAG, "newData[${newData.toString(Charsets.UTF_8)}]")
                return newData
            }

        }

        return recvData
    }

    /*
    override fun received(removeControlChars: Boolean): ByteArray{
        val recvData = receive()


        if(recvData.size>3) {       // STX - ETX - LRC
            val posSTX = recvData.indexOf(0x02)
            //Log.d(TAG, "posSTX[${posSTX}]")
            val posETX = recvData.indexOf(0x03)
            //Log.d(TAG, "posETX[${posETX}]")
            if(posSTX>=0 && posETX >(posSTX+1)){
                val newSizeArray = posETX - (posSTX + 1)
                //Log.d(TAG, "newSizeArray[${newSizeArray}]")

                val newData = ByteArray(newSizeArray)
                recvData.copyInto(newData, startIndex = posSTX+1, endIndex = posETX)
                Log.d(TAG, "newData[${newData.toString(Charsets.UTF_8)}]")
                return newData
            }
        }

        return recvData
    }
    */

    override fun receive(timeOut : Int, remCtrlChars: Boolean): ByteArray{
        val recvData = when(this.commType){
            CommTypes.SERIAL -> CommSerial.receive(timeOut)
            CommTypes.IP -> CommIP.receive(timeOut)
            CommTypes.BLUETOOTH -> CommBluetooth.receive(timeOut)
        }

        if(remCtrlChars && recvData.size>3){    // STX - ETX - LRC
            val posSTX = 0
            //Log.d(TAG, "posSTX[${posSTX}]")
            val posETX = recvData.size - 2
            //Log.d(TAG, "posETX[${posETX}]")
            if(posSTX>=0 && posETX >(posSTX+1)){
                val newSizeArray = posETX - (posSTX + 1)
                //Log.d(TAG, "newSizeArray[${newSizeArray}]")

                val newData = ByteArray(newSizeArray)
                recvData.copyInto(newData, startIndex = posSTX+1, endIndex = posETX)
                Log.d(TAG, "newData[${newData.toString(Charsets.UTF_8)}]")
                return newData
            }

        }

        return recvData
    }

    override fun close() {
        when(this.commType){
            CommTypes.SERIAL -> CommSerial.close()
            CommTypes.IP -> CommIP.close()
            CommTypes.BLUETOOTH -> CommBluetooth.close()
        }
    }

    override fun getIpAddress(): NetworkInfo {
        return getIpAddress()
    }

    override fun getTypeConnect(): String {
        return commType.toString()
    }

    override fun setMaxLenReceive(maxLen:Int){
        when(this.commType){
            CommTypes.SERIAL -> CommSerial.setMaxLenReceive(maxLen)
            CommTypes.IP -> CommIP.setMaxLenReceive(maxLen)
            CommTypes.BLUETOOTH -> CommBluetooth.setMaxLenReceive(maxLen)
        }
    }
}