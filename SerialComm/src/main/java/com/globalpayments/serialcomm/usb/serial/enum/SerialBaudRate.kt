package com.globalpayments.serialcomm.usb.serial.enum

enum class SerialBaudRate (
    val baudRate: Int
) {
    BR_9600 (9600),
    BR_19200 (19200),
    BR_115200 (115200)
}