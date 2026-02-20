package com.globalpayments.serialcomm.ip

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.globalpayments.serialcomm.ICommManager
import com.globalpayments.serialcomm.usb.serial.CommSerial
import com.globalpayments.serialcomm.utils.PinpadSentinel
import com.globalpayments.serialcomm.utils.configuration.ConfigurationFormat
import com.globalpayments.serialcomm.utils.toAscii
import com.globalpayments.serialcomm.utils.calcLrc
import com.verifone.usbconnman.Constants
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.io.DataInputStream
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException

object CommIP  : ICommManager {
    private val TAG = "ICommmanager - CommIP"
    private lateinit var serverSocket: ServerSocket
    private lateinit var clientSocket: Socket
    val port = 21473

    private var MAX_LEN_RECV = 2048

    @RequiresApi(Build.VERSION_CODES.O)
    @OptIn(DelicateCoroutinesApi::class)
    override fun initialize(context: Context, model:String) {
        CommSerial.close()
        GlobalScope.launch {
            try {
                // val ipAddress = getIpAddress(context)?.ipAddress ?: ""
                // psdkManager.putEnv("ip", ipAddress)
                // println("Direccion IP del dispositivo: $ipAddress")
                openPortConnection()
            } catch (e: Exception){
                Log.e(TAG, e.message.toString() )
            }
        }
    }

    private fun openPortConnection(datoriginFormat: ConfigurationFormat = ConfigurationFormat.LOCAL){
        try {
            val portConfig = "21473"
            serverSocket = ServerSocket(portConfig.toInt())
        } catch (e: Exception){
            Log.e(TAG, "openPort error: ${e.message.toString()}" )
        }
    }

    override fun sendData(dataOut: ByteArray): Int {
        try {
            val outputStream = clientSocket.getOutputStream()
            outputStream.write(dataOut)
            outputStream.flush()
            return dataOut.size
        }catch (e: Exception){
            Log.e(TAG, e.message.toString() )
        }
        return 0
    }

    override fun sendDataWaitAck(dataOut: ByteArray, retry: Int, inSeconds: Int): Boolean{
        var retBool: Boolean
        var retryCount = 0
        var byteReads = 0

        Log.i(TAG, "sendDataWaitAck")
        do {
            retBool = false
            if(retryCount < retry){
                var totalSent = 0
                val statusRecv = IntArray(1)
                statusRecv[0] = Constants.OperationStatus.OPERATION_STATUS_SERIAL_TIMEOUT_ERROR.ordinal

                totalSent = sendData(dataOut)

                Log.i(TAG, "sendDataWaitAck status = $totalSent")
                val currentTimeMillis = System.currentTimeMillis()
                if(totalSent > 0){
                    val dataReceive = ByteArray(MAX_LEN_RECV)
                    clientSocket.soTimeout = 200

                    do {
                        try {
                            val dataRecv = DataInputStream(clientSocket.getInputStream())
                            byteReads = dataRecv.read(dataReceive, 0, MAX_LEN_RECV)
                            if(byteReads > 0){
                                statusRecv[0] = Constants.OperationStatus.OPERATION_STATUS_OK.ordinal
                            }else if(byteReads == -1){
                                waitingClient()
                                continue
                            }
                        }
                        catch(e : SocketTimeoutException){
                            if(System.currentTimeMillis() - currentTimeMillis >= inSeconds){
                                break
                            } else
                                continue
                        }
                        catch (e: Exception){
                            waitingClient()
                        }
                    }while (statusRecv[0] != Constants.OperationStatus.OPERATION_STATUS_OK.ordinal)

                    if (statusRecv[0] == Constants.OperationStatus.OPERATION_STATUS_OK.ordinal){
                        if(byteReads == 1){
                            if(dataReceive[0] == PinpadSentinel.ACK.sentinel){
                                retBool = true
                                break
                            }else if(dataReceive[0] == PinpadSentinel.NAK.sentinel){
                                retryCount ++
                                continue
                            }else if(dataReceive[0] == PinpadSentinel.EOT.sentinel){
                                break
                            }
                        }else{
                            retryCount++
                        }
                    }else{
                        retryCount++
                    }
                }
            }else
                break
        }while(true)

        return retBool
    }

    fun waitingClient(){
        do {
            try {
                //clientSocket.close()
                clientSocket = serverSocket.accept()
                clientSocket.soTimeout = 100
                break
            } catch (e: Exception) {
                //clientSocket = serverSocket.accept()
                //clientSocket.soTimeout = 100
                println("Puerto $port abierto y esperando conexiones...")
                println("Nueva conexión establecida")
            }
        }while (true)
    }

    override fun receive(): ByteArray {
        var dataReceive : ByteArray
        var byteReads = 0
        while(true){

            try {
                dataReceive = ByteArray(MAX_LEN_RECV)
                val dataRecv = DataInputStream(clientSocket.getInputStream())
                byteReads = dataRecv.read(dataReceive, 0, MAX_LEN_RECV)
                if(byteReads > 0){
                    if( dataRecv.available() > 0 )
                    {
                        byteReads += dataRecv.read(dataReceive, byteReads, dataRecv.available())
                    }
                }
                else if(byteReads == -1){
                    waitingClient()
                    continue
                }

                if(byteReads > 0){

                    if(dataReceive.size == 1){
                        if(dataReceive[0] == PinpadSentinel.ENQ.sentinel ||
                            dataReceive[0] == PinpadSentinel.ACK.sentinel ||
                            dataReceive[0] == PinpadSentinel.EOT.sentinel){
                            sendData(byteArrayOf(PinpadSentinel.ACK.sentinel))
                        }else if(dataReceive[0] == PinpadSentinel.ENQ.sentinel){
                            sendData(byteArrayOf(PinpadSentinel.ACK.sentinel))
                        }else{
                            sendData(byteArrayOf(PinpadSentinel.NAK.sentinel))
                        }
                    }else if(dataReceive.size > 3) {
                        Log.i(TAG, "RECV MSG: ${dataReceive.toAscii()}")
                        val lrc = dataReceive.copyOf(dataReceive.size -1).calcLrc()
                        //SOLO AXO NO VALIDAMOS
                        if(lrc == dataReceive[dataReceive.lastIndex]){
                            sendData(byteArrayOf(PinpadSentinel.ACK.sentinel))
                        }else {
                            Log.i(TAG, "LRC INCORRECTO - PASS THROUGH: ")
                            //sendData(byteArrayOf(PinpadSentinel.NAK.sentinel
                            sendData(byteArrayOf(PinpadSentinel.ACK.sentinel))
                            //continue
                        }
                    }
                    break
                }
            }
            catch (e: SocketTimeoutException){
                continue
            }
            catch (e: Exception){
                waitingClient()
            }
        }

        return dataReceive.copyOf(byteReads)
    }

    override fun receive(timeOutMs: Int): ByteArray {
        TODO("Not yet implemented")
        return byteArrayOf(PinpadSentinel.ACK.sentinel)
    }

    override fun close(){
        try {
            serverSocket.close()
            clientSocket.close()
        } catch (e: Exception) {
            Log.e(TAG, e.message.toString() )
        }
    }

    override fun setMaxLenReceive(maxLenRecv: Int){
        MAX_LEN_RECV = maxLenRecv
    }
}