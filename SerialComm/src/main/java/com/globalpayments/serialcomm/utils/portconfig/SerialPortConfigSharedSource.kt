package com.globalpayments.serialcomm.utils.portconfig

import android.content.Context
import android.util.Log
import com.globalpayments.serialcomm.usb.serial.SerialPortConfig
import com.globalpayments.serialcomm.utils.configuration.ConfigLoader
import com.globalpayments.serialcomm.utils.configuration.ConfigurationFormatter
import com.verifone.usbconnman.Constants

class SerialPortConfigSharedSource (private val ctx: Context) :
    ConfigurationFormatter<SerialPortConfig> {

    override fun format(): SerialPortConfig {
        Log.d("SerialPortConfigSharedSource", "SerialPortConfigSharedSource")
        val sharedPref = ctx.getSharedPreferences(ConfigLoader.SERIALCOMM_SHARED_NAME, Context.MODE_PRIVATE)
        val serial = sharedPref.getString(ConfigLoader.SERIALCOMM_PORT, "SERIAL_15")
        val baud = sharedPref.getString(ConfigLoader.SERIALCOMM_BAUDRATE, "19200")?.toInt()
        val to = sharedPref.getString("", "30")?.toInt()        //??

        val serialPort = SerialPortConfig()
        serialPort.mSerialPorts = serial?.let { Constants.SerialDeviceNumber.valueOf(it) }!!
        serialPort.baudRate = baud!!
        serialPort.timeOut = to!!

        Log.d("SerialPortConfigSharedSource", "serialPort.mSerialPorts[${serialPort.mSerialPorts}]")
        Log.d("SerialPortConfigSharedSource", "serialPort.baudRate[${serialPort.baudRate}]")
        Log.d("SerialPortConfigSharedSource", "serialPort.timeOut[${serialPort.timeOut}]")
        return serialPort
    }
}