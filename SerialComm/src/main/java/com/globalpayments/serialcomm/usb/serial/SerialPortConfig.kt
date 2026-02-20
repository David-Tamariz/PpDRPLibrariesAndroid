package com.globalpayments.serialcomm.usb.serial

import com.globalpayments.serialcomm.usb.serial.enum.SerialBaudRate
import com.verifone.usbconnman.Constants

class SerialPortConfig {
    var mSerialPorts = Constants.SerialDeviceNumber.SERIAL_16
    var baudRate = SerialBaudRate.BR_115200.ordinal
    var timeOut = 30000
}