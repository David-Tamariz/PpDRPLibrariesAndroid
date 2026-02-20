package com.globalpayments.serialcomm.utils.portconfig

import android.util.Log
import com.globalpayments.serialcomm.usb.serial.SerialPortConfig
import com.globalpayments.serialcomm.utils.configuration.ConfigurationFormatter
import com.verifone.usbconnman.Constants

class SerialPortConfigLocalSource : ConfigurationFormatter<SerialPortConfig> {
    override fun format() : SerialPortConfig {
        Log.d("SerialPortConfigLocalSource", "SerialPortConfigLocalSource")
        val serialPort = SerialPortConfig()
        //serialPort.mSerialPorts = Constants.SerialDeviceNumber.SERIAL_8
        serialPort.mSerialPorts = Constants.SerialDeviceNumber.SERIAL_16
        //serialPort.baudRate = 9600
        serialPort.baudRate = 115200
        serialPort.timeOut = 30000

        Log.d("SerialPortConfigLocalSource", "serialPort.mSerialPorts[${serialPort.mSerialPorts}]")
        Log.d("SerialPortConfigLocalSource", "serialPort.baudRate[${serialPort.baudRate}]")
        Log.d("SerialPortConfigLocalSource", "serialPort.timeOut[${serialPort.timeOut}]")
        return serialPort
    }
}