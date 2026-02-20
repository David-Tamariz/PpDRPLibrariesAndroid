package com.globalpayments.serialcomm.utils

enum class PinpadSentinel (
    val sentinel:Byte
) {
    STX(0x02),
    ETX(0x03),
    EOT(0x04),
    ENQ(0x05),
    ACK(0x06),
    NAK(0x15),
    C1(0xC1.toByte())
}