package com.globalpayments.serialcomm.usb

import android.util.Log
import com.verifone.usbconnman.Constants
import com.verifone.usbconnman.Constants.OperationStatus
import com.verifone.usbconnman.IConnectionListener
import com.verifone.usbconnman.UsbManager

class UsbConnectionListenerProxy {
    private val TAG = "UsbConnectionListenerProxy"
    private val mUsbConnManager = UsbManager.getInstance().service
    private var hadDataAvailable : Boolean = false
    private lateinit var dataBytes : ByteArray
    private lateinit var connStatus : Constants.ConnectionStatus

    fun hasDataAvailable() : Boolean = hadDataAvailable

    fun getBytesData() : ByteArray {
        hadDataAvailable = false
        return dataBytes
    }

    fun getConnectionStatus() : Constants.ConnectionStatus {
        return connStatus
    }

    private val defaultListener : IConnectionListener = object : IConnectionListener.Stub(){
        override fun onStatus(id: Int, inStatus: Int){
            connStatus = Constants.ConnectionStatus.values()[inStatus]
            Log.i(TAG, "Main listener: ID: $id status: $connStatus")
        }

        override fun onError(id: Int, errorCode: Int){
            val status = OperationStatus.values()[errorCode]
            Log.i(TAG, "Main Listener: ID: $id error: $status")
        }

        override fun onSerialReadCompleted(id: Int, bytes: ByteArray, errorCode: Int) {
            val status = OperationStatus.values()[errorCode]
            Log.i(TAG, "Main listener: ID: $id serialRead: $status bytes: ${bytes.size}")
            if(bytes.isNotEmpty()){
                hadDataAvailable = true
                dataBytes = bytes
            }
        }
    }

    init {
        //CONSTRUCTOR
        try {
            mUsbConnManager.setListener(defaultListener)
        }
        catch (e: Exception){
            Log.e(TAG, "${e.message}")
            throw RuntimeException(e)
        }
    }
}