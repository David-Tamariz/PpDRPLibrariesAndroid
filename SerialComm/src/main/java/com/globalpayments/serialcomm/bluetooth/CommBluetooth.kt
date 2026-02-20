package com.globalpayments.serialcomm.bluetooth

import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.ActivityCompat
import com.globalpayments.serialcomm.ICommManager
import com.globalpayments.serialcomm.utils.PinpadSentinel
import com.globalpayments.serialcomm.utils.calcLrc
import com.verifone.usbconnman.Constants
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.io.DataInputStream
import java.io.IOException
import java.io.InputStream
import java.net.SocketException
import java.net.SocketTimeoutException
import java.util.UUID

@SuppressLint("MissingPermission")
object CommBluetooth : ICommManager {
    const val TAG = "CommBluetooth"
    private var bluetoothAdapter: BluetoothAdapter? = null
    private val mUUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    var clientSocket: BluetoothSocket? = null

    private var MAX_LEN_RECV = 2048

    private val mmServerSocket: BluetoothServerSocket? by lazy(LazyThreadSafetyMode.NONE){
        bluetoothAdapter?.listenUsingRfcommWithServiceRecord("SPP", mUUID)
    }

    @OptIn(DelicateCoroutinesApi::class)
    override fun initialize(context: Context, model:String){
        TODO("revisar esto")
        //val name = "${Build.MODEL}-${mPsdkManager.getSerialNumber()}"
        val name = "serial-number"
        enableBluetooth(context, name)
        GlobalScope.launch {
            try {
                enableBluetooth(context, name)
                //listenBluetoothSocket()
            }catch (e:Exception){
                Log.e(TAG, e.message.toString())
            }
        }
    }

    override fun sendData(dataOut: ByteArray): Int {
        try {
            val outputStream = clientSocket!!.outputStream
            outputStream.write(dataOut)
            outputStream.flush()
            return dataOut.size
        } catch (e: Exception){
            Log.e(TAG, e.message.toString() )
        }

        return 0
    }

    override fun sendDataWaitAck(dataOut: ByteArray, retry: Int, inSeconds: Int): Boolean {
        var retBool: Boolean
        var retryCount = 0
        var byteReads = 0

        Log.i(TAG, "sendDataWaitAck")
        do {
            retBool = false
            if(retryCount < retry){
                var totalSent: Int
                val statusRecv = IntArray(1)
                statusRecv[0] = Constants.OperationStatus.OPERATION_STATUS_SERIAL_TIMEOUT_ERROR.ordinal

                totalSent = sendData(dataOut)

                Log.i(TAG, "sendDataWaitAck status = $totalSent")
                val currentTimeMillis = System.currentTimeMillis()
                if(totalSent > 0){
                    val dataReceive = ByteArray(MAX_LEN_RECV)
                    //clientSocket.soTimeout = 200

                    do {
                        try {
                            val dataRecv = DataInputStream(clientSocket!!.inputStream)
                            byteReads = dataRecv.read(dataReceive, 0, MAX_LEN_RECV)
                            if(byteReads > 0){
                                statusRecv[0] = Constants.OperationStatus.OPERATION_STATUS_OK.ordinal
                            }else if(byteReads == -1){
                                waitingClient()
                                continue
                            }
                        }catch (e: SocketException){
                            if(System.currentTimeMillis() - currentTimeMillis >= inSeconds)
                                break
                            else
                                continue
                        }
                        catch (e: Exception){
                            waitingClient()
                        }
                    }while (statusRecv[0] != Constants.OperationStatus.OPERATION_STATUS_OK.ordinal)

                    if(statusRecv[0] == Constants.OperationStatus.OPERATION_STATUS_OK.ordinal){
                        if(byteReads == 1){
                            if ((dataReceive[0] == PinpadSentinel.ACK.sentinel)){
                                retBool = true
                                break
                            } else if(dataReceive[0] == PinpadSentinel.NAK.sentinel){
                                retryCount++
                                continue
                            } else if(dataReceive[0] == PinpadSentinel.EOT.sentinel){
                                break
                            }
                        } else {
                            retryCount++
                        }
                    }else{
                        retryCount ++
                    }
                }
            } else {
                break
            }
        } while (true)

        return retBool
    }

    override fun receive(): ByteArray{

        var dataReceive : ByteArray //= ByteArray(2048)
        var byteReads: Int
        while (true){
            try {
                dataReceive = ByteArray(MAX_LEN_RECV)
                val mmInStream: InputStream = clientSocket!!.inputStream

                val dataRecv = DataInputStream(mmInStream)
                byteReads = dataRecv.read(dataReceive, 0, MAX_LEN_RECV)
                if(byteReads > 0){
                    if(dataRecv.available() > 0)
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
                        } else if(dataReceive[0] == PinpadSentinel.ENQ.sentinel){
                            sendData(byteArrayOf(PinpadSentinel.ACK.sentinel))
                        } else {
                            sendData(byteArrayOf(PinpadSentinel.NAK.sentinel))
                        }
                    }else if (dataReceive.size > 3) {
                        val lrc = dataReceive.copyOf(dataReceive.size - 1).calcLrc()

                        if(lrc == dataReceive[dataReceive.lastIndex])
                            sendData(byteArrayOf(PinpadSentinel.ACK.sentinel))
                        else {
                            sendData(byteArrayOf(PinpadSentinel.NAK.sentinel))
                            continue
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
        TODO("Not yet implemented")
    }


    override fun setMaxLenReceive(maxLenRecv: Int){
        MAX_LEN_RECV = maxLenRecv
    }

    @SuppressLint("HardwareIds")
    private fun enableBluetooth(ctx: Context, name : String){
        val activity = ctx as Activity
        val manager : BluetoothManager = ctx.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = manager.adapter
        bluetoothAdapter?.name = name

        if(bluetoothAdapter == null){
            return
        }

        if(bluetoothAdapter?.isEnabled == false){
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            ActivityCompat.startActivityForResult(activity, enableBtIntent, 100, null)
        }
    }

    private fun waitingClient(){
        clientSocket = try{
            Log.d(TAG, "Establishing new Connection")

            mmServerSocket?.accept()
        } catch (e: IOException) {
            Log.e(TAG, "Socket's accept() method failed", e)
            null
        }
    }

}