package com.globalpayments.serialcomm.usb.serial

import android.content.Context
import android.util.Log
import com.globalpayments.serialcomm.ICommManager
import com.globalpayments.serialcomm.usb.UsbConnectionListenerProxy
import com.globalpayments.serialcomm.utils.PinpadSentinel
import com.globalpayments.serialcomm.utils.calcLrc
import com.globalpayments.serialcomm.utils.configuration.ConfigLoader
import com.globalpayments.serialcomm.utils.configuration.ConfigurationFormat
import com.globalpayments.serialcomm.utils.entity.SerialConfig
import com.globalpayments.serialcomm.utils.sleep
import com.globalpayments.serialcomm.utils.toAscii
import com.verifone.usbconnman.ConnectionType
import com.verifone.usbconnman.Constants
import com.verifone.usbconnman.ISerialConnectionProxy
import com.verifone.usbconnman.IUSBConfiguratorProxy
import com.verifone.usbconnman.UsbConfigurator
import com.verifone.usbconnman.UsbManager

object CommSerial : ICommManager {
    private var TAG = "ICommManager - CommSerial"
    private var Usbservice = UsbManager.getInstance().service
    private lateinit var mSerialConnection: ISerialConnectionProxy
    private lateinit var listener: UsbConnectionListenerProxy
    private lateinit var serialConfig: SerialConfig
    private lateinit var loadConfig: ConfigLoader

    private var MAX_LEN_RECV = 2048

    override fun initialize(context: Context, model:String){
        Log.d(TAG, "CommSerial.initialize")
        //CommIP.close()
        try {
            loadConfig = ConfigLoader(context)
            loadConfig.initSerialConfig(model)
            //serialConfig = loadConfig.readConfig()
            configSerialPort()
            //openPort(context, ConfigurationFormat.LOCAL)      //configuración hardcode
            openPort(context, ConfigurationFormat.SHARED)       //configuración de shared preferences/json
        }catch (e: Throwable){
            Log.i(TAG, e.message.toString())
        }
    }

    override fun sendData(dataOut: ByteArray): Int{
        //mIsDataReceived.set(false)
        val totalSent = IntArray(1)
        Log.i(TAG, "sendData MSG: ${dataOut.toAscii()}")
        val status = mSerialConnection.sendSync(dataOut, 100, totalSent)
        Log.i(TAG, "sendData status = $status")
        return totalSent[0]
    }

    override fun sendDataWaitAck(dataOut: ByteArray, retry: Int, inSeconds: Int): Boolean{
        var retBool: Boolean
        var status: Constants.OperationStatus
        var retryCount = 0
        inSeconds /200

        Log.i(TAG, "sendDataWaitAck")

        do {
            retBool = false
            if(retryCount < retry){
                val totalSent = IntArray(1)
                val statusRecv = IntArray(1)

                Log.i(TAG, "sendData MSG: ${dataOut.toAscii()}")
                status = mSerialConnection.sendSync(dataOut, 200, totalSent)

                Log.i(TAG, "sendDataWaitAck status = " + status.name)
                val currentTimeMillis = System.currentTimeMillis()

                if(totalSent[0] > 0){
                    var dataReceive = byteArrayOf()
                    statusRecv[0] = Constants.OperationStatus.OPERATION_STATUS_SERIAL_TIMEOUT_ERROR.ordinal
                    do {
                        mSerialConnection.receive(MAX_LEN_RECV, 200)
                        if(listener.hasDataAvailable()){
                            dataReceive = listener.getBytesData()
                            Log.i(TAG, "receive MSG sendDataWaitAck: ${dataReceive.toAscii()}")
                            statusRecv[0] = Constants.OperationStatus.OPERATION_STATUS_OK.ordinal
                        }

                        sleep(50L)
                        if(System.currentTimeMillis() - currentTimeMillis >= inSeconds){
                            break
                        }
                    }while (statusRecv[0] != Constants.OperationStatus.OPERATION_STATUS_OK.ordinal)

                    if(statusRecv[0] == Constants.OperationStatus.OPERATION_STATUS_OK.ordinal){

                        if(dataReceive.size >=1){   // case MSG 060606

                            if(dataReceive[0] == PinpadSentinel.ACK.sentinel) {
                                retBool = true
                                break
                            } else if (dataReceive[0] == PinpadSentinel.NAK.sentinel){
                                retryCount++
                                continue
                            } else if (dataReceive[0] == PinpadSentinel.EOT.sentinel) {
                                break
                            } else {    // case response with another command, not ACK/NAK/EOT
                                retryCount++
                                continue
                            }
                        } else {
                            retryCount++
                        }
                    } else {
                        retryCount++
                    }
                }else{
                    //TODO OperationStatus.OPERATION_STATUS_SERIAL_IO_ERROR para reconexión
                    retryCount++
                    sleep(4000L)
                }
            }else{
                break
            }
        } while (true)

        return retBool
    }

    override fun receive(): ByteArray{
        var dataReceive : ByteArray
        Log.d(TAG, "receive MAX_LEN_RECV[${MAX_LEN_RECV}]")
        while(true){
            var status: Constants.OperationStatus
            try {
                dataReceive = ByteArray(MAX_LEN_RECV)
                status = mSerialConnection.receive(MAX_LEN_RECV, 1000)
                //Log.d(TAG, "receive status: ${status.name}")
            }catch (e: Exception){
                continue
            }

            try {
                if(status == Constants.OperationStatus.OPERATION_STATUS_OK){

                    if(listener.hasDataAvailable()){
                        Log.i(TAG, "Data received")
                        dataReceive = listener.getBytesData()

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

                        } else if (dataReceive.size > 3){
                            Log.i(TAG, "RECV MSG: ${dataReceive.toAscii()}")

                            /*
                            val indexSTX = dataReceive.indexOf(PinpadSentinel.STX.sentinel)
                            val indexETX = dataReceive.indexOf(PinpadSentinel.ETX.sentinel)

                            Log.d(TAG, "receive size[${dataReceive.size}] indexSTX[${indexSTX}] indexETX[${indexETX}]")

                            if(indexSTX > -1 && indexETX > -1 && indexETX > indexSTX && (dataReceive.size > indexETX +1 ) ){       //dataReceive.size > indexETX la longitud debe de seral menos un byte mayor al index de ETX, correspondiente al LRC
                                val copyDataReceive = dataReceive.copyOfRange(indexSTX, indexETX + 2)  //copyRange toIndex exclusive, copia desde stx hasta lrc
                                Log.d(TAG, "receive mycopyDataReceive[${copyDataReceive.toAscii()}]")

                                val lrc = copyDataReceive.copyOf(copyDataReceive.size - 1).calcLrc()
                                Log.d(TAG, "receive calcLrc[$lrc]")
                                Log.d(TAG, "receive lrc lastIndex[${copyDataReceive[copyDataReceive.lastIndex]}]")

                                if(lrc == copyDataReceive[copyDataReceive.lastIndex]){
                                    sendData(byteArrayOf(PinpadSentinel.ACK.sentinel))
                                    dataReceive = copyDataReceive.copyOf()
                                }else{
                                    sendData(byteArrayOf(PinpadSentinel.NAK.sentinel))
                                    continue
                                }
                            }else{
                                Log.d(TAG, "receive no se encontró un STX y un ETX validos")
                                sendData(byteArrayOf(PinpadSentinel.NAK.sentinel))
                                continue
                            }
                            */

                            var completeCmd = false

                            for(b in dataReceive){
                                if(b == PinpadSentinel.ETX.sentinel) completeCmd = true
                            }

                            if(!completeCmd){
                                var dataExtraReceive: ByteArray
                                var dataExtraAvailable = true

                                sleep(300L)

                                do{
                                    status = mSerialConnection.receive(MAX_LEN_RECV, 100)
                                    if(status == Constants.OperationStatus.OPERATION_STATUS_OK){
                                        if(listener.hasDataAvailable()){
                                            dataExtraReceive =  listener.getBytesData()
                                            Log.d(TAG, "receive extraData available[${dataExtraReceive.toAscii()}]")
                                            dataReceive += dataExtraReceive
                                            Log.i(TAG, "receiveTO MSG: ${dataReceive.toAscii()}")
                                            for(b in dataReceive){
                                                if(b == PinpadSentinel.ETX.sentinel) dataExtraAvailable = false
                                            }
                                            sleep(100L)
                                        }else{
                                            dataExtraAvailable = false
                                            Log.d(TAG, "receive no more extraData available")
                                        }
                                    }else{
                                        dataExtraAvailable = false
                                        Log.d(TAG, "receive no more extraData available TimeOut")
                                    }
                                }while (dataExtraAvailable)
                            }


                            val lrc = dataReceive.copyOf(dataReceive.size - 1).calcLrc()
//                            sleep(1000)

                            if(lrc == dataReceive[dataReceive.lastIndex]){
                                sendData(byteArrayOf(PinpadSentinel.ACK.sentinel))
                            }else{
                                sendData(byteArrayOf(PinpadSentinel.NAK.sentinel))
                                continue
                            }
                        }
                        break
                    }else{
                        //Log.d(TAG, "receive: data not available")
                    }
                } else{

                    if(listener.getConnectionStatus() == Constants.ConnectionStatus.CONNECTION_STATUS_DETACHED) {
                        Log.d(TAG, "CONNECTION_STATUS_DETACHED")
                        mSerialConnection.close()
                    }
                    if(listener.getConnectionStatus() == Constants.ConnectionStatus.CONNECTION_STATUS_ATTACHED){
                        Log.d(TAG, "CONNECTION_STATUS_ATTACHED")
                        val connStatus = reconnect()
                        Log.i(TAG, "Reconnect Status: $connStatus")
                    }
                }

            } catch (e: Exception){
                val connStatus = reconnect()
                Log.i(TAG, "Reconnect Status: $connStatus")
            }
        }

        return dataReceive
    }

    override fun receive(timeOutMs : Int): ByteArray{
        var dataReceive : ByteArray
        Log.d(TAG, "receive MAX_LEN_RECV[${MAX_LEN_RECV}]")
        val currentTimeMillis = System.currentTimeMillis()
        while(true){
            var status: Constants.OperationStatus
            try {
                dataReceive = ByteArray(MAX_LEN_RECV)
                status = mSerialConnection.receive(MAX_LEN_RECV, 1000)
                //Log.d(TAG, "receive status: ${status.name}")
            }catch (e: Exception){
                continue
            }

            try {
                if(status == Constants.OperationStatus.OPERATION_STATUS_OK){

                    if(listener.hasDataAvailable()){
                        Log.i(TAG, "Data received")
                        dataReceive = listener.getBytesData()
                        Log.i(TAG, "receiveTO MSG: ${dataReceive.toAscii()}")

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

                        } else if (dataReceive.size > 3){
                            //Log.i(TAG, "RECV MSG: ${dataReceive.toAscii()}")

                            /*
                            val indexSTX = dataReceive.indexOf(PinpadSentinel.STX.sentinel)
                            val indexETX = dataReceive.indexOf(PinpadSentinel.ETX.sentinel)

                            Log.d(TAG, "receive size[${dataReceive.size}] indexSTX[${indexSTX}] indexETX[${indexETX}]")

                            if(indexSTX > -1 && indexETX > -1 && indexETX > indexSTX && (dataReceive.size > indexETX +1 ) ){       //dataReceive.size > indexETX la longitud debe de seral menos un byte mayor al index de ETX, correspondiente al LRC
                                val copyDataReceive = dataReceive.copyOfRange(indexSTX, indexETX + 2)  //copyRange toIndex exclusive, copia desde stx hasta lrc
                                Log.d(TAG, "receive mycopyDataReceive[${copyDataReceive.toAscii()}]")

                                val lrc = copyDataReceive.copyOf(copyDataReceive.size - 1).calcLrc()
                                Log.d(TAG, "receive calcLrc[$lrc]")
                                Log.d(TAG, "receive lrc lastIndex[${copyDataReceive[copyDataReceive.lastIndex]}]")

                                if(lrc == copyDataReceive[copyDataReceive.lastIndex]){
                                    sendData(byteArrayOf(PinpadSentinel.ACK.sentinel))
                                    dataReceive = copyDataReceive.copyOf()
                                }else{
                                    sendData(byteArrayOf(PinpadSentinel.NAK.sentinel))
                                    continue
                                }
                            }else{
                                Log.d(TAG, "receive no se encontró un STX y un ETX validos")
                                sendData(byteArrayOf(PinpadSentinel.NAK.sentinel))
                                continue
                            }
                            */

                            var completeCmd = false

                            for(b in dataReceive){
                                if(b == PinpadSentinel.ETX.sentinel) completeCmd = true
                            }

                            if(!completeCmd){
                                var dataExtraReceive: ByteArray
                                var dataExtraAvailable = true

                                sleep(300L)

                                do{
                                    status = mSerialConnection.receive(MAX_LEN_RECV, 100)
                                    if(status == Constants.OperationStatus.OPERATION_STATUS_OK){
                                        if(listener.hasDataAvailable()){
                                            dataExtraReceive =  listener.getBytesData()
                                            Log.d(TAG, "receiveTO extraData available[${dataExtraReceive.toAscii()}]")
                                            dataReceive += dataExtraReceive
                                            Log.i(TAG, "receiveTO MSG: ${dataReceive.toAscii()}")
                                            for(b in dataReceive){
                                                if(b == PinpadSentinel.ETX.sentinel) dataExtraAvailable = false
                                            }
                                            sleep(100L)
                                        }else{
                                            dataExtraAvailable = false
                                            Log.d(TAG, "receiveTO no more extraData available")
                                        }
                                    }else{
                                        dataExtraAvailable = false
                                        Log.d(TAG, "receiveTO no more extraData available TimeOut")
                                    }
                                }while (dataExtraAvailable)
                            }

                            val lrc = dataReceive.copyOf(dataReceive.size - 1).calcLrc()
//                            sleep(1000)

                            if(lrc == dataReceive[dataReceive.lastIndex]){
                                sendData(byteArrayOf(PinpadSentinel.ACK.sentinel))
                            }else{
                                sendData(byteArrayOf(PinpadSentinel.NAK.sentinel))
                                continue
                            }
                        }
                        break
                    }else{
                        //Log.d(TAG, "receive: data not available")
                    }
                } else{

                    if(listener.getConnectionStatus() == Constants.ConnectionStatus.CONNECTION_STATUS_DETACHED) {
                        Log.d(TAG, "CONNECTION_STATUS_DETACHED")
                        mSerialConnection.close()
                    }
                    if(listener.getConnectionStatus() == Constants.ConnectionStatus.CONNECTION_STATUS_ATTACHED){
                        Log.d(TAG, "CONNECTION_STATUS_ATTACHED")
                        val connStatus = reconnect()
                        Log.i(TAG, "Reconnect Status: $connStatus")
                    }
                }

            } catch (e: Exception){
                val connStatus = reconnect()
                Log.i(TAG, "Reconnect Status: $connStatus")
            }

            if(System.currentTimeMillis()-currentTimeMillis>= timeOutMs){
                Log.d(TAG, "miReceive timeout reached")
                return byteArrayOf()
            }
        }

        return dataReceive
    }

    override fun close() {
        try {
            mSerialConnection.close()
        } catch (e: Exception){
            Log.e(TAG, e.message.toString() )
        }
    }

    override fun setMaxLenReceive(maxLenRecv: Int){
        MAX_LEN_RECV = maxLenRecv
    }

    private fun configSerialPort(){
        Log.d(TAG, "configSerialPort")

        //var serialPort = Constants.SerialDeviceNumber.SERIAL_16.toString()
        var serialPort = loadConfig.getEnv(ConfigLoader.SERIALCOMM_PORT)
        Log.d(TAG, "configSerialPort serialPort[${serialPort}]")
        Log.d(TAG, "configSerialPort serialPort from shared[${loadConfig.getEnv(ConfigLoader.SERIALCOMM_PORT)}]")
        var needUpdate = 1
        var serialNumber = Constants.SerialDeviceNumber.SERIAL_16

        val mUsbConfigurator = IUSBConfiguratorProxy(
            UsbConfigurator.getInstance().service
        )

        listener = UsbConnectionListenerProxy()

        if(serialPort?.isEmpty() == true){      //si no está configurado serialPort, configura portserial

            serialPort = Constants.SerialDeviceNumber.SERIAL_16.toString()
            needUpdate = 1
        }

        if(needUpdate == 1){
            serialNumber = serialPort?.let{
                Constants.SerialDeviceNumber.valueOf(it)
            }!!

            Log.d(TAG, "serialNumber: " + serialNumber)

            val mSerialPorts: List<Constants.SerialDeviceNumber> = listOf(serialNumber)
            val maskSerial = Constants.getSerialMaskFromList(mSerialPorts)
            val configuration = arrayOfNulls<ConnectionType>(1)
            configuration[0] = ConnectionType(Constants.DeviceType.SERIAL, maskSerial)

            try {
                mSerialConnection.close()
            }catch (e:Exception){
                Log.e(TAG, "Puerto no se encuentra abierto" )
            }

            Log.d(TAG, "antes de mUsbConfigurator.setConfiguration" )
            val status = mUsbConfigurator.setConfiguration(configuration)

            if(status == Constants.OperationStatus.OPERATION_STATUS_OK){
                Log.i(TAG, "Config USB sucess")
            } else {
                Log.e(TAG, "configSerialPort: ${status.name}")
            }

            //sleep(10000)
        }else{
            Log.e(TAG, "El puerto está configurado $serialNumber")
        }

    }

    private fun openPort(ctx: Context, dataOriginFormat: ConfigurationFormat = ConfigurationFormat.SHARED){
        try {
            //val baudRate = psdkManager.getEnv("baudRate", "")
            //val baudRate = "115200"
            val baudRate = loadConfig.getEnv(ConfigLoader.SERIALCOMM_BAUDRATE)
            Log.d(TAG, "openPort baudrate[${baudRate}]")
            val serialConfig = SerialConfigurationFactory().getConfigurationFormat(ctx, dataOriginFormat).format()

            mSerialConnection = ISerialConnectionProxy(
                Usbservice.requestSerial(serialConfig.mSerialPorts.ordinal)
            )

            var status = mSerialConnection.open()
            if(status != Constants.OperationStatus.OPERATION_STATUS_OK &&
                status != Constants.OperationStatus.OPERATION_STATUS_ALREADY_OPENED){
                Log.i(TAG, "Failed to open or configure serial port, status: $status")
            }else{
                if(baudRate != null){
                    status = mSerialConnection.configure(
                        baudRate.toInt(), 8,
                        Constants.SerialInterface.PARITY_NONE,
                        Constants.SerialInterface.STOP_BITS_1,
                        Constants.SerialInterface.FLOW_CONTROL_OFF
                    )
                }
                Log.i(TAG, "configure ${serialConfig.mSerialPorts}" + " status: $status baudRate: ${serialConfig.baudRate}")
            }

        }catch (e: Exception){
            Log.e(TAG, "openPort error: ${e.message.toString()}" )
        }
    }

    private fun reconnect(): Constants.OperationStatus? {
        //val baudRate = psdkManager.getEnv("baudRate", "")
        //val baudRate = "115200"
        val baudRate = loadConfig.getEnv(ConfigLoader.SERIALCOMM_BAUDRATE)
        val connStatus = mSerialConnection.open()
        if(connStatus == Constants.OperationStatus.OPERATION_STATUS_OK){
            mSerialConnection.configure(
                baudRate!!.toInt(), 8,
                Constants.SerialInterface.PARITY_NONE,
                Constants.SerialInterface.STOP_BITS_1,
                Constants.SerialInterface.FLOW_CONTROL_OFF,
            )
        }

        return connStatus
    }



}